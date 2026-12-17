package edu.travel.platform.dao;
import java.sql.*; import java.util.*;
/** 投放素材 DAO：公共素材 + 资源方自建素材（按归属隔离） */
public class MaterialDao {
    /** supplierId=null 表示营销方全站视图；非 null 只看公共素材 + 自己的素材 */
    public List<Map<String,Object>> list(String site, Long supplierId) {
        List<Map<String,Object>> out = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT id,title,cover_url,landing_url,site,destination,ref_id,supplier_id FROM material WHERE enabled=1");
        List<Object> args = new ArrayList<>();
        if (site != null && !site.isEmpty() && !"ALL".equalsIgnoreCase(site)) {
            sql.append(" AND UPPER(site)=?"); args.add(site.toUpperCase());
        }
        if (supplierId != null) {
            sql.append(" AND (supplier_id IS NULL OR supplier_id=?)"); args.add(supplierId);
        }
        sql.append(" ORDER BY (supplier_id IS NULL) DESC, id");
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql.toString())) {
            for (int i=0;i<args.size();i++) ps.setObject(i+1, args.get(i));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String,Object> m = new LinkedHashMap<>();
                    m.put("id", rs.getLong("id")); m.put("title", rs.getString("title"));
                    m.put("coverUrl", rs.getString("cover_url")); m.put("landingUrl", rs.getString("landing_url"));
                    m.put("site", rs.getString("site")); m.put("destination", rs.getString("destination"));
                    m.put("refId", rs.getLong("ref_id"));
                    long owner = rs.getLong("supplier_id");
                    m.put("supplierId", rs.wasNull() ? null : owner);
                    out.add(m);
                }
            }
        } catch (SQLException ignored) {}
        return out;
    }
    /** 公共素材或指定资源方自己的素材才可用；返回素材 ID，否则 null */
    public Long findId(long id, Long supplierId) {
        String sql = supplierId == null
                ? "SELECT id FROM material WHERE id=?"
                : "SELECT id FROM material WHERE id=? AND (supplier_id IS NULL OR supplier_id=?)";
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, id);
            if (supplierId != null) ps.setLong(2, supplierId);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? rs.getLong(1) : null; }
        } catch (SQLException e) { return null; }
    }
    /** 资源方自建素材；supplierId=null 时作为公共素材（仅营销方） */
    public long create(String title, String site, String destination, String landingUrl, long refId, Long supplierId) {
        String sql = "INSERT INTO material(title,site,destination,landing_url,ref_id,supplier_id) VALUES(?,?,?,?,?,?)";
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, title); ps.setString(2, site); ps.setString(3, destination);
            ps.setString(4, landingUrl); ps.setLong(5, refId);
            if (supplierId == null) ps.setNull(6, Types.BIGINT); else ps.setLong(6, supplierId);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) { return keys.next() ? keys.getLong(1) : 0; }
        } catch (SQLException e) { return 0; }
    }
}
