package edu.travel.platform.util;

import edu.travel.platform.dto.Bop;
import edu.travel.platform.service.impl.AuthServiceImpl;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 三视角角色守卫：VISITOR(未登录) / SUPPLIER(资源方) / ADMIN(营销方)。
 * 所有后台接口统一从这里取身份，避免前端隐藏按钮被绕过。
 */
public final class RoleGuard {
    private RoleGuard(){}

    public static Map<String,Object> current(HttpServletRequest req) {
        Object u = req.getSession(false) == null ? null : req.getSession().getAttribute("user");
        // 统一令牌兜底：在 OTA/攻略/Vlog 登录后，平台没有会话也能识别同一身份
        if (u == null) {
            String h = req.getHeader("Authorization");
            if (h != null && h.regionMatches(true, 0, "Bearer ", 0, 7)) {
                String token = h.substring(7).trim();
                if (!token.isEmpty()) {
                    try {
                        Bop b = new AuthServiceImpl().verify(token);
                        if ("SUCCESS".equals(b.getCode()) && b.getData() instanceof Map) u = b.getData();
                    } catch (Exception ignored) { }
                }
            }
        }
        Map<String,Object> out = new LinkedHashMap<>();
        if (u == null) { out.put("role", "VISITOR"); return out; }
        if (u instanceof Map) {
            Map<?,?> m = (Map<?,?>) u;
            for (Map.Entry<?,?> e : m.entrySet()) out.put(String.valueOf(e.getKey()), e.getValue());
            out.putIfAbsent("role", "VISITOR");
            return out;
        }
        try {
            out.put("username", String.valueOf(u.getClass().getMethod("getUsername").invoke(u)));
            out.put("role", String.valueOf(u.getClass().getMethod("getRole").invoke(u)));
            Object v = u.getClass().getMethod("getMemberId").invoke(u);
            if (v != null) out.put("memberId", v);
            Object d = u.getClass().getMethod("getDisplayName").invoke(u);
            if (d != null) out.put("displayName", d);
        } catch (Exception ignored) { out.put("role", "VISITOR"); }
        return out;
    }

    public static String role(HttpServletRequest req) {
        Object r = current(req).get("role");
        return r == null ? "VISITOR" : String.valueOf(r).toUpperCase();
    }

    public static boolean isAdmin(HttpServletRequest req) { return "ADMIN".equals(role(req)); }
    /** 平台资源方与站点资源方都拥有资源方权限，避免一处提交、另一处降级为游客 */
    public static boolean isSupplier(HttpServletRequest req) {
        String r = role(req);
        return "SUPPLIER".equals(r) || "SITE_SUPPLIER".equals(r);
    }
    public static boolean isWebmaster(HttpServletRequest req) { return "WEBMASTER".equals(role(req)); }
    public static String username(HttpServletRequest req) {
        Object v = current(req).get("username");
        return v == null ? "admin" : String.valueOf(v);
    }
    /** 是否能进入分销后台（营销方或资源方） */
    public static boolean inBackstage(HttpServletRequest req) { return isAdmin(req) || isSupplier(req); }
    /** 媒体站长归属站点；非媒体站长返回 null */
    public static String siteScope(HttpServletRequest req) {
        Object v = current(req).get("siteScope");
        return v == null ? null : String.valueOf(v).toUpperCase();
    }

    /**
     * 资源方的数据归属 ID。
     * 平台资源方直接取 memberId；站点资源方按 siteScope 映射到同一 member，
     * 保证在 OTA 提交的计划、报表和佣金在营销平台也能看到。
     */
    public static Long memberId(HttpServletRequest req) {
        Object v = current(req).get("memberId");
        if (v != null) {
            try { return Long.valueOf(String.valueOf(v)); } catch (Exception e) { return null; }
        }
        if (isSupplier(req)) {
            String scope = siteScope(req);
            if ("OTA".equalsIgnoreCase(String.valueOf(scope))) return 1L;
            if ("GUIDE".equalsIgnoreCase(String.valueOf(scope))) return 2L;
            if ("VLOG".equalsIgnoreCase(String.valueOf(scope))) return 3L;
        }
        return null;
    }

    /** 给 Servlet 用的统一拒绝输出 */
    public static void deny(HttpServletResponse resp, String message) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        resp.getWriter().write("{\"code\":\"FORBIDDEN\",\"message\":\"" + escape(message) + "\",\"data\":null}");
    }
    private static String escape(String s) {
        return s == null ? "" : s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", " ");
    }
}
