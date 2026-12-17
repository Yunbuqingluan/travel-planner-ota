package edu.travel.platform.dao;
import java.math.BigDecimal;
import java.sql.*;
import java.util.*;
/** 分销计划审核 DAO；supplierId 为 null 表示营销方全站视图 */
public class PlanAuditDao {
    public String submit(long planId, String title, long supplierId, String site,
                         String destination, BigDecimal budget, long contentId, BigDecimal rate,
                         BigDecimal unitPrice, String budgetPeriod, String mediaSites, String adSlot,
                         String timeWindow, String startAt, String endAt) {
        try (Connection c = DBUtil.getConnection()) {
            try (PreparedStatement ps = c.prepareStatement(
                    "SELECT id FROM plan_audit WHERE plan_id=? AND status='PENDING'")) {
                ps.setLong(1, planId);
                try (ResultSet rs = ps.executeQuery()) { if (rs.next()) return "DUPLICATE"; }
            }
            String sql = "INSERT INTO plan_audit(plan_id,title,supplier_id,site,destination,budget,budget_limit,content_id,commission_rate," +
                    "unit_price,budget_period,media_sites,ad_slot,time_window,start_at,end_at,status) " +
                    "VALUES(?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,'PENDING')";
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                int i=1;
                ps.setLong(i++, planId); ps.setString(i++, title); ps.setLong(i++, supplierId);
                ps.setString(i++, site); ps.setString(i++, destination); ps.setBigDecimal(i++, budget);
                ps.setBigDecimal(i++, budget); ps.setLong(i++, contentId);
                ps.setBigDecimal(i++, rate == null ? new BigDecimal("10.00") : rate);
                setCfg(ps,i++,unitPrice,new BigDecimal("0.05"));
                ps.setString(i++, budgetPeriod==null||budgetPeriod.isEmpty()?"TOTAL":budgetPeriod);
                ps.setString(i++, mediaSites==null||mediaSites.isEmpty()?"OTA,GUIDE,VLOG":mediaSites);
                ps.setString(i++, adSlot==null||adSlot.isEmpty()?"首页推荐位":adSlot);
                ps.setString(i++, timeWindow==null||timeWindow.isEmpty()?"ALL":timeWindow);
                setDate(ps,i++,startAt); setDate(ps,i++,endAt);
                ps.executeUpdate();
            }
            return "SUCCESS";
        } catch (SQLException e) { return "ERROR"; }
    }
    /** 保留旧签名，供未传新配置的调用方兼容 */
    public String submit(long planId, String title, long supplierId, String site,
                         String destination, BigDecimal budget, long contentId, BigDecimal rate) {
        return submit(planId,title,supplierId,site,destination,budget,contentId,rate,null,null,null,null,null,null,null);
    }
    private void setCfg(PreparedStatement ps,int idx,BigDecimal v,BigDecimal def) throws SQLException {
        if(v==null||v.compareTo(BigDecimal.ZERO)<=0) ps.setBigDecimal(idx,def); else ps.setBigDecimal(idx,v);
    }
    private void setDate(PreparedStatement ps,int idx,String v) throws SQLException {
        if(v==null||v.trim().isEmpty()) ps.setNull(idx,Types.VARCHAR); else ps.setString(idx,v);
    }

    public String review(long id, String decision, String reviewer, String reason) {
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(
                "UPDATE plan_audit SET status=?,reviewer=?,reviewed_at=NOW(),reject_reason=? WHERE id=? AND status='PENDING'")) {
            ps.setString(1, decision); ps.setString(2, reviewer);
            ps.setString(3, "REJECTED".equals(decision) ? reason : null);
            ps.setLong(4, id);
            return ps.executeUpdate() > 0 ? "SUCCESS" : "STATE_CONFLICT";
        } catch (SQLException e) { return "ERROR"; }
    }

    /** 资源方撤回本人待审核计划；营销方传 supplierId=null 时可撤回任意计划 */
    public String withdraw(long id, Long supplierId) {
        String sql = supplierId == null
                ? "UPDATE plan_audit SET status='WITHDRAWN' WHERE id=? AND status='PENDING'"
                : "UPDATE plan_audit SET status='WITHDRAWN' WHERE id=? AND supplier_id=? AND status='PENDING'";
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, id); if (supplierId != null) ps.setLong(2, supplierId);
            int n = ps.executeUpdate();
            return n > 0 ? "SUCCESS" : "NOT_FOUND";
        } catch (SQLException e) { return "ERROR"; }
    }

    /** 资源方修改本人待审核计划；撤回后可再次提交同一计划编号 */
    public String update(long id, Long supplierId, String title, String destination, BigDecimal budget, long contentId, BigDecimal rate,
                         BigDecimal unitPrice, String budgetPeriod, String mediaSites, String adSlot,
                         String timeWindow, String startAt, String endAt) {
        String sql = supplierId == null
                ? "UPDATE plan_audit SET title=?,destination=?,budget=?,budget_limit=?,content_id=?,commission_rate=?," +
                  "unit_price=?,budget_period=?,media_sites=?,ad_slot=?,time_window=?,start_at=?,end_at=? WHERE id=? AND status='PENDING'"
                : "UPDATE plan_audit SET title=?,destination=?,budget=?,budget_limit=?,content_id=?,commission_rate=?," +
                  "unit_price=?,budget_period=?,media_sites=?,ad_slot=?,time_window=?,start_at=?,end_at=? WHERE id=? AND supplier_id=? AND status='PENDING'";
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            int i=1;
            ps.setString(i++, title); ps.setString(i++, destination); ps.setBigDecimal(i++, budget);
            ps.setBigDecimal(i++, budget); ps.setLong(i++, contentId);
            ps.setBigDecimal(i++, rate == null ? new BigDecimal("10.00") : rate);
            setCfg(ps,i++,unitPrice,new BigDecimal("0.05"));
            ps.setString(i++, budgetPeriod==null||budgetPeriod.isEmpty()?"TOTAL":budgetPeriod);
            ps.setString(i++, mediaSites==null||mediaSites.isEmpty()?"OTA,GUIDE,VLOG":mediaSites);
            ps.setString(i++, adSlot==null||adSlot.isEmpty()?"首页推荐位":adSlot);
            ps.setString(i++, timeWindow==null||timeWindow.isEmpty()?"ALL":timeWindow);
            setDate(ps,i++,startAt); setDate(ps,i++,endAt);
            ps.setLong(i++, id);
            if (supplierId != null) ps.setLong(i++, supplierId);
            return ps.executeUpdate() > 0 ? "SUCCESS" : "NOT_FOUND";
        } catch (SQLException e) { return "ERROR"; }
    }
    public String update(long id, Long supplierId, String title, String destination, BigDecimal budget, long contentId, BigDecimal rate) {
        return update(id,supplierId,title,destination,budget,contentId,rate,null,null,null,null,null,null,null);
    }

    public Map<String,Object> detail(long id) {
        String sql = "SELECT p.*,a.username supplier FROM plan_audit p LEFT JOIN member a ON a.id=p.supplier_id WHERE p.id=?";
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        } catch (SQLException ignored) {}
        return null;
    }
    /** 统一行映射：detail 与 list 共用，保证配置字段口径一致 */
    private Map<String,Object> mapRow(ResultSet rs) throws SQLException {
        Map<String,Object> m = new LinkedHashMap<>();
        m.put("id", rs.getLong("id")); m.put("planId", rs.getLong("plan_id"));
        m.put("title", rs.getString("title")); m.put("status", rs.getString("status"));
        long sid = rs.getLong("supplier_id"); m.put("supplierId", rs.wasNull()?null:sid);
        m.put("site", rs.getString("site")); m.put("destination", rs.getString("destination"));
        m.put("budget", rs.getBigDecimal("budget"));
        m.put("budgetLimit", rs.getBigDecimal("budget_limit")); m.put("budgetUsed", rs.getBigDecimal("budget_used"));
        m.put("contentId", rs.getLong("content_id")); m.put("promoCode", rs.getString("promo_code"));
        m.put("reviewer", rs.getString("reviewer")); m.put("rejectReason", rs.getString("reject_reason"));
        m.put("commissionRate", rs.getBigDecimal("commission_rate"));
        m.put("unitPrice", rs.getBigDecimal("unit_price")); m.put("budgetPeriod", rs.getString("budget_period"));
        m.put("mediaSites", rs.getString("media_sites")); m.put("adSlot", rs.getString("ad_slot"));
        m.put("timeWindow", rs.getString("time_window"));
        Timestamp sa=rs.getTimestamp("start_at"), ea=rs.getTimestamp("end_at");
        m.put("startAt", sa==null?"":sa.toString()); m.put("endAt", ea==null?"":ea.toString());
        Timestamp submitted = rs.getTimestamp("created_at"), reviewed = rs.getTimestamp("reviewed_at");
        m.put("submittedAt", submitted == null ? "" : submitted.toString());
        m.put("reviewedAt", reviewed == null ? "" : reviewed.toString());
        try { m.put("supplier", rs.getString("supplier")); } catch (SQLException ignored) {}
        return m;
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
                while (rs.next()) out.add(mapRow(rs));
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
        return out;
    }
}
