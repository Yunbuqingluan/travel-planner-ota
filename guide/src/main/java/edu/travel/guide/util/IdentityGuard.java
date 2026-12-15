package edu.travel.guide.util;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 统一身份守卫：令牌由营销平台签发，本站只认平台 verify 结果，
 * 不再信任请求体/参数里自带的 openid。
 */
public final class IdentityGuard {
    private IdentityGuard() {}

    /** 解析 Bearer token 并向平台核验；未登录或失效返回 null */
    public static Map<String, Object> current(HttpServletRequest req) {
        String token = bearer(req);
        if (token.isEmpty()) return null;
        Map<String, Object> body = new HashMap<>();
        body.put("token", token);
        String json = HttpApiClient.post("/api/auth?action=verify", JsonUtil.toJson(body));
        Map<String, Object> resp = JsonUtil.parseObject(json);
        if (!"SUCCESS".equals(str(resp.get("code")))) return null;
        Object d = resp.get("data");
        if (d == null) return null;
        Map<String, Object> data = (d instanceof Map) ? cast((Map<?, ?>) d) : JsonUtil.parseObject(String.valueOf(d));
        return data.isEmpty() ? null : data;
    }

    /** 需要登录的接口取这个 openid，绝不使用请求里的 openid */
    public static String openid(Map<String, Object> me) {
        return me == null ? "" : str(me.get("openid"));
    }

    /** 未登录直接返回 401 JSON，返回 true 表示已经写出响应 */
    public static boolean denyIfGuest(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if (current(req) != null) return false;
        deny(resp, "NOT_LOGIN", "请先登录");
        return true;
    }

    public static void deny(HttpServletResponse resp, String code, String message) throws IOException {
        resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        resp.setContentType("application/json;charset=UTF-8");
        resp.getWriter().write("{\"code\":\"" + escape(code) + "\",\"message\":\""
                + escape(message) + "\",\"data\":null}");
    }

    private static String bearer(HttpServletRequest req) {
        String h = req.getHeader("Authorization");
        if (h == null) return "";
        h = h.trim();
        if (h.regionMatches(true, 0, "Bearer ", 0, 7)) return h.substring(7).trim();
        return "";
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> cast(Map<?, ?> m) {
        Map<String, Object> out = new LinkedHashMap<>();
        for (Map.Entry<?, ?> e : m.entrySet()) out.put(String.valueOf(e.getKey()), e.getValue());
        return out;
    }

    private static String str(Object o) { return o == null ? "" : String.valueOf(o); }

    private static String escape(String s) {
        return str(s).replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", " ");
    }
}
