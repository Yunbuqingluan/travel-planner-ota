package edu.travel.guide.controller;
import edu.travel.guide.util.HttpApiClient; import edu.travel.guide.util.IdentityGuard; import edu.travel.guide.util.JsonUtil;
import jakarta.servlet.http.*;
import java.io.IOException; import java.nio.charset.StandardCharsets; import java.util.Map;
/** 行为上报网关：登录用户用核验 openid；游客用 anon_ 前缀匿名 ID 上报（P0-B 跨站画像） */
public class TrackServlet extends HttpServlet {
    @Override protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        Map<String,Object> me = IdentityGuard.current(req);
        String body = new String(req.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        Map<String,Object> m = JsonUtil.parseObject(body);
        if (me == null) {
            String anon = m.get("anonId") == null ? "" : String.valueOf(m.get("anonId"));
            if (!anon.matches("anon_[A-Za-z0-9_]{6,40}")) {
                resp.getWriter().write("{\"code\":\"SUCCESS\",\"message\":\"游客身份无效，未记录\",\"data\":{\"skipped\":true}}"); return;
            }
            m.put("openid", anon);
        } else {
            m.put("openid", IdentityGuard.openid(me));
        }
        String result = HttpApiClient.post("/api/track", JsonUtil.toJson(m));
        resp.getWriter().write(result);
    }
}
