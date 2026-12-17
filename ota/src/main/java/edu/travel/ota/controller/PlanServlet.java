package edu.travel.ota.controller;
import edu.travel.ota.util.HttpApiClient; import edu.travel.ota.util.IdentityGuard; import edu.travel.ota.util.JsonUtil;
import jakarta.servlet.http.*;
import java.io.*; import java.net.*; import java.nio.charset.StandardCharsets; import java.util.*;
/** OTA 分销计划网关：登录用户才能提交；携带用户令牌让平台从账号推导资源方身份 */
public class PlanServlet extends HttpServlet {
    @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Map<String,Object> me = IdentityGuard.current(req);
        if (me == null) { IdentityGuard.deny(resp,"NOT_LOGIN","请先登录资源方账号"); return; }
        // 计划列表：统一走平台按登录身份过滤，站点资源方也能看到自己提交的计划
        String result;
        if ("plans".equals(req.getParameter("action"))) {
            result = getWithToken("/api/audit", bearer(req));
        } else {
            // 素材列表由平台按登录资源方归属过滤，网关透传用户令牌
            result = getWithToken("/api/material?site=ALL", bearer(req));
        }
        resp.setContentType("application/json;charset=UTF-8");
        resp.getWriter().write(result);
    }
    @Override protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Map<String,Object> me = IdentityGuard.current(req);
        if (me == null) { IdentityGuard.deny(resp,"NOT_LOGIN","请先登录资源方账号"); return; }
        String body = new String(req.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        Map<String,Object> m = JsonUtil.parseObject(body);
        String action = req.getParameter("action");
        String path;
        if ("withdraw".equals(action)) {
            path = "/api/audit?action=withdraw";
        } else if ("update".equals(action)) {
            path = "/api/audit?action=update";
        } else if ("material".equals(action)) {
            path = "/api/material";
        } else {
            // 提交计划：强制站点为 OTA，忽略前端可能伪造的 site/supplierId
            m.put("site", "ota");
            m.remove("supplierId");
            path = "/api/audit?action=submit";
        }
        String json = JsonUtil.toJson(m);
        // 用站点机器账号签名 + 用户令牌双重调用平台
        String result = postWithToken(path, json, bearer(req));
        resp.setContentType("application/json;charset=UTF-8");
        resp.getWriter().write(result);
    }
    private String bearer(HttpServletRequest req){
        String h = req.getHeader("Authorization");
        return h == null ? "" : h;
    }
    private String postWithToken(String path, String json, String auth){
        String base = "http://localhost:8080/platform", appId = "sanya_supplier", secret = "sec_supplier_001";
        try (InputStream in = Thread.currentThread().getContextClassLoader().getResourceAsStream("cross.properties")) {
            if (in != null) {
                Properties p = new Properties(); p.load(in);
                base = p.getProperty("platform.base", base);
                appId = p.getProperty("app.id", appId); secret = p.getProperty("app.secret", secret);
            }
        } catch (Exception ignored) {}
        String env = System.getenv("TRAVEL_PLATFORM_BASE");
        if (env != null && !env.trim().isEmpty()) base = env.trim();
        String sep = path.contains("?") ? "&" : "?";
        String url = base + path + sep + "appId=" + URLEncoder.encode(appId, StandardCharsets.UTF_8)
                + "&appSecret=" + URLEncoder.encode(secret, StandardCharsets.UTF_8);
        HttpURLConnection conn = null;
        try {
            conn = (HttpURLConnection) new URL(url).openConnection();
            conn.setRequestMethod("POST"); conn.setConnectTimeout(3000); conn.setReadTimeout(3000);
            conn.setDoOutput(true); conn.setRequestProperty("Content-Type","application/json;charset=UTF-8");
            if (!auth.isEmpty()) conn.setRequestProperty("Authorization", auth);
            byte[] data = json.getBytes(StandardCharsets.UTF_8);
            conn.setFixedLengthStreamingMode(data.length);
            try (OutputStream os = conn.getOutputStream()) { os.write(data); }
            InputStream is = conn.getResponseCode() < 400 ? conn.getInputStream() : conn.getErrorStream();
            if (is == null) return "{\"code\":\"CALL_FAILED\",\"message\":\"平台无响应\"}";
            StringBuilder sb = new StringBuilder();
            try (BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
                String line; while ((line = br.readLine()) != null) sb.append(line);
            }
            return sb.toString();
        } catch (Exception e) { return "{\"code\":\"CALL_FAILED\",\"message\":\"调用平台失败\"}"; }
        finally { if (conn != null) conn.disconnect(); }
    }
    /** 带用户令牌读取平台接口，让平台按真实资源方身份过滤计划 */
    private String getWithToken(String path, String auth) {
        String base = "http://localhost:8080/platform", appId = "sanya_supplier", secret = "sec_supplier_001";
        try (InputStream in = Thread.currentThread().getContextClassLoader().getResourceAsStream("cross.properties")) {
            if (in != null) {
                Properties p = new Properties(); p.load(in);
                base = p.getProperty("platform.base", base);
                appId = p.getProperty("app.id", appId); secret = p.getProperty("app.secret", secret);
            }
        } catch (Exception ignored) {}
        String env = System.getenv("TRAVEL_PLATFORM_BASE");
        if (env != null && !env.trim().isEmpty()) base = env.trim();
        String sep = path.contains("?") ? "&" : "?";
        String url = base + path + sep + "appId=" + URLEncoder.encode(appId, StandardCharsets.UTF_8)
                + "&appSecret=" + URLEncoder.encode(secret, StandardCharsets.UTF_8);
        HttpURLConnection conn = null;
        try {
            conn = (HttpURLConnection) new URL(url).openConnection();
            conn.setRequestMethod("GET"); conn.setConnectTimeout(3000); conn.setReadTimeout(3000);
            if (!auth.isEmpty()) conn.setRequestProperty("Authorization", auth);
            InputStream is = conn.getResponseCode() < 400 ? conn.getInputStream() : conn.getErrorStream();
            if (is == null) return "{\"code\":\"CALL_FAILED\",\"message\":\"平台无响应\"}";
            StringBuilder sb = new StringBuilder();
            try (BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
                String line; while ((line = br.readLine()) != null) sb.append(line);
            }
            return sb.toString();
        } catch (Exception e) { return "{\"code\":\"CALL_FAILED\",\"message\":\"调用平台失败\"}"; }
        finally { if (conn != null) conn.disconnect(); }
    }
}
