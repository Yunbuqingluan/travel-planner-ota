package edu.travel.guide.controller;
import edu.travel.guide.util.HttpApiClient; import edu.travel.guide.util.IdentityGuard; import edu.travel.guide.util.JsonUtil;
import jakarta.servlet.http.*;
import java.io.IOException; import java.nio.charset.StandardCharsets; import java.util.Map;
/** 行为上报网关：游客浏览不入库；登录用户由本站核验身份后转发 */
public class TrackServlet extends HttpServlet {
    @Override protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        Map<String,Object> me = IdentityGuard.current(req);
        if (me == null) { resp.getWriter().write("{\"code\":\"SUCCESS\",\"message\":\"游客浏览未记录\",\"data\":{\"skipped\":true}}"); return; }
        String body = new String(req.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        Map<String,Object> m = JsonUtil.parseObject(body);
        m.put("openid", IdentityGuard.openid(me));
        String result = HttpApiClient.post("/api/track", JsonUtil.toJson(m));
        resp.getWriter().write(result);
    }
}
