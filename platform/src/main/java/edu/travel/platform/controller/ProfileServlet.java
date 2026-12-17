package edu.travel.platform.controller;
import edu.travel.platform.service.*; import edu.travel.platform.service.impl.*;
import edu.travel.platform.util.JsonUtil; import edu.travel.platform.util.AdminGuard; import edu.travel.platform.util.RoleGuard;
import jakarta.servlet.http.*; import java.io.IOException; import java.nio.charset.StandardCharsets; import java.util.*;
public class ProfileServlet extends HttpServlet {
    private final DataService service = new DataServiceImpl();
    @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String openid = req.getParameter("openid");
        if (openid == null) openid = "";
        String action = req.getParameter("action");
        Object data;
        if ("recommend".equals(action)) data = service.recommend(openid);
        else if ("behaviors".equals(action)) {
            if(!AdminGuard.isAdmin(req)){ AdminGuard.deny(resp); return; }
            data = new edu.travel.platform.dao.DataDao().behaviors(openid);
        } else {
            if(!AdminGuard.isAdmin(req)){ AdminGuard.deny(resp); return; }
            data = service.profile(openid);
        }
        resp.setContentType("application/json;charset=UTF-8");
        resp.getWriter().write(JsonUtil.toJson("SUCCESS", data, openid.isEmpty() ? "未指定 openid" : "ok"));
    }
    /** 管理员维护用户画像 */
    @Override protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if(!AdminGuard.isAdmin(req)){ AdminGuard.deny(resp); return; }
        String body=new String(req.getInputStream().readAllBytes(),StandardCharsets.UTF_8);
        Map<String,Object> m=JsonUtil.parseObject(body);
        String openid=m.get("openid")==null?"":String.valueOf(m.get("openid"));
        String dest=m.get("topDestination")==null?"":String.valueOf(m.get("topDestination"));
        int count=m.get("behaviorCount")==null?0:Integer.parseInt(String.valueOf(m.get("behaviorCount")));
        String remark=m.get("remark")==null?"":String.valueOf(m.get("remark"));
        String who=String.valueOf(RoleGuard.current(req).get("username"));
        edu.travel.platform.dao.DataDao dao=new edu.travel.platform.dao.DataDao();
        boolean ok=dao.upsertProfile(openid,dest,count,who,remark);
        resp.setContentType("application/json;charset=UTF-8");
        resp.getWriter().write(JsonUtil.toJson(ok?"SUCCESS":"ERROR",ok,ok?"画像已更新":"更新失败"));
    }
}
