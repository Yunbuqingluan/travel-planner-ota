package edu.travel.platform.dao;
import java.sql.*;
import java.util.*;
/** 投放活动 DAO：supplierId 为 null 表示营销方全站，否则只查该资源方的计划 */
public class CampaignDao {
    public int activate(long planId, String promoCode, long contentId, String site, String slot) {
        String sql = "INSERT IGNORE INTO ad_campaign(plan_id,promo_code,content_id,site,slot,status) VALUES(?,?,?,?,?,'ON')";
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, planId); ps.setString(2, promoCode); ps.setLong(3, contentId);
            ps.setString(4, site); ps.setString(5, slot);
            return ps.executeUpdate();
        } catch (SQLException e) { return 0; }
    }

    public List<Map<String,Object>> list(Long supplierId) {
        List<Map<String,Object>> out = new ArrayList<>();
        String sql = "SELECT c.id,c.plan_id,c.promo_code,c.content_id,c.site,c.slot,c.status,c.created_at," +
                "p.title,p.destination,a.username supplier " +
                "FROM ad_campaign c LEFT JOIN plan_audit p ON p.id=c.plan_id " +
                "LEFT JOIN member a ON a.id=p.supplier_id " +
                (supplierId == null ? "" : "WHERE p.supplier_id=? ") + "ORDER BY c.id DESC";
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            if (supplierId != null) ps.setLong(1, supplierId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String,Object> m = new LinkedHashMap<>();
                    m.put("id", rs.getLong("id")); m.put("planId", rs.getLong("plan_id"));
                    m.put("promoCode", rs.getString("promo_code")); m.put("contentId", rs.getLong("content_id"));
                    m.put("site", rs.getString("site")); m.put("slot", rs.getString("slot"));
                    m.put("status", rs.getString("status")); m.put("createdAt", rs.getString("created_at"));
                    m.put("title", rs.getString("title")); m.put("destination", rs.getString("destination"));
                    m.put("supplier", rs.getString("supplier"));
                    out.add(m);
                }
            }
        } catch (SQLException ignored) {}
        return out;
    }

    public Map<String,Object> findByPromo(String promo) {
        String sql = "SELECT c.promo_code,c.site,c.slot,c.status,p.title,p.destination,p.budget,a.username supplier " +
                "FROM ad_campaign c LEFT JOIN plan_audit p ON p.id=c.plan_id " +
                "LEFT JOIN member a ON a.id=p.supplier_id WHERE c.promo_code=? LIMIT 1";
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, promo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Map<String,Object> m = new LinkedHashMap<>();
                    m.put("promoCode", rs.getString("promo_code")); m.put("site", rs.getString("site"));
                    m.put("slot", rs.getString("slot")); m.put("status", rs.getString("status"));
                    m.put("title", rs.getString("title")); m.put("destination", rs.getString("destination"));
                    m.put("budget", rs.getObject("budget")); m.put("supplier", rs.getString("supplier"));
                    return m;
                }
            }
        } catch (SQLException ignored) {}
        return null;
    }

    /** 条件启停：resourceId 非空时只能改自己计划下的活动 */
    public boolean toggle(long id, String status, Long supplierId) {
        String sql = "UPDATE ad_campaign c JOIN plan_audit p ON p.id=c.plan_id SET c.status=? " +
                "WHERE c.id=? AND c.status<>?" + (supplierId == null ? "" : " AND p.supplier_id=?");
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, status); ps.setLong(2, id); ps.setString(3, status);
            if (supplierId != null) ps.setLong(4, supplierId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { return false; }
    }

    public Map<String,Object> attribution(String promo) {
        String sql = "SELECT c.id campaign_id,c.plan_id,c.site,c.content_id FROM ad_campaign c WHERE c.promo_code=? AND c.status='ON' LIMIT 1";
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, promo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Map<String,Object> m = new LinkedHashMap<>();
                    m.put("campaignId", rs.getLong("campaign_id")); m.put("planId", rs.getLong("plan_id"));
                    m.put("site", rs.getString("site")); m.put("contentId", rs.getLong("content_id"));
                    return m;
                }
            }
        } catch (SQLException ignored) {}
        return null;
    }
}
