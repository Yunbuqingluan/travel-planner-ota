package edu.travel.platform.dao;
import edu.travel.platform.dto.Bop; import edu.travel.platform.model.Account;
import edu.travel.platform.util.PasswordUtil;
import java.sql.*; import java.util.*;
public class AccountDao {
    /**
     * 统一注册入口。角色白名单：TOURIST / SUPPLIER 可公开注册，ADMIN 一律拒绝。
     * - TOURIST：只建账号，openid=u_用户名，不建 member（游客不参与分销）
     * - SUPPLIER：建账号并自动创建 member 记录并回写 member_id
     */
    public Bop register(String username, String password, String role) {
        if (username == null || username.trim().isEmpty()) return new Bop("INVALID_PARAM","用户名不能为空",null);
        if (password == null || password.length()<4) return new Bop("WEAK_PASSWORD","密码至少4位",null);
        String r = (role==null||role.trim().isEmpty()) ? "TOURIST" : role.trim().toUpperCase();
        if (!"TOURIST".equals(r) && !"SUPPLIER".equals(r)) return new Bop("FORBIDDEN","不允许注册该角色",null);
        username = username.trim();
        String openid = "u_" + username;
        String hash = PasswordUtil.hash(password);
        Connection c = null;
        try {
            c = DBUtil.getConnection(); c.setAutoCommit(false);
            try (PreparedStatement ps=c.prepareStatement("SELECT id FROM account WHERE username=?")) {
                ps.setString(1,username);
                try (ResultSet rs=ps.executeQuery()) { if(rs.next()) { c.rollback(); return new Bop("DUPLICATE","用户名已存在",null); } }
            }
            long accountId;
            try (PreparedStatement ps=c.prepareStatement(
                    "INSERT INTO account(username,password_hash,role,openid,display_name) VALUES(?,?,?,?,?)",
                    Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1,username); ps.setString(2,hash); ps.setString(3,r); ps.setString(4,openid);
                ps.setString(5, "TOURIST".equals(r) ? username : username + "（资源方）");
                ps.executeUpdate();
                try (ResultSet keys=ps.getGeneratedKeys()) { accountId = keys.next() ? keys.getLong(1) : 0; }
            }
            long memberId = 0;
            if ("SUPPLIER".equals(r)) {
                try (PreparedStatement ps=c.prepareStatement("SELECT id FROM member WHERE username=?")) {
                    ps.setString(1,username);
                    try (ResultSet rs=ps.executeQuery()) { if(rs.next()) memberId = rs.getLong(1); }
                }
                if (memberId == 0) {
                    try (PreparedStatement ps=c.prepareStatement(
                            "INSERT INTO member(username,app_secret,role,status) VALUES(?,?,'SUPPLIER','ACTIVE')",
                            Statement.RETURN_GENERATED_KEYS)) {
                        ps.setString(1,username);
                        ps.setString(2,"sec_" + UUID.randomUUID().toString().replace("-",""));
                        ps.executeUpdate();
                        try (ResultSet keys=ps.getGeneratedKeys()) { memberId = keys.next() ? keys.getLong(1) : 0; }
                    }
                }
                try (PreparedStatement ps=c.prepareStatement("UPDATE account SET member_id=? WHERE id=?")) {
                    ps.setLong(1,memberId); ps.setLong(2,accountId); ps.executeUpdate();
                }
            }
            c.commit();
            Map<String,Object> data = new LinkedHashMap<>();
            data.put("username", username); data.put("openid", openid); data.put("role", r);
            data.put("memberId", memberId == 0 ? null : memberId);
            return new Bop("SUCCESS", ("TOURIST".equals(r)?"游客":"资源方")+"账号创建成功，请登录", data);
        } catch (SQLException e) {
            if (c != null) { try { c.rollback(); } catch (SQLException ignored) {} }
            return new Bop("ERROR","系统错误: " + e.getMessage(),null);
        } finally {
            if (c != null) { try { c.setAutoCommit(true); c.close(); } catch (SQLException ignored) {} }
        }
    }

    public Bop login(String username, String password) {
        if (username==null || password==null) return new Bop("BAD_PASSWORD","用户名或密码错误",null);
        Connection c = null;
        try {
            c = DBUtil.getConnection();
            Account a;
            try (PreparedStatement ps=c.prepareStatement("SELECT * FROM account WHERE username=?")) {
                ps.setString(1,username.trim());
                try (ResultSet rs=ps.executeQuery()) {
                    if(!rs.next()) return new Bop("NOT_FOUND","账号不存在",null);
                    String status = rs.getString("status");
                    if(status != null && "DISABLED".equalsIgnoreCase(status)) return new Bop("DISABLED","账号已停用，请联系管理员",null);
                    if(!PasswordUtil.hash(password).equals(rs.getString("password_hash"))) return new Bop("BAD_PASSWORD","密码错误",null);
                    a=new Account(); a.setId(rs.getLong("id")); a.setUsername(rs.getString("username"));
                    a.setRole(rs.getString("role")); a.setCreatedAt(rs.getTimestamp("created_at"));
                    long mid = rs.getLong("member_id"); a.setMemberId(rs.wasNull() ? null : mid);
                    a.setDisplayName(rs.getString("display_name")); a.setOpenid(rs.getString("openid"));
                    a.setSiteScope(rs.getString("site_scope"));
                }
            }
            String token = "tk_" + UUID.randomUUID().toString().replace("-","");
            try (PreparedStatement ps=c.prepareStatement("UPDATE account SET token=?,token_expire=DATE_ADD(NOW(),INTERVAL 24 HOUR) WHERE id=?")) {
                ps.setString(1,token); ps.setLong(2,a.getId()); ps.executeUpdate();
            }
            a.setToken(token);
            Map<String,Object> data = new LinkedHashMap<>();
            data.put("username", a.getUsername()); data.put("role", a.getRole());
            data.put("openid", a.getOpenid()); data.put("token", token);
            data.put("memberId", a.getMemberId()); data.put("displayName", a.getDisplayName());
            data.put("siteScope", a.getSiteScope());
            return new Bop("SUCCESS","登录成功", data);
        } catch (SQLException e) { return new Bop("ERROR","系统错误",null); }
        finally { if (c != null) { try { c.close(); } catch (SQLException ignored) {} } }
    }

    /** token 校验：四站凭此换取统一身份，失效返回 INVALID_TOKEN */
    public Bop verify(String token) {
        if (token==null || token.trim().isEmpty()) return new Bop("INVALID_TOKEN","缺少令牌",null);
        try (Connection c=DBUtil.getConnection();
             PreparedStatement ps=c.prepareStatement("SELECT username,role,openid,member_id,display_name,site_scope FROM account WHERE token=? AND token_expire>NOW()")) {
            ps.setString(1,token.trim());
            try (ResultSet rs=ps.executeQuery()) {
                if(!rs.next()) return new Bop("INVALID_TOKEN","登录已失效，请重新登录",null);
                Map<String,Object> data = new LinkedHashMap<>();
                data.put("username", rs.getString("username")); data.put("role", rs.getString("role"));
                data.put("openid", rs.getString("openid"));
                long mid = rs.getLong("member_id"); if(!rs.wasNull()) data.put("memberId", mid);
                data.put("displayName", rs.getString("display_name"));
                data.put("siteScope", rs.getString("site_scope"));
                return new Bop("SUCCESS","有效", data);
            }
        } catch (SQLException e) { return new Bop("ERROR","系统错误",null); }
    }

    public Bop logout(String token) {
        if (token==null) return new Bop("SUCCESS","已退出",null);
        try (Connection c=DBUtil.getConnection(); PreparedStatement ps=c.prepareStatement("UPDATE account SET token=NULL,token_expire=NULL WHERE token=?")) {
            ps.setString(1,token); ps.executeUpdate(); return new Bop("SUCCESS","已退出",null);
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

    /** 会员列表（可登录账号），含启用状态与画像摘要 */
    public List<Map<String,Object>> listAccounts() {
        List<Map<String,Object>> out=new ArrayList<>();
        String sql="SELECT a.username,a.role,a.display_name,a.site_scope,a.status,a.openid,a.member_id," +
                "p.top_destination,p.behavior_count FROM account a " +
                "LEFT JOIN user_profile p ON p.openid=a.openid ORDER BY a.id";
        try (Connection c=DBUtil.getConnection(); PreparedStatement ps=c.prepareStatement(sql)) {
            try (ResultSet rs=ps.executeQuery()) { while(rs.next()){
                Map<String,Object> m=new LinkedHashMap<>();
                m.put("username",rs.getString("username")); m.put("role",rs.getString("role"));
                m.put("displayName",rs.getString("display_name")); m.put("siteScope",rs.getString("site_scope"));
                m.put("status",rs.getString("status")); m.put("openid",rs.getString("openid"));
                long mid=rs.getLong("member_id"); m.put("memberId",rs.wasNull()?null:mid);
                m.put("topDestination",rs.getString("top_destination")); m.put("behaviorCount",rs.getInt("behavior_count"));
                out.add(m);
            }}
        } catch (SQLException e) { throw new RuntimeException(e); }
        return out;
    }

    /** 管理员新增会员（游客/资源方），返回是否成功 */
    public boolean createAccount(String username,String password,String role,String displayName) {
        if(username==null||username.trim().isEmpty()||password==null||password.length()<4) return false;
        String r=(role==null||role.trim().isEmpty())?"TOURIST":role.trim().toUpperCase();
        if(!"TOURIST".equals(r)&&!"SUPPLIER".equals(r)) return false;
        try (Connection c=DBUtil.getConnection(); PreparedStatement ps=c.prepareStatement(
                "INSERT INTO account(username,password_hash,role,openid,display_name,site_scope,status) VALUES(?,?,?,?,?,?, 'ACTIVE')")) {
            ps.setString(1,username.trim()); ps.setString(2,PasswordUtil.hash(password));
            ps.setString(3,r); ps.setString(4,"u_"+username.trim());
            ps.setString(5,displayName==null||displayName.isEmpty()?username.trim():displayName);
            ps.setString(6,"SUPPLIER".equals(r)?"PLATFORM":"ALL");
            return ps.executeUpdate()==1;
        } catch (SQLException e) { return false; }
    }

    /**
     * P1 会员档案：管理员维护账号的会员归属/角色/站点范围。
     * memberId=null 时不改绑定；角色与站点范围做白名单校验，防止造出无法登录到正确后台的账号。
     */
    public boolean updateProfile(String username, String role, String siteScope, Long memberId) {
        if (username == null || username.trim().isEmpty()) return false;
        String r = role == null ? "" : role.trim().toUpperCase();
        if (!r.isEmpty() && !"TOURIST".equals(r) && !"SUPPLIER".equals(r) && !"ADMIN".equals(r)
                && !"SITE_ADMIN".equals(r) && !"SITE_SUPPLIER".equals(r) && !"WEBMASTER".equals(r)) return false;
        String scope = siteScope == null ? "" : siteScope.trim().toUpperCase();
        if (!scope.isEmpty() && !"ALL".equals(scope) && !"PLATFORM".equals(scope) && !"OTA".equals(scope)
                && !"GUIDE".equals(scope) && !"VLOG".equals(scope)) return false;
        StringBuilder sql = new StringBuilder("UPDATE account SET ");
        List<Object> args = new ArrayList<>();
        boolean first = true;
        if (!r.isEmpty()) { sql.append("role=?"); args.add(r); first = false; }
        if (!scope.isEmpty()) { if (!first) sql.append(","); sql.append("site_scope=?"); args.add(scope); first = false; }
        if (memberId != null) { if (!first) sql.append(","); sql.append("member_id=?"); args.add(memberId); first = false; }
        if (first) return false;
        sql.append(" WHERE username=?"); args.add(username.trim());
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql.toString())) {
            for (int i = 0; i < args.size(); i++) ps.setObject(i + 1, args.get(i));
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { return false; }
    }

    /** 管理员修改会员昵称/角色/状态；status=DISABLED 时同时清 token 强制下线 */
    public boolean updateAccount(String username,String displayName,String status) {
        if(username==null||username.trim().isEmpty()) return false;
        try (Connection c=DBUtil.getConnection()) {
            int n;
            if(displayName!=null && !displayName.isEmpty()) {
                try (PreparedStatement ps=c.prepareStatement("UPDATE account SET display_name=? WHERE username=?")) {
                    ps.setString(1,displayName); ps.setString(2,username.trim()); n=ps.executeUpdate();
                }
            } else n=1;
            if(status!=null && ("ACTIVE".equalsIgnoreCase(status)||"DISABLED".equalsIgnoreCase(status))) {
                try (PreparedStatement ps=c.prepareStatement("UPDATE account SET status=? WHERE username=?")) {
                    ps.setString(1,status.toUpperCase()); ps.setString(2,username.trim()); ps.executeUpdate();
                }
                if("DISABLED".equalsIgnoreCase(status)) {
                    try (PreparedStatement ps=c.prepareStatement("UPDATE account SET token=NULL,token_expire=NULL WHERE username=?")) {
                        ps.setString(1,username.trim()); ps.executeUpdate();
                    }
                }
            }
            return n>0;
        } catch (SQLException e) { return false; }
    }
}
