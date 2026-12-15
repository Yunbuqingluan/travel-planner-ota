package edu.travel.platform.dao;
import java.math.BigDecimal;
import java.sql.*;
import java.util.*;
/** 分销计划审核 DAO；supplierId 为 null 表示营销方全站视图 */
public class PlanAuditDao {
    public String submit(long planId, String title, long supplierId, String site,
                         String destination, BigDecimal budget, long contentId) {
        try (Connection c = DBUtil.getConnection()) {
            try (PreparedStatement ps = c.prepareStatement(
                    "SELECT id FROM plan_audit WHERE plan_id=? AND status='PENDING'")) {
                ps.setLong(1, planId);
                try (ResultSet rs = ps.executeQuery()) { if (rs.next()) return "DUPLICATE"; }
            }
            String sql = "INSERT INTO plan_audit(plan_id,title,supplier_id,site,destination,budget,budget_limit,content_id,status) " +
                    "VALUES(?,?,?,?,?,?,?,?,'PENDING')";
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setLong(1, planId); ps.setString(2, title); ps.setLong(3, supplierId);
                ps.setString(4, site); ps.setString(5, destination); ps.setBigDecimal(6, budget);
                ps.setBigDecimal(7, budget); ps.setLong(8, contentId); ps.executeUpdate();
            }
            return "SUCCESS";
        } catch (SQLException e) { return "ERROR"; }
    }

    public String review(long id, String decision, String reviewer) {
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(
                "UPDATE plan_audit SET status=?,reviewer=?,reviewed_at=NOW() WHERE id=? AND status='PENDING'")) {
            ps.setString(1, decision); ps.setString(2, reviewer); ps.setLong(3, id);
            return ps.executeUpdate() > 0 ? "SUCCESS" : "STATE_CONFLICT";
        } catch (SQLException e) { return "ERROR"; }
    }

    public Map<String,Object> detail(long id) {
        String sql = "SELECT id,plan_id,title,status,supplier_id,site,destination,budget,budget_limit,budget_used,content_id,promo_code " +
                "FROM plan_audit WHERE id=?";
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Map<String,Object> m = new LinkedHashMap<>();
                    m.put("id", rs.getLong("id")); m.put("planId", rs.getLong("plan_id"));
                    m.put("title", rs.getString("title")); m.put("status", rs.getString("status"));
                    m.put("supplierId", rs.getLong("supplier_id")); m.put("site", rs.getString("site"));
                    m.put("destination", rs.getString("destination")); m.put("budget", rs.getBigDecimal("budget"));
                    m.put("budgetLimit", rs.getBigDecimal("budget_limit")); m.put("budgetUsed", rs.getBigDecimal("budget_used"));
                    m.put("contentId", rs.getLong("content_id")); m.put("promoCode", rs.getString("promo_code"));
                    return m;
                }
            }
        } catch (SQLException ignored) {}
        return null;
    }

    public boolean setPromo(long id, String promo) {
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(
                "UPDATE plan_audit SET promo_code=? WHERE id=? AND (promo_code IS NULL OR promo_code='')")) {
            ps.setString(1, promo); ps.setLong(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { return false; }
    }

    public List<Map<String,Object>> list(Long supplierId) {
        List<Map<String,Object>> out = new ArrayList<>();
        String sql = "SELECT p.*,a.username supplier FROM plan_audit p LEFT JOIN member a ON a.id=p.supplier_id " +
                (supplierId == null ? "" : "WHERE p.supplier_id=? ") + "ORDER BY p.id DESC";
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            if (supplierId != null) ps.setLong(1, supplierId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String,Object> m = new LinkedHashMap<>();
                    m.put("id", rs.getLong("id")); m.put("planId", rs.getLong("plan_id"));
                    m.put("title", rs.getString("title")); m.put("status", rs.getString("status"));
                    m.put("supplierId", rs.getLong("supplier_id")); m.put("supplier", rs.getString("supplier"));
                    m.put("site", rs.getString("site")); m.put("destination", rs.getString("destination"));
                    m.put("budget", rs.getBigDecimal("budget"));
                    m.put("budgetLimit", rs.getBigDecimal("budget_limit")); m.put("budgetUsed", rs.getBigDecimal("budget_used"));
                    m.put("contentId", rs.getLong("content_id"));
                    m.put("promoCode", rs.getString("promo_code")); m.put("reviewer", rs.getString("reviewer"));
                    out.add(m);
                }
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
        return out;
    }
}
