package edu.travel.platform.service;
import edu.travel.platform.model.*;
import java.math.BigDecimal;
import java.util.*;
public interface DataService {
    void report(String openid, String site, String eventType, String destination, long refId);
    UserProfile profile(String openid);
    List<RecommendContent> recommend(String openid);
    boolean adBill(String openid, long contentId, String eventType);
    boolean adBill(String openid, long contentId, String eventType, String promoCode);
    boolean settle(String orderNo, String openid, Long memberId, BigDecimal base, BigDecimal rate);
    boolean settle(String orderNo, String openid, Long memberId, BigDecimal base, BigDecimal rate,
                   Long planId, String promoCode);
    List<Commission> commissions();
    List<Commission> commissions(Long memberId);
    List<Commission> commissions(Long memberId, Long planId, Long productId, String settleStatus,
                                 int dateFrom, int page, int size);
    long commissionCount(Long memberId, Long planId, Long productId, String settleStatus, int dateFrom);
    int markSettled(String ids, String voucherPrefix);
    Map<String,Object> stats();
}
