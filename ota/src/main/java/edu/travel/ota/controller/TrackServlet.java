package edu.travel.ota.controller;

import edu.travel.ota.util.HttpApiClient;
import edu.travel.ota.util.IdentityGuard;
import edu.travel.ota.util.JsonUtil;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Map;

/**
 * 行为上报网关：游客搜索不入库；登录用户由本站核验身份后转发营销平台。
 * 与 guide/vlog 的 TrackServlet 保持同一协议，使 OTA 搜索也能进入跨站画像。
 */
public class TrackServlet extends HttpServlet {
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        Map<String, Object> me = IdentityGuard.current(req);
        if (me == null) {
            resp.getWriter().write("{\"code\":\"SUCCESS\",\"message\":\"游客浏览未记录\",\"data\":{\"skipped\":true}}");
            return;
        }
        String body = new String(req.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        Map<String, Object> m = JsonUtil.parseObject(body);
        // openid 只取平台 verify 的结果，不信任请求体
        m.put("openid", IdentityGuard.openid(me));
        String result = HttpApiClient.post("/api/track", JsonUtil.toJson(m));
        resp.getWriter().write(result);
    }
}
