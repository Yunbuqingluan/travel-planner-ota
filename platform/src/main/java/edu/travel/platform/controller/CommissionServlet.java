package edu.travel.platform.controller;
import edu.travel.platform.service.*; import edu.travel.platform.service.impl.*;
import edu.travel.platform.util.SignUtil; import edu.travel.platform.util.JsonUtil; import edu.travel.platform.util.AdminGuard;
import jakarta.servlet.http.*; import java.io.IOException; import java.math.BigDecimal; import java.nio.charset.StandardCharsets; import java.util.*;
public class CommissionServlet extends HttpServlet {
    private final DataService service = new DataServiceImpl();
    @Override protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String appId = req.getParameter("appId"), secret = req.getParameter("appSecret");
        if (!SignUtil.check(appId, secret)) { out(resp, "{\"code\":\"UNAUTHORIZED\",\"message\":\"签名校验失败\",\"data\":null}"); return; }
        String body = new String(req.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        Map<String,Object> m = JsonUtil.parseObject(body);
        String orderNo = s(m.get("orderNo")), openid = s(m.get("openid"));
        Long memberId = m.get("memberId") == null ? null : Long.valueOf(String.valueOf(m.get("memberId")));
        BigDecimal base = new BigDecimal(s(m.get("baseAmount")));
        BigDecimal rate = m.get("rate") == null ? new BigDecimal("10") : new BigDecimal(s(m.get("rate")));
        boolean ok = service.settle(orderNo, openid, memberId, base, rate);
        Map<String,Object> data = new LinkedHashMap<>(); data.put("settled", ok); data.put("orderNo", orderNo);
        out(resp, JsonUtil.toJson("SUCCESS", data, ok ? "佣金已结算" : "该订单已结算（幂等跳过）"));
    }
    @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if(!AdminGuard.isAdmin(req)){ AdminGuard.deny(resp); return; }
        out(resp, JsonUtil.toJson("SUCCESS", service.commissions(), "ok"));
    }
    private String s(Object o){ return o == null ? "0" : String.valueOf(o); }
    private void out(HttpServletResponse r, String x) throws IOException { r.setContentType("application/json;charset=UTF-8"); r.getWriter().write(x); }
}
