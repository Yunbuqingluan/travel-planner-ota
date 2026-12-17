package edu.travel.guide.controller;
import edu.travel.guide.util.HttpApiClient; import edu.travel.guide.util.IdentityGuard; import edu.travel.guide.util.JsonUtil;
import jakarta.servlet.http.*;
import java.io.IOException; import java.nio.charset.StandardCharsets; import java.util.Map;
/** 广告曝光/点击计费网关：只接受已登录用户，openid 由平台令牌核验后写入 */
public class AdServlet extends HttpServlet {
    @Override protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String body = new String(req.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        Map<String,Object> m = JsonUtil.parseObject(body);
        Map<String,Object> me = IdentityGuard.current(req);
        String eventType = m.get("eventType") == null ? "" : String.valueOf(m.get("eventType"));
        // P2：曝光(IMPRESSION)允许游客匿名计费，避免媒体站真实展示量漏计；点击仍需登录防刷
        if (me == null && !"IMPRESSION".equalsIgnoreCase(eventType)) {
            IdentityGuard.deny(resp, "NOT_LOGIN", "请先登录后再查看推荐详情"); return;
        }
        if (me != null) m.put("openid", IdentityGuard.openid(me));
        else {
            String anon = m.get("anonId") == null ? "" : String.valueOf(m.get("anonId"));
            if (!anon.matches("anon_[A-Za-z0-9_]{6,40}")) { m.put("openid", ""); }
            else m.put("openid", anon);
        }
        String result = HttpApiClient.post("/api/ad", JsonUtil.toJson(m));
        resp.setContentType("application/json;charset=UTF-8");
        resp.getWriter().write(result);
    }
}
