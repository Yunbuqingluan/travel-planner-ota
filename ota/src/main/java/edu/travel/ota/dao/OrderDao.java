package edu.travel.ota.dao;
import edu.travel.ota.model.Order;
import java.sql.*; import java.util.*;
public class OrderDao {
    public long insert(Connection c, Order o) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "INSERT INTO orders(openid,product_id,product_title,amount,status) VALUES(?,?,?,?,?)",
                Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, o.getOpenid()); ps.setLong(2, o.getProductId());
            ps.setString(3, o.getProductTitle()); ps.setBigDecimal(4, o.getAmount());
            ps.setString(5, "SUCCESS");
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
        o.setBookedAt(rs.getTimestamp("booked_at"));
        return o;
    }
}
