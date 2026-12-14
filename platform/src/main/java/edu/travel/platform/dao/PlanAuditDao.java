package edu.travel.platform.dao;
import java.sql.*; import java.util.*;
public class PlanAuditDao {
    public String submit(long planId, String title, long supplierId) {
        try (Connection c=DBUtil.getConnection()) {
            try (PreparedStatement ps=c.prepareStatement("SELECT id FROM plan_audit WHERE plan_id=? AND status='PENDING'")) {
                ps.setLong(1,planId);
                try (ResultSet rs=ps.executeQuery()) { if(rs.next()) return "DUPLICATE"; }
            }
            try (PreparedStatement ps=c.prepareStatement("INSERT INTO plan_audit(plan_id,title,supplier_id,status) VALUES(?,?,?,'PENDING')")) {
                ps.setLong(1,planId); ps.setString(2,title); ps.setLong(3,supplierId); ps.executeUpdate();
            }
            return "SUCCESS";
        } catch (SQLException e) { return "ERROR"; }
    }
    /** 状态机：条件更新防并发重复审核 */
    public String review(long id, String decision, String reviewer) {
        try (Connection c=DBUtil.getConnection(); PreparedStatement ps=c.prepareStatement(
                "UPDATE plan_audit SET status=?,reviewer=?,reviewed_at=NOW() WHERE id=? AND status='PENDING'")) {
            ps.setString(1,decision); ps.setString(2,reviewer); ps.setLong(3,id);
            return ps.executeUpdate()>0 ? "SUCCESS" : "STATE_CONFLICT";
        } catch (SQLException e) { return "ERROR"; }
    }
    public List<Map<String,Object>> list() {
        List<Map<String,Object>> out=new ArrayList<>();
        try (Connection c=DBUtil.getConnection(); PreparedStatement ps=c.prepareStatement("SELECT * FROM plan_audit ORDER BY id")) {
            try (ResultSet rs=ps.executeQuery()) { while(rs.next()){
                Map<String,Object> m=new HashMap<>(); m.put("id",rs.getLong("id")); m.put("planId",rs.getLong("plan_id"));
                m.put("title",rs.getString("title")); m.put("status",rs.getString("status"));
                m.put("reviewer",rs.getString("reviewer")); out.add(m);
            }}
        } catch (SQLException e) { throw new RuntimeException(e); }
        return out;
    }
}
