package edu.travel.platform.util;
import edu.travel.platform.dao.DBUtil;
import java.sql.*;
public final class SignUtil {
    private SignUtil(){}
    /** 校验调用方身份：appId 即 member.username，appSecret 即 app_secret，且状态 ACTIVE */
    public static boolean check(String appId, String appSecret) {
        if (appId == null || appSecret == null || appId.isEmpty() || appSecret.isEmpty()) return false;
        String sql = "SELECT COUNT(*) FROM member WHERE username=? AND app_secret=? AND status='ACTIVE'";
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, appId); ps.setString(2, appSecret);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() && rs.getInt(1) > 0; }
        } catch (Exception e) { return false; }
    }
}
