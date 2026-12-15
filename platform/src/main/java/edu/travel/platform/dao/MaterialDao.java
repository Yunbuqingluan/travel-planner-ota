package edu.travel.platform.dao;
import java.sql.*; import java.util.*;
/** 投放素材 DAO */
public class MaterialDao {
    public List<Map<String,Object>> list(String site) {
        List<Map<String,Object>> out = new ArrayList<>();
        String sql = "SELECT id,title,cover_url,landing_url,site,destination,ref_id FROM material WHERE enabled=1" +
                (site == null || site.isEmpty() || "ALL".equalsIgnoreCase(site) ? "" : " AND UPPER(site)=?") + " ORDER BY id";
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            if (site != null && !site.isEmpty() && !"ALL".equalsIgnoreCase(site)) ps.setString(1, site.toUpperCase());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String,Object> m = new LinkedHashMap<>();
                    m.put("id", rs.getLong("id")); m.put("title", rs.getString("title"));
                    m.put("coverUrl", rs.getString("cover_url")); m.put("landingUrl", rs.getString("landing_url"));
                    m.put("site", rs.getString("site")); m.put("destination", rs.getString("destination"));
                    m.put("refId", rs.getLong("ref_id"));
                    out.add(m);
                }
            }
        } catch (SQLException ignored) {}
        return out;
    }
    public Long findId(long id) {
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement("SELECT id FROM material WHERE id=?")) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? rs.getLong(1) : null; }
        } catch (SQLException e) { return null; }
    }
}
