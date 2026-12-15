package edu.travel.platform.dao;
import edu.travel.platform.model.*;
import java.math.BigDecimal;
import java.sql.*;
import java.util.*;
public class DataDao {
    private final CampaignDao campaignDao = new CampaignDao();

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
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO user_profile(openid,behavior_count,updated_at) VALUES(?,1,NOW()) " +
                    "ON DUPLICATE KEY UPDATE behavior_count=behavior_count+1, updated_at=NOW()")) {
                ps.setString(1, openid); ps.executeUpdate();
            }
            if (destination != null && !destination.trim().isEmpty()) {
                try (PreparedStatement ps = c.prepareStatement(
                        "UPDATE user_profile SET top_destination=(SELECT destination FROM behavior_log " +
                        "WHERE openid=? AND destination IS NOT NULL AND destination<>'' ORDER BY id DESC LIMIT 1), " +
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

    /** 管理员维护画像：按 openid upsert，记录维护人与备注 */
    public boolean upsertProfile(String openid,String topDestination,int behaviorCount,String updatedBy,String remark) {
        if (openid==null || openid.trim().isEmpty()) return false;
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(
                "INSERT INTO user_profile(openid,top_destination,behavior_count,updated_at,updated_by,remark) " +
                "VALUES(?,?,?,NOW(),?,?) ON DUPLICATE KEY UPDATE " +
                "top_destination=VALUES(top_destination),behavior_count=VALUES(behavior_count)," +
                "updated_at=NOW(),updated_by=VALUES(updated_by),remark=VALUES(remark)")) {
            ps.setString(1, openid.trim()); ps.setString(2, topDestination==null?"":topDestination.trim());
            ps.setInt(3, Math.max(0,behaviorCount)); ps.setString(4, updatedBy==null?"admin":updatedBy);
            ps.setString(5, remark==null?"":remark);
            return ps.executeUpdate()>0;
        } catch (Exception e) { return false; }
    }

    /** 推荐：硬优先命中画像目的地的素材，再补少量通用素材兜底；返回推广码供归因 */
    public List<RecommendContent> recommend(String openid) {
        List<RecommendContent> out = new ArrayList<>();
        UserProfile p = profile(openid);
        String dest = p == null ? null : p.getTopDestination();
        boolean hasDest = dest != null && !dest.trim().isEmpty();
        String select = "SELECT r.id,r.title,r.destination,r.site,r.ref_id,r.enabled," +
                "(SELECT c.promo_code FROM ad_campaign c WHERE c.content_id=r.id AND c.status='ON' LIMIT 1) promo_code " +
                "FROM recommend_content r WHERE r.enabled=1 ";
        String order = " ORDER BY (SELECT COUNT(*) FROM ad_campaign c WHERE c.content_id=r.id AND c.status='ON') DESC, r.id ASC LIMIT ?";
        try (Connection c = DBUtil.getConnection()) {
            if (hasDest) {
                try (PreparedStatement ps = c.prepareStatement(select + "AND r.destination=? " + order)) {
                    ps.setString(1, dest.trim()); ps.setInt(2, 5);
                    collect(ps, out);
                }
            }
            int rest = 6 - out.size();
            if (rest > 0) {
                String generic = hasDest ? select + "AND (r.destination IS NULL OR r.destination<>?) " + order
                                         : select + order;
                try (PreparedStatement ps = c.prepareStatement(generic)) {
                    int i = 1;
                    if (hasDest) ps.setString(i++, dest.trim());
                    ps.setInt(i, rest);
                    collect(ps, out);
                }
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
                r.setPromoCode(rs.getString(7));
                out.add(r);
            }
        }
    }

    /** 幂等计费：唯一键 uk_imp 保证重复点击不重复计费；带推广码时写入投放归因 */
    public boolean adBill(String openid, long contentId, String eventType) {
        return adBill(openid, contentId, eventType, "");
    }
    public boolean adBill(String openid, long contentId, String eventType, String promoCode) {
        Long planId = null, campaignId = null; String site = null;
        if (promoCode != null && !promoCode.trim().isEmpty()) {
            Map<String,Object> a = campaignDao.attribution(promoCode.trim());
            if (a != null) {
                planId = ((Number) a.get("planId")).longValue();
                campaignId = ((Number) a.get("campaignId")).longValue();
                site = String.valueOf(a.get("site"));
            }
        }
        // 预算控制：归因到计划后，若预算已耗尽则停投并不再计费
        if (planId != null && overBudget(planId)) {
            stopCampaign(planId);
            return false;
        }
        Long productId = materialProduct(contentId);
        String sql = "INSERT IGNORE INTO ad_event(openid,content_id,event_type,billed,unit_price,plan_id,promo_code,campaign_id,site,product_id) " +
                "VALUES(?,?,?,1,0.05,?,?,?,?,?)";
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, openid); ps.setLong(2, contentId); ps.setString(3, eventType);
            if (planId == null) ps.setNull(4, Types.BIGINT); else ps.setLong(4, planId);
            if (promoCode == null || promoCode.trim().isEmpty()) ps.setNull(5, Types.VARCHAR);
            else ps.setString(5, promoCode.trim());
            if (campaignId == null) ps.setNull(6, Types.BIGINT); else ps.setLong(6, campaignId);
            if (site == null) ps.setNull(7, Types.VARCHAR); else ps.setString(7, site);
            if (productId == null) ps.setNull(8, Types.BIGINT); else ps.setLong(8, productId);
            boolean inserted = ps.executeUpdate() == 1;
            if (inserted && planId != null) consumeBudget(planId);
            return inserted;
        } catch (Exception e) { return false; }
    }

    /** 素材 ID → 站点产品/内容 ID；无映射返回 null */
    private Long materialProduct(long contentId) {
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(
                "SELECT ref_id FROM material WHERE id=?")) {
            ps.setLong(1, contentId);
            try (ResultSet rs = ps.executeQuery()) { if (rs.next()) return rs.getLong(1); }
        } catch (Exception ignored) {}
        return null;
    }

    /** 计划预算是否已用尽（budget_limit>0 且 used>=limit） */
    private boolean overBudget(long planId) {
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(
                "SELECT budget_limit, budget_used FROM plan_audit WHERE id=?")) {
            ps.setLong(1, planId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    BigDecimal limit = rs.getBigDecimal("budget_limit");
                    BigDecimal used = rs.getBigDecimal("budget_used");
                    return limit != null && limit.compareTo(BigDecimal.ZERO) > 0
                            && used != null && used.compareTo(limit) >= 0;
                }
            }
        } catch (Exception ignored) {}
        return false;
    }

    /** 每次计费扣减 0.05 预算；超过上限时把金额封顶到 limit */
    private void consumeBudget(long planId) {
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(
                "UPDATE plan_audit SET budget_used=LEAST(budget_limit, budget_used+0.05) WHERE id=? AND budget_limit>0")) {
            ps.setLong(1, planId); ps.executeUpdate();
        } catch (Exception ignored) {}
    }

    /** 预算耗尽：把该计划下所有投放中的活动停掉 */
    private void stopCampaign(long planId) {
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(
                "UPDATE ad_campaign SET status='OFF' WHERE plan_id=? AND status='ON'")) {
            ps.setLong(1, planId); ps.executeUpdate();
        } catch (Exception ignored) {}
    }

    /** 佣金结算：uk_order_no 防重复；M4 增加分销计划归因 */
    public boolean settle(String orderNo, String openid, Long memberId, BigDecimal base, BigDecimal rate) {
        return settle(orderNo, openid, memberId, base, rate, null, "");
    }
    public boolean settle(String orderNo, String openid, Long memberId, BigDecimal base,
                          BigDecimal rate, Long planId, String promoCode) {
        BigDecimal amount = base.multiply(rate).divide(BigDecimal.valueOf(100), 2, BigDecimal.ROUND_HALF_UP);
        String sql = "INSERT IGNORE INTO commission(order_no,openid,member_id,base_amount,rate,amount,plan_id,promo_code) " +
                "VALUES(?,?,?,?,?,?,?,?)";
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, orderNo); ps.setString(2, openid);
            if (memberId == null) ps.setNull(3, Types.BIGINT); else ps.setLong(3, memberId);
            ps.setBigDecimal(4, base); ps.setBigDecimal(5, rate); ps.setBigDecimal(6, amount);
            if (planId == null) ps.setNull(7, Types.BIGINT); else ps.setLong(7, planId);
            if (promoCode == null || promoCode.trim().isEmpty()) ps.setNull(8, Types.VARCHAR);
            else ps.setString(8, promoCode.trim());
            return ps.executeUpdate() == 1;
        } catch (Exception e) { return false; }
    }

    public List<Commission> commissions() { return commissions(null); }
    /** memberId 为空表示营销方全站；资源方传入自己的 member_id 只看归属自己的佣金 */
    public List<Commission> commissions(Long memberId) {
        List<Commission> out = new ArrayList<>();
        String sql = "SELECT id,member_id,order_no,openid,base_amount,rate,amount,created_at,plan_id,promo_code " +
                "FROM commission " + (memberId == null ? "" : "WHERE member_id=? ") + "ORDER BY id DESC LIMIT 20";
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            if (memberId != null) ps.setLong(1, memberId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Commission x = new Commission();
                x.setId(rs.getLong(1));
                long m = rs.getLong(2); x.setMemberId(rs.wasNull() ? null : m);
                x.setOrderNo(rs.getString(3)); x.setOpenid(rs.getString(4));
                x.setBaseAmount(rs.getBigDecimal(5)); x.setRate(rs.getBigDecimal(6));
                x.setAmount(rs.getBigDecimal(7)); x.setCreatedAt(rs.getString(8));
                long p = rs.getLong(9); x.setPlanId(rs.wasNull() ? null : p);
                x.setPromoCode(rs.getString(10));
                out.add(x);
            }
        } catch (Exception ignored) {}
        return out;
    }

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
