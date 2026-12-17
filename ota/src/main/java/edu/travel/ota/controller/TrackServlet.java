package edu.travel.ota.controller;

import edu.travel.ota.util.HttpApiClient;
import edu.travel.ota.util.IdentityGuard;
import edu.travel.ota.util.JsonUtil;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Map;

/**
 * 行为上报网关：登录用户用平台核验后的 openid；游客用其匿名访客 ID 上报。
 * 四站同源、localStorage 共享 anonVisitId，使"搜三亚机票→看攻略出亚龙湾"对未登录游客也成立。
 * 游客 openid 只接受 anon_ 前缀的匿名 ID，不信任任意 openid，防止冒充登录用户。
 */
public class TrackServlet extends HttpServlet {
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        Map<String, Object> me = IdentityGuard.current(req);
        String body = new String(req.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        Map<String, Object> m = JsonUtil.parseObject(body);
        if (me == null) {
            // P0-B：游客匿名上报——只接受 anon_ 前缀且长度受限的匿名 ID
            String anon = m.get("anonId") == null ? "" : String.valueOf(m.get("anonId"));
            if (!anon.matches("anon_[A-Za-z0-9_]{6,40}")) {
                resp.getWriter().write("{\"code\":\"SUCCESS\",\"message\":\"游客身份无效，未记录\",\"data\":{\"skipped\":true}}");
                return;
            }
            m.put("openid", anon);
        } else {
            // 登录用户：openid 只取平台 verify 的结果，不信任请求体
            m.put("openid", IdentityGuard.openid(me));
        }
        String result = HttpApiClient.post("/api/track", JsonUtil.toJson(m));
        resp.getWriter().write(result);
    }
}
