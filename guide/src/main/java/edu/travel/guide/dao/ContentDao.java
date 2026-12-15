package edu.travel.guide.dao;
import edu.travel.guide.model.Content; import java.sql.*; import java.util.*;
public class ContentDao {
    public List<Content> list(String dest){
        List<Content> out=new ArrayList<>();
        String sql="SELECT * FROM content WHERE status='PUBLISHED'"+(dest!=null&&!dest.isEmpty()?" AND destination LIKE ?":"")+" ORDER BY id DESC";
        try (Connection c=DBUtil.getConnection(); PreparedStatement ps=c.prepareStatement(sql)) {
            if(dest!=null&&!dest.isEmpty()) ps.setString(1,"%"+dest+"%");
            try (ResultSet rs=ps.executeQuery()) { while(rs.next()) out.add(map(rs)); }
        } catch (SQLException e) { throw new RuntimeException(e); }
        return out;
    }
    public Content detail(long id){
        try (Connection c=DBUtil.getConnection(); PreparedStatement ps=c.prepareStatement("SELECT * FROM content WHERE id=?")) {
            ps.setLong(1,id);
            try (ResultSet rs=ps.executeQuery()) { return rs.next()?map(rs):null; }
        } catch (SQLException e) { throw new RuntimeException(e); }
    }
    private Content map(ResultSet rs) throws SQLException {
        Content c=new Content(); c.setId(rs.getLong("id")); c.setTitle(rs.getString("title"));
        c.setSummary(rs.getString("summary")); c.setBody(rs.getString("body"));
        c.setVideoUrl(rs.getString("video_url")); c.setDestination(rs.getString("destination"));
        c.setCoverUrl(rs.getString("cover_url"));
        long a=rs.getLong("author_id"); if(!rs.wasNull()) c.setAuthorId(a);
        c.setAuthorName(rs.getString("author_name")); c.setDuration(rs.getString("duration"));
        int vc = rs.getInt("view_count"); if(!rs.wasNull()) c.setViewCount(vc);
        c.setStatus(rs.getString("status")); c.setCreatedAt(rs.getTimestamp("created_at"));
        return c;
    }
}
