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
        String action0 = req.getParameter("action");
        boolean siteSubmit = "submit".equals(action0) && "SITE_SUPPLIER".equals(RoleGuard.role(req));
        if(!RoleGuard.inBackstage(req) && !siteSubmit){ RoleGuard.deny(resp,"请先登录资源方或营销方账号"); return; }
        String username = s(RoleGuard.current(req).get("username"));
        String body=new String(req.getInputStream().readAllBytes(),StandardCharsets.UTF_8);
        Map<String,Object> m=JsonUtil.parseObject(body);
        String action=req.getParameter("action"); Bop b;
        if("submit".equals(action)){
            long supplierId;
            String callerRole = RoleGuard.role(req);
            boolean siteSupplier = "SITE_SUPPLIER".equals(callerRole);
            if (RoleGuard.isSupplier(req) || siteSupplier) {
                Long mid = RoleGuard.memberId(req);
                if (mid == null) {
                    // 站点资源方账号未绑定 member 时，按站点归属取一个资源方机器账号，绝不信任前端
                    String scope = RoleGuard.siteScope(req);
                    if (siteSupplier && "OTA".equalsIgnoreCase(String.valueOf(scope))) mid = 1L;
                    else if (siteSupplier && "GUIDE".equalsIgnoreCase(String.valueOf(scope))) mid = 2L;
                    else if (siteSupplier && "VLOG".equalsIgnoreCase(String.valueOf(scope))) mid = 3L;
                }
                if (mid == null) { RoleGuard.deny(resp,"资源方账号未绑定分销身份，请联系营销方"); return; }
                supplierId = mid; // 身份从账号推导，前端 supplierId 一律忽略
            } else {
                supplierId = m.get("supplierId")==null ? 1 : Long.parseLong(s(m.get("supplierId")));
            }
            String title=s(m.get("title"));
            long planId=m.get("planId")==null?0:Long.parseLong(s(m.get("planId")));
            String site=s(m.get("site")); if(site.isEmpty()) site="ota";
            String destination=s(m.get("destination"));
            String budget=s(m.get("budget")); if(budget.isEmpty()) budget="0";
            long contentId=m.get("contentId")==null?0:Long.parseLong(s(m.get("contentId")));
            // 素材优先：materialId 必须真实存在，避免前端伪造素材
            long materialId=m.get("materialId")==null?0:Long.parseLong(s(m.get("materialId")));
            if(materialId>0){
                Long exists=new edu.travel.platform.dao.MaterialDao().findId(materialId);
                if(exists==null){ RoleGuard.deny(resp,"所选素材不存在"); return; }
                contentId=materialId;
            }
            if(contentId<=0) contentId=1;
            BigDecimal bd;
            try { bd=new BigDecimal(budget); } catch(Exception e){ bd=BigDecimal.ZERO; }
            if(bd.compareTo(BigDecimal.ZERO)<=0){ RoleGuard.deny(resp,"预算必须大于 0"); return; }
            b=service.submit(planId,title,supplierId,site,destination,bd,contentId);
        } else if("review".equals(action)){
            if(!RoleGuard.isAdmin(req)){ RoleGuard.deny(resp,"审核计划仅营销方可操作"); return; }
            long id=m.get("id")==null?0:Long.parseLong(s(m.get("id")));
            b=service.review(id,s(m.get("decision")),username.isEmpty()?"admin":username);
        } else b=new Bop("INVALID_PARAM","未知 action",null);
        write(resp,toR(b));
    }
}
