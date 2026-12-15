package edu.travel.ota.controller;
import edu.travel.ota.dto.R; import edu.travel.ota.service.*; import edu.travel.ota.service.impl.*;
import edu.travel.ota.util.IdentityGuard; import edu.travel.ota.util.JsonUtil;
import jakarta.servlet.http.*; import java.io.IOException; import java.util.Map;
public class OrderServlet extends HttpServlet {
    private final ProductService service = new ProductServiceImpl();
    @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Map<String,Object> me = IdentityGuard.current(req);
        if (me == null) { IdentityGuard.deny(resp, "NOT_LOGIN", "请先登录查看订单"); return; }
        resp.getWriter().write(JsonUtil.toJson(R.ok(service.orders(IdentityGuard.openid(me)))));
    }
    @Override protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Map<String,Object> me = IdentityGuard.current(req);
        if (me == null) { IdentityGuard.deny(resp, "NOT_LOGIN", "请先登录后再取消订单"); return; }
        String openid = IdentityGuard.openid(me);
        String body = new String(req.getInputStream().readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
        Map<String,Object> m = JsonUtil.parseObject(body);
        long id = m.get("orderId")==null ? 0 : Long.parseLong(String.valueOf(m.get("orderId")));
        boolean ok = service.cancelOrder(id, openid);
        R r = ok ? R.ok("订单已取消，库存已恢复", null) : R.fail("CANCEL_FAILED", "取消失败或订单不存在");
        resp.getWriter().write(JsonUtil.toJson(r));
    }
}
