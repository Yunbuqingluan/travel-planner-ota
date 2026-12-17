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
    /** 多条件筛选 + 排序 + 分页；page 从 1 开始 */
    public List<Product> search(String city, String type, java.math.BigDecimal minPrice,
                                java.math.BigDecimal maxPrice, String sort, int page, int size) {
        List<Product> list = new ArrayList<>();
        StringBuilder sb = new StringBuilder("SELECT * FROM product WHERE status='ON'");
        if (city != null && !city.isEmpty()) sb.append(" AND city LIKE ?");
        if (type != null && !type.isEmpty()) sb.append(" AND type=?");
        if (minPrice != null) sb.append(" AND price>=?");
        if (maxPrice != null) sb.append(" AND price<=?");
        String order = "price ASC";
        if ("price_desc".equals(sort)) order = "price DESC";
        else if ("stock_desc".equals(sort)) order = "stock DESC";
        else if ("newest".equals(sort)) order = "id DESC";
        sb.append(" ORDER BY ").append(order).append(" LIMIT ? OFFSET ?");
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sb.toString())) {
            int i = 1;
            if (city != null && !city.isEmpty()) ps.setString(i++, "%" + city + "%");
            if (type != null && !type.isEmpty()) ps.setString(i++, type);
            if (minPrice != null) ps.setBigDecimal(i++, minPrice);
            if (maxPrice != null) ps.setBigDecimal(i++, maxPrice);
            ps.setInt(i++, size); ps.setInt(i, Math.max(0, (page - 1) * size));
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
    /** P2 产品管理：营销方查看全部产品（含下架） */
    public List<Product> manageList() {
        List<Product> list = new ArrayList<>();
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(
                "SELECT * FROM product ORDER BY id DESC")) {
            try (ResultSet rs = ps.executeQuery()) { while (rs.next()) list.add(map(rs)); }
        } catch (SQLException e) { throw new RuntimeException(e); }
        return list;
    }
    /** P2：新增产品（营销方） */
    public boolean create(String title, String type, String city, java.math.BigDecimal price, int stock, String coverUrl) {
        if (title == null || title.trim().isEmpty() || type == null || price == null || price.signum() <= 0) return false;
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(
                "INSERT INTO product(title,type,city,price,stock,status,cover_url) VALUES(?,?,?,?,?,'ON',?)")) {
            ps.setString(1, title.trim()); ps.setString(2, type.trim());
            ps.setString(3, city == null ? "" : city.trim()); ps.setBigDecimal(4, price);
            ps.setInt(5, Math.max(0, stock)); ps.setString(6, coverUrl == null ? "" : coverUrl);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) { return false; }
    }
    /** P2：改价/改库存/上下架，仅更新非空字段 */
    public boolean update(long id, java.math.BigDecimal price, Integer stock, String status) {
        StringBuilder sql = new StringBuilder("UPDATE product SET ");
        List<Object> args = new ArrayList<>(); boolean first = true;
        if (price != null && price.signum() > 0) { sql.append("price=?"); args.add(price); first = false; }
        if (stock != null) { if (!first) sql.append(","); sql.append("stock=?"); args.add(Math.max(0, stock)); first = false; }
        if (status != null && ("ON".equalsIgnoreCase(status) || "OFF".equalsIgnoreCase(status))) {
            if (!first) sql.append(","); sql.append("status=?"); args.add(status.toUpperCase()); first = false;
        }
        if (first) return false;
        sql.append(" WHERE id=?"); args.add(id);
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql.toString())) {
            for (int i = 0; i < args.size(); i++) ps.setObject(i + 1, args.get(i));
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { return false; }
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
        p.setCoverUrl(rs.getString("cover_url")); p.setDepartDate(rs.getString("depart_date"));
        p.setSpecs(rs.getString("specs")); p.setRefundRule(rs.getString("refund_rule"));
        p.setIncludeDesc(rs.getString("include_desc"));
        long sid = rs.getLong("supplier_id"); if(!rs.wasNull()) p.setSupplierId(sid);
        p.setDepartureCity(rs.getString("departure_city")); p.setArrivalCity(rs.getString("arrival_city"));
        p.setFlightNo(rs.getString("flight_no")); p.setDepartTime(rs.getString("depart_time"));
        p.setArriveTime(rs.getString("arrive_time"));
        p.setCreatedAt(rs.getTimestamp("created_at"));
        return p;
    }
}
