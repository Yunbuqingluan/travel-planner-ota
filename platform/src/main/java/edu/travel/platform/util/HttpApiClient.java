package edu.travel.platform.util;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.Properties;
/** 跨站 HTTP 客户端：零第三方依赖，携带 appId/appSecret 令牌调用营销平台 */
public final class HttpApiClient {
    private static final String BASE;
    private static final String APP_ID;
    private static final String SECRET;
    static {
        String base = "http://localhost:8080/platform", id = "", sec = "";
        try (InputStream in = Thread.currentThread().getContextClassLoader().getResourceAsStream("cross.properties")) {
            if (in != null) {
                Properties p = new Properties(); p.load(in);
                base = p.getProperty("platform.base", base);
                id = p.getProperty("app.id", "");
                sec = p.getProperty("app.secret", "");
            }
        } catch (Exception ignored) {}
        // 环境变量优先，便于部署到非本地环境
        String envBase = System.getenv("TRAVEL_PLATFORM_BASE");
        if (envBase != null && !envBase.trim().isEmpty()) base = envBase.trim();
        BASE = base; APP_ID = id; SECRET = sec;
    }
    private HttpApiClient() {}
    /** 带令牌的 POST，body 为 JSON 字符串 */
    public static String post(String path, String json) {
        String url = BASE + path + (path.contains("?") ? "&" : "?")
                   + "appId=" + enc(APP_ID) + "&appSecret=" + enc(SECRET);
        HttpURLConnection conn = null;
        try {
            conn = (HttpURLConnection) new URL(url).openConnection();
            conn.setRequestMethod("POST");
            conn.setConnectTimeout(3000); conn.setReadTimeout(3000);
            conn.setDoOutput(true);
            conn.setRequestProperty("Content-Type", "application/json;charset=UTF-8");
            byte[] data = json.getBytes(StandardCharsets.UTF_8);
            conn.setFixedLengthStreamingMode(data.length);
            try (OutputStream os = conn.getOutputStream()) { os.write(data); }
            return read(conn);
        } catch (Exception e) { return "{\"code\":\"CALL_FAILED\",\"message\":\"" + safe(e.getMessage()) + "\"}"; }
        finally { if (conn != null) conn.disconnect(); }
    }
    /** 带令牌的 GET */
    public static String get(String path) {
        String url = BASE + path + (path.contains("?") ? "&" : "?")
                   + "appId=" + enc(APP_ID) + "&appSecret=" + enc(SECRET);
        HttpURLConnection conn = null;
        try {
            conn = (HttpURLConnection) new URL(url).openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(3000); conn.setReadTimeout(3000);
            return read(conn);
        } catch (Exception e) { return "{\"code\":\"CALL_FAILED\",\"message\":\"" + safe(e.getMessage()) + "\"}"; }
        finally { if (conn != null) conn.disconnect(); }
    }
    private static String read(HttpURLConnection conn) throws IOException {
        InputStream in = conn.getResponseCode() < 400 ? conn.getInputStream() : conn.getErrorStream();
        if (in == null) return "";
        try (BufferedReader br = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            StringBuilder sb = new StringBuilder(); String line;
            while ((line = br.readLine()) != null) sb.append(line);
            return sb.toString();
        }
    }
    private static String enc(String s) {
        return URLEncoder.encode(s == null ? "" : s, java.nio.charset.StandardCharsets.UTF_8);
    }
    private static String safe(String s) { return s == null ? "网络错误" : s.replace("\"", " "); }
}
