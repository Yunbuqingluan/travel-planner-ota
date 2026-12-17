package edu.travel.platform.controller;
import edu.travel.platform.dao.ImpactDao;
import edu.travel.platform.util.JsonUtil; import edu.travel.platform.util.RoleGuard;
import jakarta.servlet.http.*; import java.io.IOException; import java.util.*;
/** 媒体站效果回溯：资源方看自己计划带来的曝光所在文章/视频，营销方看全站 */
public class ImpactServlet extends HttpServlet {
    private final ImpactDao dao = new ImpactDao();
    @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if (!RoleGuard.inBackstage(req)) { RoleGuard.deny(resp,"媒体效果回溯仅资源方与营销方可查看"); return; }
        Long sid = RoleGuard.isAdmin(req) ? null : RoleGuard.memberId(req);
        // 营销方保持 null 看全站；仅资源方未绑定 member 时用 -1 兜底为空
        if (sid==null && RoleGuard.isSupplier(req)) sid=-1L;
        String site = req.getParameter("site");
        int limit; try { limit=Integer.parseInt(req.getParameter("limit")); } catch (Exception e) { limit=50; }
        Map<String,Object> data = new LinkedHashMap<>();
        data.put("summary", dao.summary(sid));
        data.put("byContent", dao.byContent(sid));
        data.put("detail", dao.detail(sid, site, limit));
        resp.setContentType("application/json;charset=UTF-8");
        resp.getWriter().write(JsonUtil.toJson("SUCCESS", data, "ok"));
    }
}
