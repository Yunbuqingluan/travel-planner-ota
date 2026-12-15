package edu.travel.platform.model;
public class RecommendContent {
    private long id; private String title; private String destination; private String site;
    private long refId; private int enabled; private String promoCode;
    public long getId(){return id;} public void setId(long v){id=v;}
    public String getTitle(){return title;} public void setTitle(String v){title=v;}
    public String getDestination(){return destination;} public void setDestination(String v){destination=v;}
    public String getSite(){return site;} public void setSite(String v){site=v;}
    public long getRefId(){return refId;} public void setRefId(long v){refId=v;}
    public int getEnabled(){return enabled;} public void setEnabled(int v){enabled=v;}
    public String getPromoCode(){return promoCode;} public void setPromoCode(String v){promoCode=v;}
}
