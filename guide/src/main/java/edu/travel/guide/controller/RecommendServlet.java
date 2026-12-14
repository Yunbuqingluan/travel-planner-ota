package edu.travel.guide.controller;
import edu.travel.guide.util.HttpApiClient;
import jakarta.servlet.http.*;
import java.io.IOException; import java.nio.charset.StandardCharsets;
import java.net.URLEncoder;
/** 推荐网关：从营销平台获取基于画像的跨站推荐内容 */
public class RecommendServlet extends HttpServlet {
    @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String openid = req.getParameter("openid");
        if (openid == null) openid = "";
        String result = HttpApiClient.get("/api/profile?action=recommend&openid="
                + URLEncoder.encode(openid, "UTF-8"));
        resp.setContentType("application/json;charset=UTF-8");
        resp.getWriter().write(result);
    }
}
