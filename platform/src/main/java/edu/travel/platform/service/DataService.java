package edu.travel.platform.service;
import edu.travel.platform.model.*;
import java.math.BigDecimal;
import java.util.*;
public interface DataService {
    void report(String openid, String site, String eventType, String destination, long refId);
    UserProfile profile(String openid);
    List<RecommendContent> recommend(String openid);
    boolean adBill(String openid, long contentId, String eventType);
    boolean settle(String orderNo, String openid, Long memberId, BigDecimal base, BigDecimal rate);
    List<Commission> commissions();
    Map<String,Object> stats();
}
