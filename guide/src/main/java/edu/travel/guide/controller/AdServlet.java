package edu.travel.guide.controller;
import edu.travel.guide.util.HttpApiClient;
import jakarta.servlet.http.*;
import java.io.IOException; import java.nio.charset.StandardCharsets;
/** 广告曝光/点击计费网关：转发到营销平台做幂等计费 */
public class AdServlet extends HttpServlet {
    @Override protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String body = new String(req.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        String result = HttpApiClient.post("/api/ad", body);
        resp.setContentType("application/json;charset=UTF-8");
        resp.getWriter().write(result);
    }
}
