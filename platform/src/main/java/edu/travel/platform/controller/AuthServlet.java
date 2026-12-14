package edu.travel.platform.controller;
import edu.travel.platform.dto.*; import edu.travel.platform.service.*; import edu.travel.platform.service.impl.*;
import edu.travel.platform.util.JsonUtil; import edu.travel.platform.util.AdminGuard;
import jakarta.servlet.http.*; import java.io.IOException; import java.nio.charset.StandardCharsets; import java.util.Map;
public class AuthServlet extends HttpServlet {
    private final AuthService service=new AuthServiceImpl();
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
        if("isAdmin".equals(action)){ write(resp,R.ok(AdminGuard.isAdmin(req))); return; }
        if("members".equals(action)){
            if(!AdminGuard.isAdmin(req)){ AdminGuard.deny(resp); return; }
            write(resp,R.ok(service.listMembers())); return;
        }
        write(resp,R.fail("INVALID_PARAM","未知 action"));
    }
    @Override protected void doPost(HttpServletRequest req,HttpServletResponse resp) throws IOException {
        String action=req.getParameter("action");
        String body=new String(req.getInputStream().readAllBytes(),StandardCharsets.UTF_8);
        Map<String,Object> m=JsonUtil.parseObject(body);
        String username=m.get("username")==null?"":String.valueOf(m.get("username"));
        String password=m.get("password")==null?"":String.valueOf(m.get("password"));
        if("register".equals(action)){
            String role=m.get("role")==null?"WEBMASTER":String.valueOf(m.get("role"));
            write(resp,toR(service.register(username,password,role)));
        } else if("login".equals(action)){
            Bop b=service.login(username,password);
            if("SUCCESS".equals(b.getCode())) req.getSession().setAttribute("user",b.getData());
            write(resp,toR(b));
        } else write(resp,R.fail("INVALID_PARAM","未知 action"));
    }
}
