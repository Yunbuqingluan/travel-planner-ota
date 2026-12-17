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
                // P1：最常去目的地按行为频次统计（并列时取最近一次），不再被单次偶然搜索覆盖
                try (PreparedStatement ps = c.prepareStatement(
                        "UPDATE user_profile SET top_destination=(" +
                        " SELECT destination FROM behavior_log WHERE openid=? AND destination IS NOT NULL AND destination<>''" +
                        " GROUP BY destination ORDER BY COUNT(*) DESC, MAX(id) DESC LIMIT 1), " +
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

    /** P1：行为溯源——某 openid 的行为日志，供营销方查看画像由哪些行为形成 */
    public List<Map<String,Object>> behaviors(String openid) {
        List<Map<String,Object>> out = new ArrayList<>();
        if (openid == null || openid.trim().isEmpty()) return out;
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(
                "SELECT id,site,event_type,destination,ref_id,created_at FROM behavior_log WHERE openid=? ORDER BY id DESC LIMIT 50")) {
            ps.setString(1, openid.trim());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String,Object> m = new LinkedHashMap<>();
                    m.put("id", rs.getLong("id")); m.put("site", rs.getString("site"));
                    m.put("eventType", rs.getString("event_type")); m.put("destination", rs.getString("destination"));
                    m.put("refId", rs.getLong("ref_id")); m.put("createdAt", rs.getString("created_at"));
                    out.add(m);
                }
            }
        } catch (Exception ignored) {}
        return out;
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
        // P0-C：推广码经 content_link 映射；P1：排序=置顶→加权→出价→投放活动数
        String select = "SELECT r.id,r.title,r.destination,r.site,r.ref_id,r.enabled," +
                "(SELECT c.promo_code FROM ad_campaign c JOIN content_link l ON l.material_id=c.content_id " +
                " WHERE l.recommend_id=r.id AND c.status='ON' LIMIT 1) promo_code " +
                "FROM recommend_content r WHERE r.enabled=1 ";
        String order = " ORDER BY r.pinned DESC, r.weight DESC, r.bid_price DESC, " +
                "(SELECT COUNT(*) FROM ad_campaign c JOIN content_link l ON l.material_id=c.content_id " +
                " WHERE l.recommend_id=r.id AND c.status='ON') DESC, r.id ASC LIMIT ?";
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
        BigDecimal price = new BigDecimal("0.05"); boolean daily = false;
        if (promoCode != null && !promoCode.trim().isEmpty()) {
            Map<String,Object> a = campaignDao.attribution(promoCode.trim());
            if (a != null) {
                planId = ((Number) a.get("planId")).longValue();
                campaignId = ((Number) a.get("campaignId")).longValue();
                site = String.valueOf(a.get("site"));
                if (a.get("unitPrice") != null) price = (BigDecimal) a.get("unitPrice");
                daily = "DAILY".equalsIgnoreCase(String.valueOf(a.get("budgetPeriod")));
                // 投放时段与起止日期校验：不满足则不计费不记事件
                if (!inWindow(a.get("timeWindow")) || !inDate(a.get("startAt"), a.get("endAt"))) return false;
            }
        }
        // 预算控制：归因到计划后，若预算已耗尽则停投并不再计费
        if (planId != null && overBudget(planId, daily, price)) {
            stopCampaign(planId);
            return false;
        }
        Long productId = materialProduct(contentId);
        String[] landing = landingOf(contentId);
        String sql = "INSERT IGNORE INTO ad_event(openid,content_id,event_type,billed,unit_price,plan_id,promo_code,campaign_id,site,product_id,display_content_id,landing_url) " +
                "VALUES(?,?,?,1,?,?,?,?,?,?,?,?)";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            int i=1;
            ps.setString(i++, openid); ps.setLong(i++, contentId); ps.setString(i++, eventType);
            ps.setBigDecimal(i++, price);
            if (planId == null) ps.setNull(i++, Types.BIGINT); else ps.setLong(i++, planId);
            if (promoCode == null || promoCode.trim().isEmpty()) ps.setNull(i++, Types.VARCHAR);
            else ps.setString(i++, promoCode.trim());
            if (campaignId == null) ps.setNull(i++, Types.BIGINT); else ps.setLong(i++, campaignId);
            if (site == null) ps.setNull(i++, Types.VARCHAR); else ps.setString(i++, site);
            if (productId == null) ps.setNull(i++, Types.BIGINT); else ps.setLong(i++, productId);
            if (landing == null) { ps.setNull(i++, Types.BIGINT); ps.setNull(i++, Types.VARCHAR); }
            else { ps.setLong(i++, Long.parseLong(landing[0])); ps.setString(i++, landing[1]); }
            boolean inserted = ps.executeUpdate() == 1;
            if (!inserted) return false;
            long eventId = 0;
            try (ResultSet gk = ps.getGeneratedKeys()) { if (gk.next()) eventId = gk.getLong(1); }
            if (planId != null) consumeBudget(planId, price);
            // P0-A：媒体站计费事件实时生成分成流水（不再只靠迁移回填的历史快照）
            if (eventId > 0 && site != null && ("GUIDE".equalsIgnoreCase(site) || "VLOG".equalsIgnoreCase(site)))
                writeMediaSettlement(c, eventId, site, eventType, price);
            return true;
        } catch (Exception e) { return false; }
    }

    /** P0-A：分成比例从 settlement_config 读取，默认 70%，供实时结算使用 */
    private BigDecimal settlementRate(Connection c) {
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT CAST(config_value AS DECIMAL(6,3)) FROM settlement_config WHERE config_key='MEDIA_SHARE_RATE'");
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                BigDecimal r = rs.getBigDecimal(1);
                if (r != null && r.compareTo(BigDecimal.ZERO) >= 0 && r.compareTo(BigDecimal.ONE) <= 0) return r;
            }
        } catch (Exception ignored) {}
        return new BigDecimal("0.700");
    }

    /** P0-A：一条计费事件对应一条媒体分成流水；uk_event 保证幂等 */
    private void writeMediaSettlement(Connection c, long eventId, String site, String eventType, BigDecimal price) {
        try {
            BigDecimal rate = settlementRate(c);
            BigDecimal amount = price.multiply(rate).setScale(2, BigDecimal.ROUND_HALF_UP);
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT IGNORE INTO media_settlement(site,event_id,event_type,unit_price,share_rate,amount) VALUES(?,?,?,?,?,?)")) {
                ps.setString(1, site.toUpperCase()); ps.setLong(2, eventId); ps.setString(3, eventType);
                ps.setBigDecimal(4, price); ps.setBigDecimal(5, rate); ps.setBigDecimal(6, amount);
                ps.executeUpdate();
            }
        } catch (Exception ignored) {}
    }

    /** 时段：ALL 全天；WORKDAY 工作日；WEEKEND 周末；NIGHT 18:00-次日 8:00 */
    private boolean inWindow(Object window) {
        String w = window == null ? "ALL" : String.valueOf(window).toUpperCase();
        if ("ALL".equals(w) || w.isEmpty()) return true;
        java.util.Calendar cal = java.util.Calendar.getInstance();
        int dow = cal.get(java.util.Calendar.DAY_OF_WEEK);
        if ("WORKDAY".equals(w)) return dow>1 && dow<7;
        if ("WEEKEND".equals(w)) return dow==1 || dow==7;
        if ("NIGHT".equals(w)) { int h=cal.get(java.util.Calendar.HOUR_OF_DAY); return h>=18 || h<8; }
        return true;
    }
    /** 起止日期：DATETIME 字符串按字典序比较即可 */
    private boolean inDate(Object startAt, Object endAt) {
        String now = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new java.util.Date());
        String s = startAt==null?"":String.valueOf(startAt), e = endAt==null?"":String.valueOf(endAt);
        if (!s.isEmpty() && now.compareTo(s)<0) return false;
        if (!e.isEmpty() && now.compareTo(e)>0) return false;
        return true;
    }
    /** P0-C：推荐内容ID → 素材ID（经 content_link 显式映射）；无映射时原样返回，兼容旧链路 */
    private long toMaterialId(long contentId) {
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(
                "SELECT material_id FROM content_link WHERE recommend_id=?")) {
            ps.setLong(1, contentId);
            try (ResultSet rs = ps.executeQuery()) { if (rs.next()) return rs.getLong(1); }
        } catch (Exception ignored) {}
        return contentId;
    }

    /** 素材 → [展示内容ID(ref_id), 落地页]；供媒体站效果回溯 */
    private String[] landingOf(long contentId) {
        long materialId = toMaterialId(contentId);
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(
                "SELECT ref_id,landing_url FROM material WHERE id=?")) {
            ps.setLong(1, materialId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    long ref = rs.getLong(1);
                    return new String[]{ String.valueOf(rs.wasNull()?contentId:ref), rs.getString(2)==null?"":rs.getString(2) };
                }
            }
        } catch (Exception ignored) {}
        return null;
    }

    /** P0-C：推荐内容ID → 站点产品/内容 ID（先映射素材，再取 ref_id）；无映射返回 null */
    private Long materialProduct(long contentId) {
        long materialId = toMaterialId(contentId);
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(
                "SELECT ref_id FROM material WHERE id=?")) {
            ps.setLong(1, materialId);
            try (ResultSet rs = ps.executeQuery()) { if (rs.next()) return rs.getLong(1); }
        } catch (Exception ignored) {}
        return null;
    }

    /** 预算是否用尽；DAILY 周期按当日 ad_event 计费累计判断 */
    private boolean overBudget(long planId, boolean daily, BigDecimal price) {
        try (Connection c = DBUtil.getConnection()) {
            BigDecimal limit, used;
            try (PreparedStatement ps = c.prepareStatement("SELECT budget_limit,budget_used FROM plan_audit WHERE id=?")) {
                ps.setLong(1, planId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) return false;
                    limit = rs.getBigDecimal("budget_limit"); used = rs.getBigDecimal("budget_used");
                }
            }
            if (limit == null || limit.compareTo(BigDecimal.ZERO)<=0) return false;
            if (daily) {
                try (PreparedStatement ps = c.prepareStatement(
                        "SELECT COALESCE(SUM(unit_price),0) FROM ad_event WHERE plan_id=? AND billed=1 AND DATE(created_at)=CURDATE()")) {
                    ps.setLong(1, planId);
                    try (ResultSet rs = ps.executeQuery()) { if (rs.next()) used = rs.getBigDecimal(1); }
                }
            }
            if (used == null) used = BigDecimal.ZERO;
            return used.add(price).compareTo(limit) > 0;
        } catch (Exception ignored) {}
        return false;
    }

    /** 按计划单价扣减预算；超过上限时封顶到 limit */
    private void consumeBudget(long planId, BigDecimal price) {
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(
                "UPDATE plan_audit SET budget_used=LEAST(budget_limit, budget_used+?) WHERE id=? AND budget_limit>0")) {
            ps.setBigDecimal(1, price); ps.setLong(2, planId); ps.executeUpdate();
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
    public List<Commission> commissions(Long memberId) { return commissions(memberId,null,null,null,-1,1,20); }
    /**
     * memberId 为空表示营销方全站；资源方只看归属自己的佣金。
     * 支持按 planId/productId/结算状态筛选与分页，日期用 created_at 前缀匹配。
     */
    public List<Commission> commissions(Long memberId, Long planId, Long productId, String settleStatus,
                                        int dateFrom, int page, int size) {
        List<Commission> out = new ArrayList<>();
        StringBuilder where = new StringBuilder(" WHERE 1=1 ");
        List<Object> args = new ArrayList<>();
        if (memberId != null) { where.append(" AND member_id=? "); args.add(memberId); }
        if (planId != null && planId > 0) { where.append(" AND plan_id=? "); args.add(planId); }
        if (productId != null && productId > 0) { where.append(" AND product_id=? "); args.add(productId); }
        if (settleStatus != null && !settleStatus.isEmpty()) { where.append(" AND settle_status=? "); args.add(settleStatus); }
        if (dateFrom > 0) { where.append(" AND created_at>=DATE_SUB(CURDATE(), INTERVAL ? DAY) "); args.add(dateFrom); }
        String sql = "SELECT id,member_id,order_no,openid,base_amount,rate,amount,created_at,plan_id,promo_code,product_id,settle_status,voucher_no " +
                "FROM commission " + where + " ORDER BY id DESC LIMIT ? OFFSET ?";
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            int i=1;
            for (Object a : args) ps.setObject(i++, a);
            int sz = size<=0?20:Math.min(size,100);
            int pg = page<=0?1:page;
            ps.setInt(i++, sz); ps.setInt(i, (pg-1)*sz);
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
                long pid = rs.getLong(11); x.setProductId(rs.wasNull()?null:pid);
                x.setSettleStatus(rs.getString(12)); x.setVoucherNo(rs.getString(13));
                out.add(x);
            }
        } catch (Exception ignored) {}
        return out;
    }

    /** 佣金总条数（用于分页），筛选口径与 commissions 一致 */
    public long commissionCount(Long memberId, Long planId, Long productId, String settleStatus, int dateFrom) {
        StringBuilder where = new StringBuilder(" WHERE 1=1 ");
        List<Object> args = new ArrayList<>();
        if (memberId != null) { where.append(" AND member_id=? "); args.add(memberId); }
        if (planId != null && planId > 0) { where.append(" AND plan_id=? "); args.add(planId); }
        if (productId != null && productId > 0) { where.append(" AND product_id=? "); args.add(productId); }
        if (settleStatus != null && !settleStatus.isEmpty()) { where.append(" AND settle_status=? "); args.add(settleStatus); }
        if (dateFrom > 0) { where.append(" AND created_at>=DATE_SUB(CURDATE(), INTERVAL ? DAY) "); args.add(dateFrom); }
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(
                "SELECT COUNT(*) FROM commission " + where)) {
            int i=1; for (Object a:args) ps.setObject(i++,a);
            try (ResultSet rs=ps.executeQuery()) { if(rs.next()) return rs.getLong(1); }
        } catch (Exception ignored) {}
        return 0;
    }

    /** 营销方批量标记佣金已结，生成对账凭证；仅改 PENDING */
    public int markSettled(String ids, String voucherPrefix) {
        if (ids==null || ids.trim().isEmpty()) return 0;
        String[] parts = ids.split(",");
        int done=0;
        for (String raw:parts) {
            long id; try { id=Long.parseLong(raw.trim()); } catch (Exception e) { continue; }
            String voucher = (voucherPrefix==null||voucherPrefix.isEmpty()?"VCH":voucherPrefix) + "-" + id + "-" +
                    new java.text.SimpleDateFormat("yyyyMMddHHmmss").format(new java.util.Date());
            try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(
                    "UPDATE commission SET settle_status='SETTLED',voucher_no=?,settled_at=NOW() WHERE id=? AND settle_status='PENDING'")) {
                ps.setString(1,voucher); ps.setLong(2,id); done += ps.executeUpdate();
            } catch (Exception ignored) {}
        }
        return done;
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
