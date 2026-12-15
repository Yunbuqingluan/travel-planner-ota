package edu.travel.guide.controller;
import edu.travel.guide.dao.DBUtil; import edu.travel.guide.dto.R;
import edu.travel.guide.util.IdentityGuard; import edu.travel.guide.util.JsonUtil;
import jakarta.servlet.http.*;
import java.io.IOException; import java.nio.charset.StandardCharsets; import java.sql.*; import java.util.*;
/** 收藏与浏览足迹：身份取平台令牌，本站只存内容引用 id */
public class EngagementServlet extends HttpServlet {
    @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        Map<String,Object> me = IdentityGuard.current(req);
        if (me == null) { IdentityGuard.deny(resp,"NOT_LOGIN","请先登录"); return; }
        String type = req.getParameter("type");
        String table = table(type);
        if (table == null) { resp.getWriter().write(JsonUtil.toJson(R.fail("INVALID_PARAM","type 只能是 favorite 或 history"))); return; }
        List<Map<String,Object>> list = new ArrayList<>();
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT ref_id,created_at FROM " + table + " WHERE openid=? ORDER BY created_at DESC")) {
            ps.setString(1, IdentityGuard.openid(me));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String,Object> row = new LinkedHashMap<>();
                    row.put("refId", rs.getLong("ref_id"));
                    row.put("createdAt", rs.getTimestamp("created_at") == null ? "" : rs.getTimestamp("created_at").toString());
                    list.add(row);
                }
            }
        } catch (SQLException e) { resp.getWriter().write(JsonUtil.toJson(R.fail("ERROR","读取失败: "+e.getMessage()))); return; }
        resp.getWriter().write(JsonUtil.toJson(R.ok(list)));
    }
    @Override protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        Map<String,Object> me = IdentityGuard.current(req);
        if (me == null) { IdentityGuard.deny(resp,"NOT_LOGIN","请先登录"); return; }
        String body = new String(req.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        Map<String,Object> m = JsonUtil.parseObject(body);
        String table = table(str(m.get("type")));
        long refId = m.get("refId") == null ? 0 : Long.parseLong(String.valueOf(m.get("refId")));
        if (table == null || refId <= 0) { resp.getWriter().write(JsonUtil.toJson(R.fail("INVALID_PARAM","参数错误"))); return; }
        String openid = IdentityGuard.openid(me);
        boolean add = !"0".equals(str(m.get("add")));
        try (Connection c = DBUtil.getConnection()) {
            String sql;
            if ("favorite".equals(table)) sql = add
                ? "INSERT IGNORE INTO favorite(openid,ref_id) VALUES(?,?)"
                : "DELETE FROM favorite WHERE openid=? AND ref_id=?";
            else sql = "INSERT INTO history(openid,ref_id) VALUES(?,?) ON DUPLICATE KEY UPDATE created_at=NOW()";
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setString(1, openid); ps.setLong(2, refId); ps.executeUpdate();
            }
        } catch (SQLException e) { resp.getWriter().write(JsonUtil.toJson(R.fail("ERROR","保存失败: "+e.getMessage()))); return; }
        resp.getWriter().write(JsonUtil.toJson(R.ok(true)));
    }
    private static String table(String type) {
        if ("favorite".equals(type)) return "favorite";
        if ("history".equals(type)) return "history";
        return null;
    }
    private static String str(Object o) { return o == null ? "" : String.valueOf(o); }
}
