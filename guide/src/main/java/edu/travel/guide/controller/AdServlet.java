package edu.travel.guide.controller;
import edu.travel.guide.util.HttpApiClient; import edu.travel.guide.util.IdentityGuard; import edu.travel.guide.util.JsonUtil;
import jakarta.servlet.http.*;
import java.io.IOException; import java.nio.charset.StandardCharsets; import java.util.Map;
/** 广告曝光/点击计费网关：只接受已登录用户，openid 由平台令牌核验后写入 */
public class AdServlet extends HttpServlet {
    @Override protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Map<String,Object> me = IdentityGuard.current(req);
        if (me == null) { IdentityGuard.deny(resp, "NOT_LOGIN", "请先登录后再查看推荐详情"); return; }
        String body = new String(req.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        Map<String,Object> m = JsonUtil.parseObject(body);
        m.put("openid", IdentityGuard.openid(me));
        String result = HttpApiClient.post("/api/ad", JsonUtil.toJson(m));
        resp.setContentType("application/json;charset=UTF-8");
        resp.getWriter().write(result);
    }
}
