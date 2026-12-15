package edu.travel.platform.controller;
import edu.travel.platform.dao.MediaDao;
import edu.travel.platform.util.JsonUtil; import edu.travel.platform.util.RoleGuard;
import jakarta.servlet.http.*; import java.io.IOException; import java.util.*;
/** 媒体站结算：WEBMASTER 只看本站；ADMIN 可看全站；其它角色拒绝 */
public class MediaServlet extends HttpServlet {
    private final MediaDao dao = new MediaDao();
    @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String role = RoleGuard.role(req);
        String site = null;
        if (RoleGuard.isWebmaster(req)) {
            site = RoleGuard.siteScope(req);
            if (site == null || "ALL".equals(site) || "PLATFORM".equals(site)) {
                RoleGuard.deny(resp, "媒体站长未绑定站点"); return;
            }
        } else if (!RoleGuard.isAdmin(req)) {
            RoleGuard.deny(resp, "仅媒体站长或营销方可查看结算"); return;
        }
        String view = req.getParameter("view");
        Object data;
        if ("detail".equals(view)) {
            data = dao.detail(site);
        } else {
            Map<String,Object> all = new LinkedHashMap<>();
            all.put("summary", dao.summary(site));
            all.put("detail", dao.detail(site));
            data = all;
        }
        resp.setContentType("application/json;charset=UTF-8");
        resp.getWriter().write(JsonUtil.toJson("SUCCESS", data, "ok"));
    }
}
