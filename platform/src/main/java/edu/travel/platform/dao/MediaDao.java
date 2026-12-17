package edu.travel.platform.dao;
import java.math.BigDecimal;
import java.sql.*;
import java.util.*;
/** 媒体站结算 DAO：只按归属站点查询，站长拿不到别的站数据 */
public class MediaDao {

    /** P0-A：读取全部结算配置（分成比例、结算周期） */
    public Map<String,String> config() {
        Map<String,String> m = new LinkedHashMap<>();
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(
                "SELECT config_key,config_value FROM settlement_config");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) m.put(rs.getString(1), rs.getString(2));
        } catch (SQLException ignored) {}
        return m;
    }

    /** P0-A：营销方更新配置，写变更留痕；返回是否成功。key 限定白名单 */
    public boolean updateConfig(String key, String value, String operator) {
        if (key==null || !("MEDIA_SHARE_RATE".equals(key) || "SETTLE_CYCLE".equals(key))) return false;
        if (value==null || value.trim().isEmpty()) return false;
        Connection c = null;
        try {
            c = DBUtil.getConnection(); c.setAutoCommit(false);
            String old = "";
            try (PreparedStatement ps = c.prepareStatement(
                    "SELECT config_value FROM settlement_config WHERE config_key=?")) {
                ps.setString(1, key);
                try (ResultSet rs = ps.executeQuery()) { if (rs.next()) old = rs.getString(1); }
            }
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO settlement_config(config_key,config_value,remark) VALUES(?,?,?) " +
                    "ON DUPLICATE KEY UPDATE config_value=VALUES(config_value)")) {
                ps.setString(1, key); ps.setString(2, value.trim());
                ps.setString(3, "由 " + (operator==null?"admin":operator) + " 更新");
                ps.executeUpdate();
            }
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO settlement_config_log(config_key,old_value,new_value,updated_by) VALUES(?,?,?,?)")) {
                ps.setString(1, key); ps.setString(2, old); ps.setString(3, value.trim());
                ps.setString(4, operator==null?"admin":operator); ps.executeUpdate();
            }
            c.commit(); return true;
        } catch (Exception e) { if (c!=null) try { c.rollback(); } catch (SQLException ignored) {} return false; }
        finally { if (c!=null) try { c.setAutoCommit(true); c.close(); } catch (SQLException ignored) {} }
    }

    /** P0-A：配置变更记录 */
    public List<Map<String,Object>> configLog() {
        List<Map<String,Object>> out = new ArrayList<>();
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(
                "SELECT config_key,old_value,new_value,updated_by,updated_at FROM settlement_config_log ORDER BY id DESC LIMIT 50");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Map<String,Object> x = new LinkedHashMap<>();
                x.put("configKey", rs.getString(1)); x.put("oldValue", rs.getString(2));
                x.put("newValue", rs.getString(3)); x.put("updatedBy", rs.getString(4));
                x.put("updatedAt", rs.getTimestamp(5));
                out.add(x);
            }
        } catch (SQLException ignored) {}
        return out;
    }

    /** P0-A：营销方批量结算媒体分成，生成批次号 */
    public int settleMedia(String ids, String batchNo) {
        if (ids==null || ids.trim().isEmpty()) return 0;
        int done = 0;
        for (String raw : ids.split(",")) {
            long id; try { id = Long.parseLong(raw.trim()); } catch (Exception e) { continue; }
            try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(
                    "UPDATE media_settlement SET settle_status='SETTLED',batch_no=? WHERE id=? AND settle_status='PENDING'")) {
                ps.setString(1, batchNo); ps.setLong(2, id); done += ps.executeUpdate();
            } catch (SQLException ignored) {}
        }
        return done;
    }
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
                "s.settle_status,s.batch_no,e.plan_id,p.title plan_title FROM media_settlement s " +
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
                    x.put("settleStatus", rs.getString("settle_status")); x.put("batchNo", rs.getString("batch_no"));
                    out.add(x);
                }
            }
        } catch (SQLException ignored) {}
        return out;
    }
}
