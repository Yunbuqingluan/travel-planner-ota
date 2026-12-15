package edu.travel.ota.dao;
import java.sql.*; import java.util.*;
/** 本地上报补偿队列：先落库再发，失败留待下次重试 */
public class TrackOutboxDao {
    public long enqueue(String payload) {
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(
                "INSERT INTO track_outbox(payload,status,retries) VALUES(?,'PENDING',0)",
                Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, payload); ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) { return rs.next() ? rs.getLong(1) : 0; }
        } catch (Exception e) { return 0; }
    }
    public void mark(long id, boolean ok, String error) {
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(
                "UPDATE track_outbox SET status=?,last_error=?,sent_at=" + (ok ? "NOW()" : "NULL") + " WHERE id=?")) {
            ps.setString(1, ok ? "SENT" : "PENDING"); ps.setString(2, error == null ? "" : error);
            ps.setLong(3, id); ps.executeUpdate();
        } catch (Exception ignored) {}
    }
    /** 取出可重试的记录（失败次数 < 3） */
    public List<Map<String,Object>> pending(int limit) {
        List<Map<String,Object>> out = new ArrayList<>();
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(
                "SELECT id,payload,retries FROM track_outbox WHERE status='PENDING' AND retries<3 ORDER BY id LIMIT ?")) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String,Object> m = new HashMap<>();
                    m.put("id", rs.getLong("id")); m.put("payload", rs.getString("payload"));
                    m.put("retries", rs.getInt("retries")); out.add(m);
                }
            }
        } catch (Exception ignored) {}
        return out;
    }
    public void bump(long id) {
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(
                "UPDATE track_outbox SET retries=retries+1,status=IF(retries+1>=3,'FAILED','PENDING') WHERE id=?")) {
            ps.setLong(1, id); ps.executeUpdate();
        } catch (Exception ignored) {}
    }
}
