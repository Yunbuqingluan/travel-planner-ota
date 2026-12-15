package edu.travel.ota.model;
public class Product {
    private Long id; private String title; private String type; private String city;
    private java.math.BigDecimal price; private Integer stock; private String status;
    private Long supplierId; private String coverUrl; private String departDate; private String specs;
    private String refundRule; private String includeDesc; private java.util.Date createdAt;
    // FLIGHT 专属：出发/到达城市、航班号与起降时间
    private String departureCity; private String arrivalCity; private String flightNo;
    private String departTime; private String arriveTime;
    public Long getId(){return id;} public void setId(Long v){id=v;}
    public String getTitle(){return title;} public void setTitle(String v){title=v;}
    public String getType(){return type;} public void setType(String v){type=v;}
    public String getCity(){return city;} public void setCity(String v){city=v;}
    public java.math.BigDecimal getPrice(){return price;} public void setPrice(java.math.BigDecimal v){price=v;}
    public Integer getStock(){return stock;} public void setStock(Integer v){stock=v;}
    public String getStatus(){return status;} public void setStatus(String v){status=v;}
    public Long getSupplierId(){return supplierId;} public void setSupplierId(Long v){supplierId=v;}
    public String getCoverUrl(){return coverUrl;} public void setCoverUrl(String v){coverUrl=v;}
    public String getDepartDate(){return departDate;} public void setDepartDate(String v){departDate=v;}
    public String getSpecs(){return specs;} public void setSpecs(String v){specs=v;}
    public String getRefundRule(){return refundRule;} public void setRefundRule(String v){refundRule=v;}
    public String getIncludeDesc(){return includeDesc;} public void setIncludeDesc(String v){includeDesc=v;}
    public java.util.Date getCreatedAt(){return createdAt;} public void setCreatedAt(java.util.Date v){createdAt=v;}
    public String getDepartureCity(){return departureCity;} public void setDepartureCity(String v){departureCity=v;}
    public String getArrivalCity(){return arrivalCity;} public void setArrivalCity(String v){arrivalCity=v;}
    public String getFlightNo(){return flightNo;} public void setFlightNo(String v){flightNo=v;}
    public String getDepartTime(){return departTime;} public void setDepartTime(String v){departTime=v;}
    public String getArriveTime(){return arriveTime;} public void setArriveTime(String v){arriveTime=v;}
}
