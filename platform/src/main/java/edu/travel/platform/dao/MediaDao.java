package edu.travel.platform.dao;
import java.sql.*;
import java.util.*;
/** 媒体站结算 DAO：只按归属站点查询，站长拿不到别的站数据 */
public class MediaDao {
    /** 站点汇总：曝光/点击/收入/应结，媒体站长传自己的 site_scope，营销方传 null 看全站 */
    public List<Map<String,Object>> summary(String site) {
        String where = site == null ? "" : " WHERE site=?";
        String sql = "SELECT site," +
                "SUM(event_type='IMPRESSION') impressions,SUM(event_type='CLICK') clicks," +
                "SUM(unit_price) revenue,SUM(amount) settlement,COUNT(*) items" +
                " FROM media_settlement" + where + " GROUP BY site ORDER BY site";
        List<Map<String,Object>> out = new ArrayList<>();
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            if (site != null) ps.setString(1, site);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String,Object> x = new LinkedHashMap<>();
                    x.put("site", rs.getString("site"));
                    x.put("impressions", rs.getLong("impressions"));
                    x.put("clicks", rs.getLong("clicks"));
                    x.put("revenue", rs.getBigDecimal("revenue"));
                    x.put("settlement", rs.getBigDecimal("settlement"));
                    x.put("items", rs.getLong("items"));
                    out.add(x);
                }
            }
        } catch (SQLException ignored) {}
        return out;
    }

    /** 逐条流水：让站长能把自己的应结金额逐笔对上 ad_event */
    public List<Map<String,Object>> detail(String site) {
        String where = site == null ? "" : " WHERE s.site=?";
        String sql = "SELECT s.id,s.site,s.event_id,s.event_type,s.unit_price,s.share_rate,s.amount,s.created_at," +
                "e.plan_id,p.title plan_title FROM media_settlement s " +
                "LEFT JOIN ad_event e ON e.id=s.event_id LEFT JOIN plan_audit p ON p.id=e.plan_id" +
                where + " ORDER BY s.id DESC LIMIT 200";
        List<Map<String,Object>> out = new ArrayList<>();
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            if (site != null) ps.setString(1, site);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String,Object> x = new LinkedHashMap<>();
                    x.put("id", rs.getLong("id")); x.put("site", rs.getString("site"));
                    x.put("eventId", rs.getLong("event_id")); x.put("eventType", rs.getString("event_type"));
                    x.put("unitPrice", rs.getBigDecimal("unit_price")); x.put("shareRate", rs.getBigDecimal("share_rate"));
                    x.put("amount", rs.getBigDecimal("amount")); x.put("createdAt", rs.getTimestamp("created_at"));
                    x.put("planId", rs.getObject("plan_id")); x.put("planTitle", rs.getString("plan_title"));
                    out.add(x);
                }
            }
        } catch (SQLException ignored) {}
        return out;
    }
}
