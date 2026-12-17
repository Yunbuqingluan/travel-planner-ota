package edu.travel.platform.service.impl;
import edu.travel.platform.dao.DataDao;
import edu.travel.platform.model.*;
import edu.travel.platform.service.DataService;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.*;
public class DataServiceImpl implements DataService {
    private final DataDao dao = new DataDao();
    public void report(String openid,String site,String eventType,String destination,long refId){
        try { dao.report(openid,site,eventType,destination,refId); }
        catch (SQLException e) { throw new RuntimeException(e); }
    }
    public UserProfile profile(String openid){ return dao.profile(openid); }
    public List<RecommendContent> recommend(String openid){ return dao.recommend(openid); }
    public boolean adBill(String openid,long contentId,String eventType){ return dao.adBill(openid,contentId,eventType); }
    public boolean adBill(String openid,long contentId,String eventType,String promoCode){ return dao.adBill(openid,contentId,eventType,promoCode); }
    public boolean settle(String orderNo,String openid,Long memberId,BigDecimal base,BigDecimal rate){
        return dao.settle(orderNo,openid,memberId,base,rate);
    }
    public boolean settle(String orderNo,String openid,Long memberId,BigDecimal base,BigDecimal rate,Long planId,String promoCode){
        return dao.settle(orderNo,openid,memberId,base,rate,planId,promoCode);
    }
    public List<Commission> commissions(){ return dao.commissions(); }
    public List<Commission> commissions(Long memberId){ return dao.commissions(memberId); }
    public List<Commission> commissions(Long memberId, Long planId, Long productId, String settleStatus,
                                        int dateFrom, int page, int size){
        return dao.commissions(memberId,planId,productId,settleStatus,dateFrom,page,size);
    }
    public long commissionCount(Long memberId, Long planId, Long productId, String settleStatus, int dateFrom){
        return dao.commissionCount(memberId,planId,productId,settleStatus,dateFrom);
    }
    public int markSettled(String ids, String voucherPrefix){ return dao.markSettled(ids,voucherPrefix); }
    public Map<String,Object> stats(){ return dao.stats(); }
}
