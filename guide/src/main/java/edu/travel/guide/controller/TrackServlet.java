package edu.travel.guide.controller;
import edu.travel.guide.util.HttpApiClient;
import jakarta.servlet.http.*;
import java.io.IOException; import java.nio.charset.StandardCharsets;
/** 行为上报网关：前端只调本站，本站服务端携带令牌转发到营销平台 */
public class TrackServlet extends HttpServlet {
    @Override protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String body = new String(req.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        String result = HttpApiClient.post("/api/track", body);
        resp.setContentType("application/json;charset=UTF-8");
        resp.getWriter().write(result);
    }
}
