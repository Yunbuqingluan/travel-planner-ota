package edu.travel.platform.util;
import jakarta.servlet.http.*;
import java.util.Map;
/** 后台数据守卫：仅 ADMIN 角色可访问，前后台隔离 */
public final class AdminGuard {
    private AdminGuard(){}
    public static boolean isAdmin(HttpServletRequest req) {
        Object u = req.getSession(false) == null ? null : req.getSession().getAttribute("user");
        if (u == null) return false;
        String role = "";
        if (u instanceof Map) {
            Object r = ((Map<?,?>)u).get("role");
            role = r == null ? "" : String.valueOf(r);
        } else {
            try { role = String.valueOf(u.getClass().getMethod("getRole").invoke(u)); } catch (Exception ignored) {}
        }
        return "ADMIN".equalsIgnoreCase(role);
    }
    /** 鉴权失败统一输出 */
    public static void deny(HttpServletResponse resp) throws java.io.IOException {
        resp.setContentType("application/json;charset=UTF-8");
        resp.getWriter().write("{\"code\":\"FORBIDDEN\",\"message\":\"需要管理员权限\",\"data\":null}");
    }
}
