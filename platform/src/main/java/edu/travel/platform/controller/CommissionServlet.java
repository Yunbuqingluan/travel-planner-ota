package edu.travel.platform.controller;
import edu.travel.platform.service.*; import edu.travel.platform.service.impl.*;
import edu.travel.platform.util.SignUtil; import edu.travel.platform.util.JsonUtil; import edu.travel.platform.util.RoleGuard;
import jakarta.servlet.http.*; import java.io.IOException; import java.math.BigDecimal; import java.nio.charset.StandardCharsets; import java.util.*;
/** 佣金：跨站结算走签名；查询时营销方看全站、资源方只看自己 */
public class CommissionServlet extends HttpServlet {
    private final DataService service = new DataServiceImpl();
    private final CampaignService campaignService = new CampaignServiceImpl();
    @Override protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String action = req.getParameter("action");
        // 营销方标记已结：走登录令牌鉴权，不走签名
        if ("settle".equals(action)) {
            if (!RoleGuard.isAdmin(req)) { RoleGuard.deny(resp,"仅营销方可标记佣金结算"); return; }
            String body = new String(req.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
            Map<String,Object> m = JsonUtil.parseObject(body);
            int n = service.markSettled(s(m.get("ids")), s(m.get("voucherPrefix")));
            Map<String,Object> data = new LinkedHashMap<>(); data.put("updated", n);
            out(resp, JsonUtil.toJson("SUCCESS", data, n>0 ? ("已标记 "+n+" 笔为已结") : "没有可结算的待结佣金"));
            return;
        }
        String appId = req.getParameter("appId"), secret = req.getParameter("appSecret");
        if (!SignUtil.check(appId, secret)) { out(resp, "{\"code\":\"UNAUTHORIZED\",\"message\":\"签名校验失败\",\"data\":null}"); return; }
        String body = new String(req.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        Map<String,Object> m = JsonUtil.parseObject(body);
        String orderNo = s(m.get("orderNo")), openid = s(m.get("openid"));
        Long memberId = m.get("memberId") == null ? null : Long.valueOf(String.valueOf(m.get("memberId")));
        BigDecimal base = new BigDecimal(s(m.get("baseAmount")));
        BigDecimal rate = m.get("rate") == null ? new BigDecimal("10") : new BigDecimal(s(m.get("rate")));
        Long planId = null;
        if (m.get("planId") != null && !"0".equals(String.valueOf(m.get("planId"))))
            planId = Long.valueOf(String.valueOf(m.get("planId")));
        String promo = m.get("promoCode") == null ? "" : String.valueOf(m.get("promoCode"));
        // 跨站只传推广码：服务端反查活动得到计划，避免把内部 planId 暴露给前端
        if (planId == null && !promo.trim().isEmpty()) {
            Map<String,Object> a = campaignService.attribution(promo.trim());
            if (a != null) {
                planId = ((Number) a.get("planId")).longValue();
                // 计划级佣金比例优先，跨站传来的固定值仅作兜底
                if (a.get("rate") != null) rate = new BigDecimal(s(a.get("rate")));
            }
        }
        boolean ok = service.settle(orderNo, openid, memberId, base, rate, planId, promo);
        Map<String,Object> data = new LinkedHashMap<>(); data.put("settled", ok); data.put("orderNo", orderNo);
        data.put("planId", planId); data.put("promoCode", promo);
        out(resp, JsonUtil.toJson("SUCCESS", data, ok ? "佣金已结算并归因到分销计划" : "该订单已结算（幂等跳过）"));
    }
    @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if (!RoleGuard.inBackstage(req)) { RoleGuard.deny(resp,"佣金明细仅资源方与营销方可查看"); return; }
        Long mid = RoleGuard.isAdmin(req) ? null : RoleGuard.memberId(req);
        if (mid == null && RoleGuard.isSupplier(req)) mid = -1L;
        Long planId = parseLong(req.getParameter("planId")), productId = parseLong(req.getParameter("productId"));
        String status = req.getParameter("status");
        int days = parseInt(req.getParameter("days")), page = parseInt(req.getParameter("page")), size = parseInt(req.getParameter("size"));
        List<?> list = service.commissions(mid,planId,productId,status,days,page,size);
        long total = service.commissionCount(mid,planId,productId,status,days);
        Map<String,Object> data = new LinkedHashMap<>();
        data.put("list", list); data.put("total", total);
        data.put("page", page<=0?1:page); data.put("size", size<=0?20:Math.min(size,100));
        out(resp, JsonUtil.toJson("SUCCESS", data, "ok"));
    }
    private Long parseLong(String v){ if(v==null||v.trim().isEmpty())return null; try{return Long.valueOf(v.trim());}catch(Exception e){return null;} }
    private int parseInt(String v){ if(v==null||v.trim().isEmpty())return 0; try{return Integer.parseInt(v.trim());}catch(Exception e){return 0;} }
    private String s(Object o){ return o == null ? "0" : String.valueOf(o); }
    private void out(HttpServletResponse r, String x) throws IOException { r.setContentType("application/json;charset=UTF-8"); r.getWriter().write(x); }
}
