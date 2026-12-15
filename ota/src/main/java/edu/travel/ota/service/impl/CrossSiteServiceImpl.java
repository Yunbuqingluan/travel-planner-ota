package edu.travel.ota.service.impl;
import edu.travel.ota.model.Order;
import edu.travel.ota.model.Product;
import edu.travel.ota.service.CrossSiteService;
import edu.travel.ota.util.HttpApiClient;

/** 跨站协同实现：所有调用都带 appId/appSecret 令牌，失败不影响本地预订主流程 */
public class CrossSiteServiceImpl implements CrossSiteService {
    @Override
    public void reportBuy(String openid, Product product) {
        String dest = product != null ? product.getCity() : "";
        long refId = product != null && product.getId() != null ? product.getId() : 0;
        String body = "{\"openid\":\"" + esc(openid) + "\",\"site\":\"ota\","
                    + "\"eventType\":\"BUY\",\"destination\":\"" + esc(dest) + "\","
                    + "\"refId\":" + refId + "}";
        HttpApiClient.post("/api/track", body);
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
