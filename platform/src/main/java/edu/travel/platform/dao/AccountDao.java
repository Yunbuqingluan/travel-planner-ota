package edu.travel.platform.dao;
import edu.travel.platform.dto.Bop; import edu.travel.platform.model.Account;
import edu.travel.platform.util.PasswordUtil;
import java.sql.*; import java.util.*;
public class AccountDao {
    public Bop register(String username, String password, String role) {
        if (username==null || username.trim().isEmpty()) return new Bop("INVALID_PARAM","用户名不能为空",null);
        if (password==null || password.length()<4) return new Bop("WEAK_PASSWORD","密码至少4位",null);
        if (!Arrays.asList("ADMIN","SUPPLIER","WEBMASTER").contains(role)) role="WEBMASTER";
        try (Connection c = DBUtil.getConnection()) {
            try (PreparedStatement ps=c.prepareStatement("SELECT id FROM account WHERE username=?")) {
                ps.setString(1,username);
                try (ResultSet rs=ps.executeQuery()) { if(rs.next()) return new Bop("DUPLICATE","用户名已存在",null); }
            }
            try (PreparedStatement ps=c.prepareStatement("INSERT INTO account(username,password_hash,role) VALUES(?,?,?)")) {
                ps.setString(1,username); ps.setString(2,PasswordUtil.hash(password)); ps.setString(3,role); ps.executeUpdate();
            }
            return new Bop("SUCCESS","注册成功",null);
        } catch (SQLException e) { return new Bop("ERROR","系统错误: "+e.getMessage(),null); }
    }
    public Bop login(String username, String password) {
        try (Connection c=DBUtil.getConnection(); PreparedStatement ps=c.prepareStatement("SELECT * FROM account WHERE username=?")) {
            ps.setString(1,username);
            try (ResultSet rs=ps.executeQuery()) {
                if(!rs.next()) return new Bop("NOT_FOUND","账号不存在",null);
                if(!PasswordUtil.hash(password).equals(rs.getString("password_hash"))) return new Bop("BAD_PASSWORD","密码错误",null);
                Account a=new Account(); a.setId(rs.getLong("id")); a.setUsername(rs.getString("username"));
                a.setRole(rs.getString("role")); a.setCreatedAt(rs.getTimestamp("created_at"));
                return new Bop("SUCCESS","登录成功",a);
            }
        } catch (SQLException e) { return new Bop("ERROR","系统错误",null); }
    }
    public List<Map<String,Object>> listMembers() {
        List<Map<String,Object>> out=new ArrayList<>();
        try (Connection c=DBUtil.getConnection(); PreparedStatement ps=c.prepareStatement("SELECT username,role,status FROM member")) {
            try (ResultSet rs=ps.executeQuery()) { while(rs.next()){
                Map<String,Object> m=new HashMap<>(); m.put("username",rs.getString("username"));
                m.put("role",rs.getString("role")); m.put("status",rs.getString("status")); out.add(m);
            }}
        } catch (SQLException e) { throw new RuntimeException(e); }
        return out;
    }
}
