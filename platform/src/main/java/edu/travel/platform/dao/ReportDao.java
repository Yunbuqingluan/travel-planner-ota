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

    /** 产品维度：曝光点击来自 ad_event.product_id，订单佣金来自 commission.product_id；用素材标题做展示名 */
    public List<Map<String,Object>> byProduct(Long sid) {
        String sql = "SELECT product_id," +
                "COALESCE((SELECT m.title FROM material m WHERE m.ref_id=x.product_id LIMIT 1)," +
                "(SELECT r.title FROM recommend_content r WHERE r.ref_id=x.product_id LIMIT 1),'产品'+x.product_id) product_title," +
                "SUM(events) events,SUM(clicks) clicks,SUM(revenue) revenue," +
                "SUM(orders) orders,SUM(commission) commission FROM (" +
                "SELECT product_id,COUNT(*) events,SUM(event_type='CLICK') clicks," +
                "SUM(CASE WHEN billed=1 THEN unit_price ELSE 0 END) revenue,0 orders,0 commission " +
                "FROM ad_event WHERE product_id IS NOT NULL" + scope(sid) + " GROUP BY product_id " +
                "UNION ALL " +
                "SELECT product_id,0,0,0,COUNT(*) orders,SUM(amount) commission " +
                "FROM commission WHERE product_id IS NOT NULL" + (sid == null ? "" : " AND member_id=?") +
                " GROUP BY product_id) x GROUP BY product_id ORDER BY SUM(events+orders) DESC";
        List<Map<String,Object>> out = new ArrayList<>();
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            int i=1;
            if (sid != null) ps.setLong(i++, sid);      // ad_event scope 的 plan_id 子查询参数
            if (sid != null) ps.setLong(i++, sid);      // commission.member_id
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String,Object> x = new LinkedHashMap<>();
                    x.put("productId", rs.getLong("product_id"));
                    x.put("productTitle", rs.getString("product_title"));
                    x.put("events", rs.getLong("events")); x.put("clicks", rs.getLong("clicks"));
                    x.put("revenue", rs.getBigDecimal("revenue")); x.put("orders", rs.getLong("orders"));
                    x.put("commission", rs.getBigDecimal("commission"));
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
