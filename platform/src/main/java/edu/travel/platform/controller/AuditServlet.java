package edu.travel.platform.controller;
import edu.travel.platform.dto.*; import edu.travel.platform.service.*; import edu.travel.platform.service.impl.*;
import edu.travel.platform.util.JsonUtil; import edu.travel.platform.util.RoleGuard;
import jakarta.servlet.http.*; import java.io.IOException; import java.math.BigDecimal; import java.nio.charset.StandardCharsets; import java.util.Map;
/** 分销计划：游客只读公开内容，资源方提交/查看自己的计划，营销方审核全部 */
public class AuditServlet extends HttpServlet {
    private final AuditService service=new AuditServiceImpl();
    private void write(HttpServletResponse resp,R r) throws IOException { resp.getWriter().write(JsonUtil.toJson(r)); }
    private R toR(Bop b){ return "SUCCESS".equals(b.getCode())?R.ok(b.getMessage(),b.getData()):R.fail(b.getCode(),b.getMessage()); }
    private String s(Object o){ return o==null?"":String.valueOf(o); }
    @Override protected void doGet(HttpServletRequest req,HttpServletResponse resp) throws IOException {
        if(!RoleGuard.inBackstage(req)){ RoleGuard.deny(resp,"分销计划仅资源方与营销方可查看"); return; }
        Long sid = RoleGuard.isAdmin(req) ? null : RoleGuard.memberId(req);
        // 资源方未绑定 member 时只能看到空列表，绝不降级为全站
        if (RoleGuard.isSupplier(req) && sid == null) sid = -1L;
        write(resp,R.ok(service.list(sid)));
    }
    @Override protected void doPost(HttpServletRequest req,HttpServletResponse resp) throws IOException {
        if(!RoleGuard.inBackstage(req)){ RoleGuard.deny(resp,"请先登录资源方或营销方账号"); return; }
        String username = s(RoleGuard.current(req).get("username"));
        String body=new String(req.getInputStream().readAllBytes(),StandardCharsets.UTF_8);
        Map<String,Object> m=JsonUtil.parseObject(body);
        String action=req.getParameter("action"); Bop b;
        if("submit".equals(action)){
            long supplierId;
            if (RoleGuard.isSupplier(req)) {
                Long mid = RoleGuard.memberId(req);
                if (mid == null) { RoleGuard.deny(resp,"资源方账号未绑定分销身份，请联系营销方"); return; }
                supplierId = mid; // 不信任前端传来的 supplierId
            } else {
                supplierId = m.get("supplierId")==null ? 1 : Long.parseLong(s(m.get("supplierId")));
            }
            String title=s(m.get("title"));
            long planId=m.get("planId")==null?0:Long.parseLong(s(m.get("planId")));
            String site=s(m.get("site")); if(site.isEmpty()) site="ota";
            String destination=s(m.get("destination"));
            String budget=s(m.get("budget")); if(budget.isEmpty()) budget="0";
            long contentId=m.get("contentId")==null?0:Long.parseLong(s(m.get("contentId")));
            if(contentId<=0) contentId=1;
            b=service.submit(planId,title,supplierId,site,destination,new BigDecimal(budget),contentId);
        } else if("review".equals(action)){
            if(!RoleGuard.isAdmin(req)){ RoleGuard.deny(resp,"审核计划仅营销方可操作"); return; }
            long id=m.get("id")==null?0:Long.parseLong(s(m.get("id")));
            b=service.review(id,s(m.get("decision")),username.isEmpty()?"admin":username);
        } else b=new Bop("INVALID_PARAM","未知 action",null);
        write(resp,toR(b));
    }
}
