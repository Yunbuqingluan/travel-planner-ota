package edu.travel.platform.controller;
import edu.travel.platform.service.*; import edu.travel.platform.service.impl.*;
import edu.travel.platform.util.RoleGuard; import edu.travel.platform.util.JsonUtil;
import jakarta.servlet.http.*; import java.io.IOException; import java.util.*;
/** 效果报表：营销方看全站，资源方只看自己计划带来的数据 */
public class ReportServlet extends HttpServlet {
    private final ReportService service = new ReportServiceImpl();
    private Long scope(HttpServletRequest req) {
        if (RoleGuard.isAdmin(req)) return null;
        Long id = RoleGuard.memberId(req);
        return id == null ? -1L : id;
    }
    @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if (!RoleGuard.inBackstage(req)) { RoleGuard.deny(resp,"报表仅资源方与营销方可查看"); return; }
        Long sid = scope(req);
        String group = req.getParameter("group");
        Object data;
        if ("plan".equals(group)) data = service.byPlan(sid);
        else if ("site".equals(group)) data = service.bySite(sid);
        else if ("day".equals(group)) data = service.byDay(sid);
        else if ("product".equals(group)) data = service.byProduct(sid);
        else if ("summary".equals(group)) data = service.summary(sid);
        else {
            Map<String,Object> all = new LinkedHashMap<>();
            all.put("summary", service.summary(sid));
            all.put("plans", service.byPlan(sid));
            all.put("sites", service.bySite(sid));
            all.put("days", service.byDay(sid));
            all.put("products", service.byProduct(sid));
            data = all;
        }
        resp.setContentType("application/json;charset=UTF-8");
        resp.getWriter().write(JsonUtil.toJson("SUCCESS", data, "ok"));
    }
}
