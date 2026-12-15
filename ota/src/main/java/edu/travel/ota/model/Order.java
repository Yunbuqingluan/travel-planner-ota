package edu.travel.ota.model;
public class Order {
    private Long id; private String openid; private Long productId; private String productTitle;
    private java.math.BigDecimal amount; private Integer qty; private String departDate;
    private String specs; private String status; private java.util.Date bookedAt;
    public Long getId(){return id;} public void setId(Long v){id=v;}
    public String getOpenid(){return openid;} public void setOpenid(String v){openid=v;}
    public Long getProductId(){return productId;} public void setProductId(Long v){productId=v;}
    public String getProductTitle(){return productTitle;} public void setProductTitle(String v){productTitle=v;}
    public java.math.BigDecimal getAmount(){return amount;} public void setAmount(java.math.BigDecimal v){amount=v;}
    public Integer getQty(){return qty;} public void setQty(Integer v){qty=v;}
    public String getDepartDate(){return departDate;} public void setDepartDate(String v){departDate=v;}
    public String getSpecs(){return specs;} public void setSpecs(String v){specs=v;}
    public String getStatus(){return status;} public void setStatus(String v){status=v;}
    public java.util.Date getBookedAt(){return bookedAt;} public void setBookedAt(java.util.Date v){bookedAt=v;}
}
