package edu.travel.guide.dao;
import edu.travel.guide.dto.Bop; import edu.travel.guide.model.SiteUser; import edu.travel.guide.util.PasswordUtil;
import java.sql.*;
public class SiteUserDao {
    private final String site;
    public SiteUserDao(String site){ this.site=site; }
    public Bop register(String username,String password){
        if(username==null||username.trim().isEmpty()) return new Bop("INVALID_PARAM","用户名不能为空",null);
        if(password==null||password.length()<4) return new Bop("WEAK_PASSWORD","密码至少4位",null);
        try (Connection c=DBUtil.getConnection()) {
            try (PreparedStatement ps=c.prepareStatement("SELECT id FROM site_user WHERE username=?")) {
                ps.setString(1,username);
                try (ResultSet rs=ps.executeQuery()) { if(rs.next()) return new Bop("DUPLICATE","用户名已存在",null); }
            }
            String openid="site-"+site+"-openid-"+username;
            try (PreparedStatement ps=c.prepareStatement("INSERT INTO site_user(username,password_hash,openid) VALUES(?,?,?)")) {
                ps.setString(1,username); ps.setString(2,PasswordUtil.hash(password)); ps.setString(3,openid); ps.executeUpdate();
            }
            SiteUser u=new SiteUser(); u.setUsername(username); u.setOpenid(openid);
            return new Bop("SUCCESS","注册成功",u);
        } catch (SQLException e) { return new Bop("ERROR","系统错误",null); }
    }
    public Bop login(String username,String password){
        try (Connection c=DBUtil.getConnection(); PreparedStatement ps=c.prepareStatement("SELECT * FROM site_user WHERE username=?")) {
            ps.setString(1,username);
            try (ResultSet rs=ps.executeQuery()) {
                if(!rs.next()) return new Bop("NOT_FOUND","账号不存在",null);
                if(!PasswordUtil.hash(password).equals(rs.getString("password_hash"))) return new Bop("BAD_PASSWORD","密码错误",null);
                SiteUser u=new SiteUser(); u.setId(rs.getLong("id")); u.setUsername(rs.getString("username"));
                u.setOpenid(rs.getString("openid")); u.setCreatedAt(rs.getTimestamp("created_at"));
                return new Bop("SUCCESS","登录成功",u);
            }
        } catch (SQLException e) { return new Bop("ERROR","系统错误",null); }
    }
}
