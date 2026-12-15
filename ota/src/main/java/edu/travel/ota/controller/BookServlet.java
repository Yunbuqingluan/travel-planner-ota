package edu.travel.ota.controller;
import edu.travel.ota.dto.*; import edu.travel.ota.service.*; import edu.travel.ota.service.impl.*;
import edu.travel.ota.util.IdentityGuard; import edu.travel.ota.util.JsonUtil;
import jakarta.servlet.http.*; import java.io.IOException; import java.nio.charset.StandardCharsets; import java.util.Map;
public class BookServlet extends HttpServlet {
    private final ProductService service = new ProductServiceImpl();
    @Override protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Map<String,Object> me = IdentityGuard.current(req);
        if (me == null) { IdentityGuard.deny(resp, "NOT_LOGIN", "请先登录后再预订"); return; }
        String openid = IdentityGuard.openid(me);
        String body = new String(req.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        Map<String,Object> m = JsonUtil.parseObject(body);
        long pid = m.get("productId") == null ? 0 : Long.parseLong(String.valueOf(m.get("productId")));
        int qty = m.get("qty") == null ? 1 : Integer.parseInt(String.valueOf(m.get("qty")));
        String promo = m.get("promoCode") == null ? "" : String.valueOf(m.get("promoCode"));
        String departDate = m.get("departDate") == null ? "" : String.valueOf(m.get("departDate"));
        String specs = m.get("specs") == null ? "" : String.valueOf(m.get("specs"));
        BookingResult br = service.book(openid, pid, qty, promo, departDate, specs);
        R r = "SUCCESS".equals(br.getCode()) ? R.ok(br.getMessage(), br.getOrder()) : R.fail(br.getCode(), br.getMessage());
        resp.getWriter().write(JsonUtil.toJson(r));
    }
}
