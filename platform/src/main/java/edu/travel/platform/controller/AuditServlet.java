package edu.travel.platform.controller;
import edu.travel.platform.dto.*; import edu.travel.platform.service.*; import edu.travel.platform.service.impl.*;
import edu.travel.platform.util.JsonUtil; import edu.travel.platform.util.AdminGuard;
import jakarta.servlet.http.*; import java.io.IOException; import java.nio.charset.StandardCharsets; import java.util.Map;
public class AuditServlet extends HttpServlet {
    private final AuditService service=new AuditServiceImpl();
    private void write(HttpServletResponse resp,R r) throws IOException { resp.getWriter().write(JsonUtil.toJson(r)); }
    private R toR(Bop b){ return "SUCCESS".equals(b.getCode())?R.ok(b.getMessage(),b.getData()):R.fail(b.getCode(),b.getMessage()); }
    @Override protected void doGet(HttpServletRequest req,HttpServletResponse resp) throws IOException {
        if(!AdminGuard.isAdmin(req)){ AdminGuard.deny(resp); return; }
        write(resp,R.ok(service.list()));
    }
    @Override protected void doPost(HttpServletRequest req,HttpServletResponse resp) throws IOException {
        Object u=req.getSession().getAttribute("user"); String reviewer="anonymous";
        if(u!=null && u instanceof Map) reviewer=String.valueOf(((Map<?,?>)u).get("username"));
        String body=new String(req.getInputStream().readAllBytes(),StandardCharsets.UTF_8);
        Map<String,Object> m=JsonUtil.parseObject(body);
        String action=req.getParameter("action"); Bop b;
        if("submit".equals(action)){
            String title=m.get("title")==null?"":String.valueOf(m.get("title"));
            long planId=m.get("planId")==null?0:Long.parseLong(String.valueOf(m.get("planId")));
            b=service.submit(planId,title,1);
        } else if("review".equals(action)){
            if(!AdminGuard.isAdmin(req)){ AdminGuard.deny(resp); return; }
            long id=m.get("id")==null?0:Long.parseLong(String.valueOf(m.get("id")));
            String decision=m.get("decision")==null?"":String.valueOf(m.get("decision"));
            b=service.review(id,decision,reviewer);
        } else b=new Bop("INVALID_PARAM","未知 action",null);
        write(resp,toR(b));
    }
}
