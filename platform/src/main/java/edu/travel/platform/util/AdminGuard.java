package edu.travel.platform.util;
import jakarta.servlet.http.*;
/** 兼容旧调用：仅 ADMIN 角色可访问；新代码统一使用 RoleGuard */
public final class AdminGuard {
    private AdminGuard(){}
    public static boolean isAdmin(HttpServletRequest req) { return RoleGuard.isAdmin(req); }
    public static void deny(HttpServletResponse resp) throws java.io.IOException {
        RoleGuard.deny(resp, "需要营销方管理员权限");
    }
}
