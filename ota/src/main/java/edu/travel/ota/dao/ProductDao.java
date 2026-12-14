package edu.travel.ota.dao;
import edu.travel.ota.model.Product;
import java.sql.*; import java.util.*;
public class ProductDao {
    public List<Product> list(String city) {
        List<Product> list = new ArrayList<>();
        String sql = "SELECT * FROM product WHERE status='ON'" + (city!=null && !city.isEmpty() ? " AND city LIKE ?" : "") + " ORDER BY id";
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            if (city!=null && !city.isEmpty()) ps.setString(1, "%"+city+"%");
            try (ResultSet rs = ps.executeQuery()) { while (rs.next()) list.add(map(rs)); }
        } catch (SQLException e) { throw new RuntimeException(e); }
        return list;
    }
    public Product detail(long id) {
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement("SELECT * FROM product WHERE id=?")) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? map(rs) : null; }
        } catch (SQLException e) { throw new RuntimeException(e); }
    }
    /** 条件原子扣减库存：stock>=数量 才扣，返回影响行数 */
    public int deduct(Connection c, long id, int qty) {
        try (PreparedStatement ps = c.prepareStatement(
                "UPDATE product SET stock=stock-? WHERE id=? AND stock>=? AND status='ON'")) {
            ps.setInt(1, qty); ps.setLong(2, id); ps.setInt(3, qty);
            return ps.executeUpdate();
        } catch (SQLException e) { throw new RuntimeException(e); }
    }
    private Product map(ResultSet rs) throws SQLException {
        Product p = new Product();
        p.setId(rs.getLong("id")); p.setTitle(rs.getString("title")); p.setType(rs.getString("type"));
        p.setCity(rs.getString("city")); p.setPrice(rs.getBigDecimal("price")); p.setStock(rs.getInt("stock"));
        p.setStatus(rs.getString("status"));
        long sid = rs.getLong("supplier_id"); if(!rs.wasNull()) p.setSupplierId(sid);
        p.setCreatedAt(rs.getTimestamp("created_at"));
        return p;
    }
}
