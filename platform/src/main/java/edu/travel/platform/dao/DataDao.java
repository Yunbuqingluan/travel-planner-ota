package edu.travel.platform.dao;
import edu.travel.platform.model.*;
import java.math.BigDecimal;
import java.sql.*;
import java.util.*;
public class DataDao {

    /** 行为上报：写明细 + 原子更新画像（按频次重算 top_destination） */
    public void report(final String openid, final String site, final String eventType,
                       final String destination, final long refId) throws SQLException {
        Connection c = null;
        try {
            c = DBUtil.getConnection(); c.setAutoCommit(false);
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO behavior_log(openid,site,event_type,destination,ref_id) VALUES(?,?,?,?,?)")) {
                ps.setString(1, openid); ps.setString(2, site); ps.setString(3, eventType);
                ps.setString(4, destination); ps.setLong(5, refId); ps.executeUpdate();
            }
            // 画像 upsert：计数 +1，目的地取行为日志中出现次数最多的
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO user_profile(openid,behavior_count,updated_at) VALUES(?,1,NOW()) " +
                    "ON DUPLICATE KEY UPDATE behavior_count=behavior_count+1, updated_at=NOW()")) {
                ps.setString(1, openid); ps.executeUpdate();
            }
            if (destination != null && !destination.trim().isEmpty()) {
                try (PreparedStatement ps = c.prepareStatement(
                        "UPDATE user_profile SET top_destination=(SELECT destination FROM behavior_log " +
                        "WHERE openid=? AND destination IS NOT NULL GROUP BY destination ORDER BY COUNT(*) DESC LIMIT 1), " +
                        "updated_at=NOW() WHERE openid=?")) {
                    ps.setString(1, openid); ps.setString(2, openid); ps.executeUpdate();
                }
            }
            c.commit();
        } catch (SQLException e) { if (c != null) c.rollback(); throw e; }
        finally { if (c != null) { try { c.setAutoCommit(true); c.close(); } catch (SQLException ignored) {} } }
    }

    public UserProfile profile(String openid) {
        String sql = "SELECT openid,top_destination,behavior_count,updated_at FROM user_profile WHERE openid=?";
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, openid);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    UserProfile u = new UserProfile();
                    u.setOpenid(rs.getString(1)); u.setTopDestination(rs.getString(2));
                    u.setBehaviorCount(rs.getInt(3)); u.setUpdatedAt(rs.getString(4));
                    return u;
                }
            }
        } catch (Exception ignored) {}
        return null;
    }

    /** 画像驱动推荐：优先命中 top_destination，不足时用通用素材补齐 */
    public List<RecommendContent> recommend(String openid) {
        List<RecommendContent> out = new ArrayList<>();
        UserProfile p = profile(openid);
        String dest = p != null ? p.getTopDestination() : null;
        try (Connection c = DBUtil.getConnection()) {
            String sql;
            if (dest != null && !dest.trim().isEmpty()) {
                sql = "SELECT id,title,destination,site,ref_id,enabled FROM recommend_content WHERE enabled=1 " +
                      "ORDER BY (destination=?) DESC, id ASC LIMIT 6";
                try (PreparedStatement ps = c.prepareStatement(sql)) {
                    ps.setString(1, dest); collect(ps, out);
                }
            } else {
                sql = "SELECT id,title,destination,site,ref_id,enabled FROM recommend_content WHERE enabled=1 ORDER BY id ASC LIMIT 6";
                try (PreparedStatement ps = c.prepareStatement(sql)) { collect(ps, out); }
            }
        } catch (Exception ignored) {}
        return out;
    }
    private void collect(PreparedStatement ps, List<RecommendContent> out) throws SQLException {
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                RecommendContent r = new RecommendContent();
                r.setId(rs.getLong(1)); r.setTitle(rs.getString(2)); r.setDestination(rs.getString(3));
                r.setSite(rs.getString(4)); r.setRefId(rs.getLong(5)); r.setEnabled(rs.getInt(6));
                out.add(r);
            }
        }
    }

    /** 幂等计费：依赖 ad_event 唯一键 uk_imp(openid,content_id,event_type)，返回是否本次新计费 */
    public boolean adBill(String openid, long contentId, String eventType) {
        String sql = "INSERT IGNORE INTO ad_event(openid,content_id,event_type,billed,unit_price) VALUES(?,?,?,1,0.05)";
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, openid); ps.setLong(2, contentId); ps.setString(3, eventType);
            return ps.executeUpdate() == 1;
        } catch (Exception e) { return false; }
    }

    /** 佣金结算：uk_order_no 保证同一订单只结算一次，amount = base * rate/100 */
    public boolean settle(String orderNo, String openid, Long memberId, BigDecimal base, BigDecimal rate) {
        BigDecimal amount = base.multiply(rate).divide(BigDecimal.valueOf(100), 2, BigDecimal.ROUND_HALF_UP);
        String sql = "INSERT IGNORE INTO commission(order_no,openid,member_id,base_amount,rate,amount) VALUES(?,?,?,?,?,?)";
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, orderNo); ps.setString(2, openid);
            if (memberId == null) ps.setNull(3, Types.BIGINT); else ps.setLong(3, memberId);
            ps.setBigDecimal(4, base); ps.setBigDecimal(5, rate); ps.setBigDecimal(6, amount);
            return ps.executeUpdate() == 1;
        } catch (Exception e) { return false; }
    }

    public List<Commission> commissions() {
        List<Commission> out = new ArrayList<>();
        String sql = "SELECT id,member_id,order_no,openid,base_amount,rate,amount,created_at FROM commission ORDER BY id DESC LIMIT 20";
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Commission x = new Commission();
                x.setId(rs.getLong(1));
                long m = rs.getLong(2); x.setMemberId(rs.wasNull() ? null : m);
                x.setOrderNo(rs.getString(3)); x.setOpenid(rs.getString(4));
                x.setBaseAmount(rs.getBigDecimal(5)); x.setRate(rs.getBigDecimal(6));
                x.setAmount(rs.getBigDecimal(7)); x.setCreatedAt(rs.getString(8));
                out.add(x);
            }
        } catch (Exception ignored) {}
        return out;
    }

    /** 看板汇总 */
    public Map<String,Object> stats() {
        Map<String,Object> m = new LinkedHashMap<>();
        try (Connection c = DBUtil.getConnection()) {
            m.put("behaviors", one(c, "SELECT COUNT(*) FROM behavior_log"));
            m.put("profiles", one(c, "SELECT COUNT(*) FROM user_profile"));
            m.put("billed", one(c, "SELECT COUNT(*) FROM ad_event WHERE billed=1"));
            m.put("adRevenue", one(c, "SELECT COALESCE(SUM(unit_price),0) FROM ad_event WHERE billed=1"));
            m.put("commissionTotal", one(c, "SELECT COALESCE(SUM(amount),0) FROM commission"));
            m.put("recommends", one(c, "SELECT COUNT(*) FROM recommend_content WHERE enabled=1"));
        } catch (Exception ignored) {}
        return m;
    }
    private Object one(Connection c, String sql) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getObject(1) : 0;
        }
    }
}
