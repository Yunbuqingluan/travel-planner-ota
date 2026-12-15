package edu.travel.guide.controller;
import edu.travel.guide.util.HttpApiClient; import edu.travel.guide.util.IdentityGuard;
import jakarta.servlet.http.*;
import java.io.IOException; import java.net.URLEncoder; import java.util.Map;
/** 推荐网关：游客看公开推荐，登录用户按平台核验后的 openid 做个性化推荐 */
public class RecommendServlet extends HttpServlet {
    @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Map<String,Object> me = IdentityGuard.current(req);
        String openid = me == null ? "" : IdentityGuard.openid(me);
        String result = HttpApiClient.get("/api/profile?action=recommend&openid="
                + URLEncoder.encode(openid, "UTF-8"));
        resp.setContentType("application/json;charset=UTF-8");
        resp.getWriter().write(result);
    }
}
