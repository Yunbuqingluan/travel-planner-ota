package edu.travel.ota.dao;
import edu.travel.ota.model.Order;
import java.sql.*; import java.util.*;
public class OrderDao {
    public long insert(Connection c, Order o) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "INSERT INTO orders(openid,product_id,product_title,amount,status,qty,depart_date,specs) VALUES(?,?,?,?,?,?,?,?)",
                Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, o.getOpenid()); ps.setLong(2, o.getProductId());
            ps.setString(3, o.getProductTitle()); ps.setBigDecimal(4, o.getAmount());
            ps.setString(5, "SUCCESS");
            ps.setInt(6, o.getQty()==null?1:o.getQty());
            ps.setString(7, o.getDepartDate()); ps.setString(8, o.getSpecs());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) { return rs.next() ? rs.getLong(1) : 0; }
        }
    }
    public List<Order> listByOpenid(String openid) {
        List<Order> list = new ArrayList<>();
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(
                "SELECT * FROM orders WHERE openid=? ORDER BY booked_at DESC")) {
            ps.setString(1, openid);
            try (ResultSet rs = ps.executeQuery()) { while (rs.next()) list.add(map(rs)); }
        } catch (SQLException e) { throw new RuntimeException(e); }
        return list;
    }
    private Order map(ResultSet rs) throws SQLException {
        Order o = new Order();
        o.setId(rs.getLong("id")); o.setOpenid(rs.getString("openid"));
        o.setProductId(rs.getLong("product_id")); o.setProductTitle(rs.getString("product_title"));
        o.setAmount(rs.getBigDecimal("amount")); o.setStatus(rs.getString("status"));
        int q = rs.getInt("qty"); if(!rs.wasNull()) o.setQty(q);
        o.setDepartDate(rs.getString("depart_date")); o.setSpecs(rs.getString("specs"));
        o.setBookedAt(rs.getTimestamp("booked_at"));
        return o;
    }
    /** 取消订单：事务内回滚库存、状态置 CANCELLED；openid 保持不变，已取消订单仍可见 */
    public boolean cancel(Connection c, long id, String openid) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT product_id,qty,status,openid FROM orders WHERE id=? AND openid=? AND status='SUCCESS'")) {
            ps.setLong(1, id); ps.setString(2, openid);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return false;
                long pid = rs.getLong("product_id"); int qty = rs.getInt("qty");
                try (PreparedStatement u = c.prepareStatement(
                        "UPDATE product SET stock=stock+? WHERE id=?")) {
                    u.setInt(1, qty); u.setLong(2, pid); u.executeUpdate();
                }
                try (PreparedStatement u = c.prepareStatement(
                        "UPDATE orders SET status='CANCELLED' WHERE id=?")) {
                    u.setLong(1, id); u.executeUpdate();
                }
                return true;
            }
        }
    }
}
