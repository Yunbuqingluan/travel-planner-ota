package edu.travel.platform.controller;
import edu.travel.platform.dao.MediaDao;
import edu.travel.platform.util.JsonUtil; import edu.travel.platform.util.RoleGuard;
import jakarta.servlet.http.*; import java.io.IOException; import java.nio.charset.StandardCharsets; import java.util.*;
/** 媒体站结算：WEBMASTER 只看本站；ADMIN 可看全站并维护分成配置；其它角色拒绝 */
public class MediaServlet extends HttpServlet {
    private final MediaDao dao = new MediaDao();
    @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String site = requireSite(req, resp);
        if (site == null && !RoleGuard.isAdmin(req)) return; // ADMIN 的 site 为 null 表示全站
        String view = req.getParameter("view");
        Object data;
        if ("config".equals(view)) {
            if (!RoleGuard.isAdmin(req)) { RoleGuard.deny(resp, "分成配置仅营销方可查看"); return; }
            Map<String,Object> all = new LinkedHashMap<>();
            all.put("config", dao.config()); all.put("log", dao.configLog());
            data = all;
        } else if ("detail".equals(view)) {
            data = dao.detail(site);
        } else {
            Map<String,Object> all = new LinkedHashMap<>();
            all.put("summary", dao.summary(site));
            all.put("detail", dao.detail(site));
            if (RoleGuard.isAdmin(req)) { all.put("config", dao.config()); all.put("log", dao.configLog()); }
            data = all;
        }
        write(resp, data);
    }

    @Override protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if (!RoleGuard.isAdmin(req)) { RoleGuard.deny(resp, "结算与配置操作仅营销方可执行"); return; }
        Map<String,Object> m = JsonUtil.parseObject(new String(req.getInputStream().readAllBytes(), StandardCharsets.UTF_8));
        String action = m.get("action") == null ? "" : String.valueOf(m.get("action"));
        Object data = null; String message = "ok";
        if ("config".equals(action)) {
            boolean ok = dao.updateConfig(s(m.get("configKey")), s(m.get("configValue")), RoleGuard.username(req));
            data = dao.config(); message = ok ? "配置已更新并记录变更" : "配置更新失败";
        } else if ("settle".equals(action)) {
            String batch = "MEDIA-" + new java.text.SimpleDateFormat("yyyyMMddHHmmss").format(new java.util.Date());
            int n = dao.settleMedia(s(m.get("ids")), batch);
            Map<String,Object> r = new LinkedHashMap<>(); r.put("done", n); r.put("batchNo", batch);
            data = r; message = "已结算 " + n + " 笔媒体分成";
        }
        write(resp, data, message);
    }

    /** 校验并取站点：WEBMASTER 本站、ADMIN 可全站(null)、其它拒绝 */
    private String requireSite(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if (RoleGuard.isWebmaster(req)) {
            String site = RoleGuard.siteScope(req);
            if (site == null || "ALL".equals(site) || "PLATFORM".equals(site)) {
                RoleGuard.deny(resp, "媒体站长未绑定站点"); return null;
            }
            return site;
        }
        if (RoleGuard.isAdmin(req)) return null;
        RoleGuard.deny(resp, "仅媒体站长或营销方可查看结算"); return null;
    }
    private String s(Object o) { return o == null ? "" : String.valueOf(o); }
    private void write(HttpServletResponse resp, Object data) throws IOException { write(resp, data, "ok"); }
    private void write(HttpServletResponse resp, Object data, String msg) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        resp.getWriter().write(JsonUtil.toJson("SUCCESS", data, msg));
    }
}
