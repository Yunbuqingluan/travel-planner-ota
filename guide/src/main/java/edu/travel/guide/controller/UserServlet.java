package edu.travel.guide.controller;
import edu.travel.guide.dto.*; import edu.travel.guide.service.*; import edu.travel.guide.service.impl.*; import edu.travel.guide.util.JsonUtil;
import jakarta.servlet.http.*; import java.io.IOException; import java.nio.charset.StandardCharsets; import java.util.Map;
public class UserServlet extends HttpServlet {
    private final SiteService service=new SiteServiceImpl();
    private void write(HttpServletResponse resp,R r) throws IOException { resp.getWriter().write(JsonUtil.toJson(r)); }
    private R toR(Bop b){ return "SUCCESS".equals(b.getCode())?R.ok(b.getMessage(),b.getData()):R.fail(b.getCode(),b.getMessage()); }
    @Override protected void doGet(HttpServletRequest req,HttpServletResponse resp) throws IOException {
        String action=req.getParameter("action");
        if("me".equals(action)){
            Object u=req.getSession().getAttribute("user");
            if(u==null){ write(resp,R.fail("NOT_LOGIN","未登录")); return; }
            write(resp,R.ok(u)); return;
        }
        if("logout".equals(action)){ req.getSession().invalidate(); write(resp,R.ok("已退出",null)); return; }
        write(resp,R.fail("INVALID_PARAM","未知 action"));
    }
    @Override protected void doPost(HttpServletRequest req,HttpServletResponse resp) throws IOException {
        String action=req.getParameter("action");
        String body=new String(req.getInputStream().readAllBytes(),StandardCharsets.UTF_8);
        Map<String,Object> m=JsonUtil.parseObject(body);
        String username=m.get("username")==null?"":String.valueOf(m.get("username"));
        String password=m.get("password")==null?"":String.valueOf(m.get("password"));
        if("register".equals(action)) write(resp,toR(service.register(username,password)));
        else if("login".equals(action)){
            Bop b=service.login(username,password);
            if("SUCCESS".equals(b.getCode())) req.getSession().setAttribute("user",b.getData());
            write(resp,toR(b));
        } else write(resp,R.fail("INVALID_PARAM","未知 action"));
    }
}
