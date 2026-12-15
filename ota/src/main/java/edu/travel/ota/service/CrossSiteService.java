package edu.travel.ota.service;
import edu.travel.ota.model.Order;
import edu.travel.ota.model.Product;

/** 跨站协同：预订成功后向营销平台上报购买行为并结算分销佣金 */
public interface CrossSiteService {
    /** 上报购买行为（BUY），驱动用户画像 */
    void reportBuy(String openid, Product product);
    /** 结算佣金：base=订单金额，rate=10%，memberId=供应商；M4 携带推广码用于分销归因 */
    void settleCommission(String openid, Order order, Product product, String promoCode);
}
