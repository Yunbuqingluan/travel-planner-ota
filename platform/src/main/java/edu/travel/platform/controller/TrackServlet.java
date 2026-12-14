package edu.travel.platform.controller;
import edu.travel.platform.service.*; import edu.travel.platform.service.impl.*;
import edu.travel.platform.util.*; import edu.travel.platform.util.JsonUtil;
import jakarta.servlet.http.*; import java.io.IOException; import java.nio.charset.StandardCharsets; import java.util.Map;
/** 行为上报：仅接受已鉴权站点的服务端调用 */
public class TrackServlet extends HttpServlet {
    private final DataService service = new DataServiceImpl();
    @Override protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String appId = param(req, "appId"), secret = param(req, "appSecret");
        if (!SignUtil.check(appId, secret)) { out(resp, "{\"code\":\"UNAUTHORIZED\",\"message\":\"appId/appSecret 校验失败\",\"data\":null}"); return; }
        String body = new String(req.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        Map<String,Object> m = JsonUtil.parseObject(body);
        String openid = str(m.get("openid")), site = str(m.get("site")), eventType = str(m.get("eventType"));
        String destination = str(m.get("destination"));
        long refId = m.get("refId") == null ? 0 : Long.parseLong(String.valueOf(m.get("refId")));
        if (openid.isEmpty() || eventType.isEmpty()) { out(resp, "{\"code\":\"INVALID_PARAM\",\"message\":\"openid/eventType 必填\",\"data\":null}"); return; }
        service.report(openid, site, eventType, destination, refId);
        out(resp, "{\"code\":\"SUCCESS\",\"message\":\"行为已上报\",\"data\":null}");
    }
    private String str(Object o){ return o == null ? "" : String.valueOf(o); }
    private String param(HttpServletRequest r, String k){ String v = r.getParameter(k); return v == null ? "" : v; }
    private void out(HttpServletResponse r, String s) throws IOException {
        r.setContentType("application/json;charset=UTF-8"); r.getWriter().write(s);
    }
}
