package edu.travel.ota.service.impl;
import edu.travel.ota.dao.TrackOutboxDao;
import edu.travel.ota.model.Order;
import edu.travel.ota.model.Product;
import edu.travel.ota.service.CrossSiteService;
import edu.travel.ota.util.HttpApiClient;
import java.util.Map;

/** 跨站协同：所有调用带 appId/appSecret；行为上报走本地 outbox，失败可补偿重试，不阻塞下单 */
public class CrossSiteServiceImpl implements CrossSiteService {
    private final TrackOutboxDao outbox = new TrackOutboxDao();
    @Override
    public void reportBuy(String openid, Product product) {
        // 先补偿历史失败的上报（每次最多 3 条，避免阻塞主流程）
        retryPending();
        String dest = product != null ? product.getCity() : "";
        long refId = product != null && product.getId() != null ? product.getId() : 0;
        String body = "{\"openid\":\"" + esc(openid) + "\",\"site\":\"ota\","
                    + "\"eventType\":\"BUY\",\"destination\":\"" + esc(dest) + "\","
                    + "\"refId\":" + refId + "}";
        long id = outbox.enqueue(body);
        if (id == 0) { HttpApiClient.post("/api/track", body); return; }
        boolean ok = send(body);
        outbox.mark(id, ok, ok ? null : "首次上报失败");
        if (!ok) outbox.bump(id);
    }
    /** 补偿重试：最多 3 次，成功后标记 SENT */
    private void retryPending() {
        for (Map.Entry<Long,String> e : pendingPayloads()) {
            boolean ok = send(e.getValue());
            if (ok) outbox.mark(e.getKey(), true, null);
            else outbox.bump(e.getKey());
        }
    }
    private java.util.List<Map.Entry<Long,String>> pendingPayloads() {
        java.util.List<Map.Entry<Long,String>> out = new java.util.ArrayList<>();
        for (Map<String,Object> m : outbox.pending(3))
            out.add(new java.util.AbstractMap.SimpleEntry<>((Long)m.get("id"), String.valueOf(m.get("payload"))));
        return out;
    }
    /** 解析平台返回：code=SUCCESS 视为成功 */
    private boolean send(String body) {
        String r = HttpApiClient.post("/api/track", body);
        return r != null && r.contains("\"code\":\"SUCCESS\"");
    }
    @Override
    public void settleCommission(String openid, Order order, Product product, String promoCode) {
        long memberId = product != null && product.getSupplierId() != null ? product.getSupplierId() : 0;
        String body = "{\"orderNo\":\"OTA-" + order.getId() + "\","
                    + "\"openid\":\"" + esc(openid) + "\","
                    + "\"memberId\":" + memberId + ","
                    + "\"baseAmount\":" + order.getAmount() + ","
                    + "\"rate\":10,"
                    + "\"promoCode\":\"" + esc(promoCode) + "\"}";
        HttpApiClient.post("/api/commission", body);
    }
    private String esc(String s) {
        return s == null ? "" : s.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
