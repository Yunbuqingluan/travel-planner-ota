package edu.travel.platform.dao;
import java.sql.*;
import java.util.*;
/** 投放报表 DAO：所有维度都支持按资源方收缩，避免把全站数据漏给单个资源方 */
public class ReportDao {
    private String scope(Long sid) {
        return sid == null ? "" : " AND plan_id IN (SELECT id FROM plan_audit WHERE supplier_id=?)";
    }

    public List<Map<String,Object>> byPlan(Long sid) {
        String sql = "SELECT p.id,p.title,p.promo_code,p.destination,p.status,p.supplier_id," +
                "a.username supplier,IFNULL(e.events,0) events,IFNULL(e.clicks,0) clicks," +
                "IFNULL(e.revenue,0) revenue,IFNULL(m.orders,0) orders,IFNULL(m.commission,0) commission " +
                "FROM plan_audit p " +
                "LEFT JOIN (SELECT plan_id,COUNT(*) events,SUM(event_type='CLICK') clicks," +
                "SUM(CASE WHEN billed=1 THEN unit_price ELSE 0 END) revenue FROM ad_event " +
                "WHERE plan_id IS NOT NULL GROUP BY plan_id) e ON e.plan_id=p.id " +
                "LEFT JOIN (SELECT plan_id,COUNT(*) orders,SUM(amount) commission FROM commission " +
                "WHERE plan_id IS NOT NULL GROUP BY plan_id) m ON m.plan_id=p.id " +
                "LEFT JOIN member a ON a.id=p.supplier_id " +
                (sid == null ? "" : "WHERE p.supplier_id=? ") + "ORDER BY p.id DESC";
        List<Map<String,Object>> out = new ArrayList<>();
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            if (sid != null) ps.setLong(1, sid);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String,Object> x = new LinkedHashMap<>();
                    x.put("id", rs.getLong("id")); x.put("title", rs.getString("title"));
                    x.put("promoCode", rs.getString("promo_code")); x.put("destination", rs.getString("destination"));
                    x.put("status", rs.getString("status")); x.put("supplier", rs.getString("supplier"));
                    x.put("events", rs.getLong("events")); x.put("clicks", rs.getLong("clicks"));
                    x.put("revenue", rs.getBigDecimal("revenue")); x.put("orders", rs.getLong("orders"));
                    x.put("commission", rs.getBigDecimal("commission"));
                    out.add(x);
                }
            }
        } catch (SQLException ignored) {}
        return out;
    }

    public List<Map<String,Object>> bySite(Long sid) {
        String sql = "SELECT IFNULL(site,'未知') site,COUNT(*) events,SUM(event_type='CLICK') clicks," +
                "SUM(CASE WHEN billed=1 THEN unit_price ELSE 0 END) revenue FROM ad_event WHERE 1=1" +
                scope(sid) + " GROUP BY site ORDER BY events DESC";
        List<Map<String,Object>> out = new ArrayList<>();
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            if (sid != null) ps.setLong(1, sid);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String,Object> x = new LinkedHashMap<>();
                    x.put("site", rs.getString("site")); x.put("events", rs.getLong("events"));
                    x.put("clicks", rs.getLong("clicks")); x.put("revenue", rs.getBigDecimal("revenue"));
                    out.add(x);
                }
            }
        } catch (SQLException ignored) {}
        return out;
    }

    public List<Map<String,Object>> byDay(Long sid) {
        String sql = "SELECT DATE(created_at) day,COUNT(*) events,SUM(event_type='CLICK') clicks," +
                "SUM(CASE WHEN billed=1 THEN unit_price ELSE 0 END) revenue FROM ad_event WHERE 1=1" +
                scope(sid) + " GROUP BY DATE(created_at) ORDER BY day DESC LIMIT 14";
        List<Map<String,Object>> out = new ArrayList<>();
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            if (sid != null) ps.setLong(1, sid);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String,Object> x = new LinkedHashMap<>();
                    x.put("day", rs.getString("day")); x.put("events", rs.getLong("events"));
                    x.put("clicks", rs.getLong("clicks")); x.put("revenue", rs.getBigDecimal("revenue"));
                    out.add(x);
                }
            }
        } catch (SQLException ignored) {}
        return out;
    }

    public Map<String,Object> summary(Long sid) {
        Map<String,Object> m = new LinkedHashMap<>();
        String ps = sid == null ? "" : " WHERE supplier_id=?";
        String pc = sid == null ? "" : " WHERE p.supplier_id=?";
        try (Connection c = DBUtil.getConnection()) {
            m.put("plans", one(c, "SELECT COUNT(*) FROM plan_audit" + ps, sid));
            m.put("approved", one(c, "SELECT COUNT(*) FROM plan_audit WHERE status='APPROVED'" +
                    (sid == null ? "" : " AND supplier_id=?"), sid));
            m.put("campaigns", one(c, "SELECT COUNT(*) FROM ad_campaign c JOIN plan_audit p ON p.id=c.plan_id" + pc, sid));
            m.put("events", one(c, "SELECT COUNT(*) FROM ad_event WHERE 1=1" + scope(sid), sid));
            m.put("attributed", one(c, "SELECT COUNT(*) FROM ad_event WHERE plan_id IS NOT NULL" + scope(sid), sid));
            m.put("adRevenue", one(c, "SELECT COALESCE(SUM(unit_price),0) FROM ad_event WHERE billed=1" + scope(sid), sid));
            m.put("attributedCommission", one(c,
                    "SELECT COALESCE(SUM(amount),0) FROM commission WHERE plan_id IS NOT NULL" + scope(sid), sid));
        } catch (SQLException ignored) {}
        return m;
    }

    private Object one(Connection c, String sql, Long sid) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            if (sid != null) ps.setLong(1, sid);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? rs.getObject(1) : 0; }
        }
    }
}
