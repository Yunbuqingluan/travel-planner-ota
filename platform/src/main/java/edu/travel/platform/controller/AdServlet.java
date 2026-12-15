package edu.travel.platform.controller;
import edu.travel.platform.service.*; import edu.travel.platform.service.impl.*;
import edu.travel.platform.util.JsonUtil; import edu.travel.platform.util.RoleGuard; import edu.travel.platform.util.SignUtil;
import jakarta.servlet.http.*; import java.io.IOException; import java.nio.charset.StandardCharsets; import java.util.*;
public class AdServlet extends HttpServlet {
    private final DataService service = new DataServiceImpl();
    @Override protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        // 只接受四站服务端网关转发；浏览器直接构造 openid 调用会被拒绝
        if (!SignUtil.check(req.getParameter("appId"), req.getParameter("appSecret"))) {
            resp.setContentType("application/json;charset=UTF-8");
            resp.getWriter().write("{\"code\":\"UNAUTHORIZED\",\"message\":\"签名校验失败\",\"data\":null}");
            return;
        }
        String body = new String(req.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        Map<String,Object> m = JsonUtil.parseObject(body);
        String openid = m.get("openid") == null ? "" : String.valueOf(m.get("openid"));
        long contentId = m.get("contentId") == null ? 0 : Long.parseLong(String.valueOf(m.get("contentId")));
        String eventType = m.get("eventType") == null ? "" : String.valueOf(m.get("eventType"));
        String promo = m.get("promoCode") == null ? "" : String.valueOf(m.get("promoCode"));
        boolean billed = service.adBill(openid, contentId, eventType, promo);
        Map<String,Object> data = new LinkedHashMap<>();
        data.put("billed", billed); data.put("contentId", contentId); data.put("openid", openid);
        data.put("promoCode", promo);
        resp.setContentType("application/json;charset=UTF-8");
        resp.getWriter().write(JsonUtil.toJson("SUCCESS", data, billed ? "本次曝光/点击已计费" : "重复曝光/点击，未重复计费"));
    }
    /** 数据中台全站统计仅营销方可见 */
    @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if (!RoleGuard.isAdmin(req)) { RoleGuard.deny(resp,"数据中台统计仅营销方可查看"); return; }
        resp.setContentType("application/json;charset=UTF-8");
        resp.getWriter().write(JsonUtil.toJson("SUCCESS", service.stats(), "ok"));
    }
}
