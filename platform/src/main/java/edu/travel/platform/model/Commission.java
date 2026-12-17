package edu.travel.platform.model;
import java.math.BigDecimal;
public class Commission {
    private long id; private Long memberId; private String orderNo; private String openid;
    private BigDecimal baseAmount; private BigDecimal rate; private BigDecimal amount; private String createdAt;
    private Long planId; private String promoCode;
    private Long productId; private String settleStatus; private String voucherNo; private String settledAt;
    public long getId(){return id;} public void setId(long v){id=v;}
    public Long getMemberId(){return memberId;} public void setMemberId(Long v){memberId=v;}
    public String getOrderNo(){return orderNo;} public void setOrderNo(String v){orderNo=v;}
    public String getOpenid(){return openid;} public void setOpenid(String v){openid=v;}
    public BigDecimal getBaseAmount(){return baseAmount;} public void setBaseAmount(BigDecimal v){baseAmount=v;}
    public BigDecimal getRate(){return rate;} public void setRate(BigDecimal v){rate=v;}
    public BigDecimal getAmount(){return amount;} public void setAmount(BigDecimal v){amount=v;}
    public String getCreatedAt(){return createdAt;} public void setCreatedAt(String v){createdAt=v;}
    public Long getPlanId(){return planId;} public void setPlanId(Long v){planId=v;}
    public String getPromoCode(){return promoCode;} public void setPromoCode(String v){promoCode=v;}
    public Long getProductId(){return productId;} public void setProductId(Long v){productId=v;}
    public String getSettleStatus(){return settleStatus;} public void setSettleStatus(String v){settleStatus=v;}
    public String getVoucherNo(){return voucherNo;} public void setVoucherNo(String v){voucherNo=v;}
    public String getSettledAt(){return settledAt;} public void setSettledAt(String v){settledAt=v;}
}
