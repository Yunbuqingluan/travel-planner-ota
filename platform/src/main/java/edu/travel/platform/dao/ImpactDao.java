package edu.travel.platform.dao;
import java.sql.*;
import java.util.*;
/** 媒体站效果回溯：资源方查看自己的素材在攻略/Vlog 的曝光位置与落地页表现 */
public class ImpactDao {
    private String scope(Long sid){ return sid==null?"":" AND e.plan_id IN (SELECT id FROM plan_audit WHERE supplier_id=?)"; }

    /** 逐条曝光明细：所在站点、展示内容ID、落地页、素材标题、推广码 */
    public List<Map<String,Object>> detail(Long sid, String site, int limit) {
        List<Map<String,Object>> out = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
            "SELECT e.id,e.site,e.event_type,e.display_content_id,e.landing_url,e.promo_code,e.unit_price,e.created_at," +
            "m.title material_title,p.title plan_title " +
            "FROM ad_event e LEFT JOIN content_link l ON l.recommend_id=e.content_id " +
            "LEFT JOIN material m ON m.id=l.material_id " +
            "LEFT JOIN plan_audit p ON p.id=e.plan_id WHERE e.billed=1 AND UPPER(e.site) IN ('GUIDE','VLOG')");
        List<Object> args = new ArrayList<>();
        if (site!=null && !site.isEmpty()) { sql.append(" AND UPPER(e.site)=?"); args.add(site.toUpperCase()); }
        sql.append(scope(sid));
        if (sid!=null) args.add(sid);
        sql.append(" ORDER BY e.id DESC LIMIT ?"); args.add(limit<=0?50:Math.min(limit,200));
        try (Connection c=DBUtil.getConnection(); PreparedStatement ps=c.prepareStatement(sql.toString())) {
            int i=1; for(Object a:args) ps.setObject(i++,a);
            try (ResultSet rs=ps.executeQuery()) {
                while (rs.next()) {
                    Map<String,Object> m=new LinkedHashMap<>();
                    m.put("id",rs.getLong("id")); m.put("site",rs.getString("site"));
                    m.put("eventType",rs.getString("event_type"));
                    long dc=rs.getLong("display_content_id"); m.put("displayContentId",rs.wasNull()?null:dc);
                    m.put("landingUrl",rs.getString("landing_url")); m.put("promoCode",rs.getString("promo_code"));
                    m.put("unitPrice",rs.getBigDecimal("unit_price")); m.put("createdAt",rs.getString("created_at"));
                    m.put("materialTitle",rs.getString("material_title")); m.put("planTitle",rs.getString("plan_title"));
                    out.add(m);
                }
            }
        } catch (SQLException ignored) {}
        return out;
    }

    /** 按站点+展示内容聚合：在哪篇文章/哪个视频页曝光最多 */
    public List<Map<String,Object>> byContent(Long sid) {
        List<Map<String,Object>> out = new ArrayList<>();
        String sql = "SELECT UPPER(e.site) site,e.display_content_id," +
                "COUNT(*) events,SUM(e.event_type='CLICK') clicks,SUM(e.unit_price) cost," +
                "MAX(e.landing_url) landing_url,MAX(e.promo_code) promo_code " +
                "FROM ad_event e WHERE e.billed=1 AND UPPER(e.site) IN ('GUIDE','VLOG') AND e.display_content_id IS NOT NULL" +
                scope(sid) + " GROUP BY UPPER(e.site),e.display_content_id ORDER BY events DESC LIMIT 30";
        try (Connection c=DBUtil.getConnection(); PreparedStatement ps=c.prepareStatement(sql)) {
            if (sid!=null) ps.setLong(1,sid);
            try (ResultSet rs=ps.executeQuery()) {
                while (rs.next()) {
                    Map<String,Object> m=new LinkedHashMap<>();
                    m.put("site",rs.getString("site")); m.put("contentId",rs.getLong("display_content_id"));
                    m.put("events",rs.getLong("events")); m.put("clicks",rs.getLong("clicks"));
                    m.put("cost",rs.getBigDecimal("cost")); m.put("landingUrl",rs.getString("landing_url"));
                    m.put("promoCode",rs.getString("promo_code"));
                    out.add(m);
                }
            }
        } catch (SQLException ignored) {}
        return out;
    }

    public Map<String,Object> summary(Long sid) {
        Map<String,Object> m = new LinkedHashMap<>();
        String w = "WHERE e.billed=1 AND UPPER(e.site) IN ('GUIDE','VLOG')" + scope(sid);
        try (Connection c=DBUtil.getConnection()) {
            m.put("events", one(c,"SELECT COUNT(*) FROM ad_event e "+w,sid));
            m.put("clicks", one(c,"SELECT COUNT(*) FROM ad_event e "+w+" AND e.event_type='CLICK'",sid));
            m.put("contentCount", one(c,"SELECT COUNT(DISTINCT e.display_content_id) FROM ad_event e "+w+" AND e.display_content_id IS NOT NULL",sid));
            m.put("cost", one(c,"SELECT COALESCE(SUM(e.unit_price),0) FROM ad_event e "+w,sid));
        } catch (SQLException ignored) {}
        return m;
    }
    private Object one(Connection c,String sql,Long sid) throws SQLException {
        try (PreparedStatement ps=c.prepareStatement(sql)) {
            if (sid!=null) ps.setLong(1,sid);
            try (ResultSet rs=ps.executeQuery()) { return rs.next()?rs.getObject(1):0; }
        }
    }
}
