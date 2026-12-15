package edu.travel.platform.controller;
import edu.travel.platform.service.*; import edu.travel.platform.service.impl.*;
import edu.travel.platform.util.RoleGuard; import edu.travel.platform.util.JsonUtil;
import jakarta.servlet.http.*;
import java.io.IOException; import java.nio.charset.StandardCharsets; import java.util.*;
/** 投放活动：公开推广码可查；列表/启停按角色隔离，资源方只能操作自己的活动 */
public class CampaignServlet extends HttpServlet {
    private final CampaignService service = new CampaignServiceImpl();
    private void out(HttpServletResponse r, String code, Object data, String msg) throws IOException {
        r.setContentType("application/json;charset=UTF-8");
        r.getWriter().write(JsonUtil.toJson(code, data, msg));
    }
    private Long scope(HttpServletRequest req) {
        if (RoleGuard.isAdmin(req)) return null;
        Long id = RoleGuard.memberId(req);
        return id == null ? -1L : id;
    }
    @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String action = req.getParameter("action");
        if ("public".equals(action)) {
            String promo = req.getParameter("promo");
            Map<String,Object> m = promo == null ? null : service.findByPromo(promo);
            out(resp, m == null ? "NOT_FOUND" : "SUCCESS", m, m == null ? "推广码无效或活动已下线" : "ok");
            return;
        }
        if (!RoleGuard.inBackstage(req)) { RoleGuard.deny(resp,"投放活动仅资源方与营销方可查看"); return; }
        out(resp, "SUCCESS", service.list(scope(req)), "ok");
    }
    @Override protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if (!RoleGuard.inBackstage(req)) { RoleGuard.deny(resp,"请先登录后再操作投放活动"); return; }
        String body = new String(req.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        Map<String,Object> m = JsonUtil.parseObject(body);
        long id = m.get("id") == null ? 0 : Long.parseLong(String.valueOf(m.get("id")));
        boolean ok = id > 0 && service.toggle(id, scope(req));
        out(resp, ok ? "SUCCESS" : "ERROR", null, ok ? "投放状态已切换" : "活动不存在或不属于当前账号");
    }
}
