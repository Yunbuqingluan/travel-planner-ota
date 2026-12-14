package edu.travel.platform.controller;
import edu.travel.platform.service.*; import edu.travel.platform.service.impl.*;
import edu.travel.platform.util.JsonUtil; import edu.travel.platform.util.AdminGuard;
import jakarta.servlet.http.*; import java.io.IOException; import java.nio.charset.StandardCharsets; import java.util.*;
public class AdServlet extends HttpServlet {
    private final DataService service = new DataServiceImpl();
    @Override protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String body = new String(req.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        Map<String,Object> m = JsonUtil.parseObject(body);
        String openid = m.get("openid") == null ? "" : String.valueOf(m.get("openid"));
        long contentId = m.get("contentId") == null ? 0 : Long.parseLong(String.valueOf(m.get("contentId")));
        String eventType = m.get("eventType") == null ? "" : String.valueOf(m.get("eventType"));
        boolean billed = service.adBill(openid, contentId, eventType);
        Map<String,Object> data = new LinkedHashMap<>();
        data.put("billed", billed); data.put("contentId", contentId); data.put("openid", openid);
        resp.setContentType("application/json;charset=UTF-8");
        resp.getWriter().write(JsonUtil.toJson("SUCCESS", data, billed ? "本次曝光/点击已计费" : "重复曝光/点击，未重复计费"));
    }
    @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if(!AdminGuard.isAdmin(req)){ AdminGuard.deny(resp); return; }
        resp.setContentType("application/json;charset=UTF-8");
        resp.getWriter().write(JsonUtil.toJson("SUCCESS", service.stats(), "ok"));
    }
}
