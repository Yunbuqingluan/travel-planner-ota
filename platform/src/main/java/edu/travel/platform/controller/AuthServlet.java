package edu.travel.platform.controller;
import edu.travel.platform.dto.*; import edu.travel.platform.service.*; import edu.travel.platform.service.impl.*;
import edu.travel.platform.util.JsonUtil; import edu.travel.platform.util.RoleGuard;
import jakarta.servlet.http.*; import java.io.IOException; import java.nio.charset.StandardCharsets; import java.util.*;
public class AuthServlet extends HttpServlet {
    private final AuthService service=new AuthServiceImpl();
    private void write(HttpServletResponse resp,R r) throws IOException { resp.getWriter().write(JsonUtil.toJson(r)); }
    private R toR(Bop b){ return "SUCCESS".equals(b.getCode())?R.ok(b.getMessage(),b.getData()):R.fail(b.getCode(),b.getMessage()); }
    private static Map<String,Object> asMap(Object d){
        Map<String,Object> m=new LinkedHashMap<>();
        if (d instanceof Map) { for (Map.Entry<?,?> e : ((Map<?,?>)d).entrySet()) m.put(String.valueOf(e.getKey()), e.getValue()); }
        return m;
    }
    @Override protected void doGet(HttpServletRequest req,HttpServletResponse resp) throws IOException {
        String action=req.getParameter("action");
        if("verify".equals(action)){
            // 供其他站凭 token 换取统一身份（四站同源，token 存 localStorage）
            write(resp,toR(service.verify(req.getParameter("token")))); return;
        }
        if("me".equals(action) || "role".equals(action)){
            Map<String,Object> me = RoleGuard.current(req);
            if("VISITOR".equals(String.valueOf(me.get("role")))) { write(resp,R.fail("NOT_LOGIN","未登录")); return; }
            Map<String,Object> safe = new LinkedHashMap<>();
            safe.put("username", me.get("username")); safe.put("role", me.get("role"));
            safe.put("openid", me.get("openid")); safe.put("memberId", me.get("memberId")); safe.put("displayName", me.get("displayName"));
            write(resp,R.ok(safe)); return;
        }
        if("logout".equals(action)){
            String token=req.getParameter("token");
            if(token!=null && !token.isEmpty()) service.logout(token);
            req.getSession().invalidate(); write(resp,R.ok("已退出",null)); return;
        }
        if("isAdmin".equals(action)){ write(resp,R.ok(RoleGuard.isAdmin(req))); return; }
        if("members".equals(action)){
            if(!RoleGuard.isAdmin(req)){ RoleGuard.deny(resp,"仅营销方可查看分销会员"); return; }
            write(resp,R.ok(service.listMembers())); return;
        }
        if("accounts".equals(action)){
            if(!RoleGuard.isAdmin(req)){ RoleGuard.deny(resp,"仅营销方可管理会员"); return; }
            write(resp,R.ok(new edu.travel.platform.dao.AccountDao().listAccounts())); return;
        }
        write(resp,R.fail("INVALID_PARAM","未知 action"));
    }
    @Override protected void doPost(HttpServletRequest req,HttpServletResponse resp) throws IOException {
        String action=req.getParameter("action");
        String body=new String(req.getInputStream().readAllBytes(),StandardCharsets.UTF_8);
        Map<String,Object> m=JsonUtil.parseObject(body);
        String username=m.get("username")==null?"":String.valueOf(m.get("username"));
        String password=m.get("password")==null?"":String.valueOf(m.get("password"));
        // 服务端站点用 POST 校验令牌，避免 token 出现在 URL/访问日志里
        if("verify".equals(action)){
            String token=m.get("token")==null?"":String.valueOf(m.get("token"));
            write(resp,toR(service.verify(token))); return;
        }
        if("logout".equals(action)){
            String token=m.get("token")==null?"":String.valueOf(m.get("token"));
            if(!token.isEmpty()) service.logout(token);
            req.getSession().invalidate(); write(resp,R.ok("已退出",null)); return;
        }
        if("register".equals(action)){
            // 角色白名单：TOURIST/SUPPLIER 可注册，ADMIN 拒绝（Dao 层再兜底）
            String role=m.get("role")==null?"TOURIST":String.valueOf(m.get("role"));
            write(resp,toR(service.register(username,password,role))); return;
        }
        if("accountCreate".equals(action)){
            if(!RoleGuard.isAdmin(req)){ RoleGuard.deny(resp,"仅营销方可新增会员"); return; }
            String role=m.get("role")==null?"TOURIST":String.valueOf(m.get("role"));
            String dn=m.get("displayName")==null?"":String.valueOf(m.get("displayName"));
            boolean ok=new edu.travel.platform.dao.AccountDao().createAccount(username,password,role,dn);
            write(resp,ok?R.ok("会员已创建",null):R.fail("ERROR","创建失败（用户名重复或参数非法）")); return;
        }
        if("accountUpdate".equals(action)){
            if(!RoleGuard.isAdmin(req)){ RoleGuard.deny(resp,"仅营销方可维护会员"); return; }
            String dn=m.get("displayName")==null?"":String.valueOf(m.get("displayName"));
            String status=m.get("status")==null?"":String.valueOf(m.get("status"));
            boolean ok=new edu.travel.platform.dao.AccountDao().updateAccount(username,dn,status);
            write(resp,ok?R.ok("会员已更新",null):R.fail("NOT_FOUND","账号不存在")); return;
        }
        if("profileUpdate".equals(action)){
            if(!RoleGuard.isAdmin(req)){ RoleGuard.deny(resp,"仅营销方可维护会员档案"); return; }
            String role=m.get("role")==null?"":String.valueOf(m.get("role"));
            String scope=m.get("siteScope")==null?"":String.valueOf(m.get("siteScope"));
            Long mid=null;
            try { String v=m.get("memberId")==null?"":String.valueOf(m.get("memberId")); if(!v.isEmpty()) mid=Long.parseLong(v); } catch(Exception ignored){}
            boolean ok=new edu.travel.platform.dao.AccountDao().updateProfile(username,role,scope,mid);
            write(resp,ok?R.ok("会员档案已更新",null):R.fail("ERROR","更新失败（角色/站点范围非法或账号不存在）")); return;
        }
        if("login".equals(action)){
            Bop b=service.login(username,password);
            if("SUCCESS".equals(b.getCode())) {
                Map<String,Object> u = asMap(b.getData());
                req.getSession().setAttribute("user",u);
            }
            write(resp,toR(b)); return;
        }
        write(resp,R.fail("INVALID_PARAM","未知 action"));
    }
}
