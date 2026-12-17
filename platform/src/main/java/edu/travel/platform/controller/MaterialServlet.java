package edu.travel.platform.controller;
import edu.travel.platform.dao.MaterialDao;
import edu.travel.platform.util.JsonUtil; import edu.travel.platform.util.RoleGuard;
import jakarta.servlet.http.*; import java.io.IOException; import java.nio.charset.StandardCharsets; import java.util.Map;
/** 投放素材：按资源方归属隔离，资源方可自建素材 */
public class MaterialServlet extends HttpServlet {
    private final MaterialDao dao = new MaterialDao();
    private String s(Object o){ return o==null?"":String.valueOf(o); }
    @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Long owner = RoleGuard.isAdmin(req) ? null : RoleGuard.memberId(req);
        resp.setContentType("application/json;charset=UTF-8");
        resp.getWriter().write(JsonUtil.toJson("SUCCESS", dao.list(req.getParameter("site"), owner), "ok"));
    }
    @Override protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if (!RoleGuard.inBackstage(req)) { RoleGuard.deny(resp, "仅资源方可新建素材"); return; }
        String body = new String(req.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        Map<String,Object> m = JsonUtil.parseObject(body);
        String title = s(m.get("title")).trim();
        if (title.isEmpty()) { RoleGuard.deny(resp, "素材标题不能为空"); return; }
        Long owner = RoleGuard.memberId(req);
        long id = dao.create(title, s(m.get("site")).isEmpty()?"OTA":s(m.get("site")),
                s(m.get("destination")), s(m.get("landingUrl")),
                m.get("refId")==null?0:Long.parseLong(s(m.get("refId"))), owner);
        resp.setContentType("application/json;charset=UTF-8");
        resp.getWriter().write(id>0 ? JsonUtil.toJson("SUCCESS", id, "素材已创建")
                : JsonUtil.toJson("ERROR", null, "素材创建失败（标题可能重复）"));
    }
}
