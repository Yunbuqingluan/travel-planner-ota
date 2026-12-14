package edu.travel.platform.model;
public class AdEvent {
    private long id; private String openid; private long contentId; private String eventType;
    private int billed; private double unitPrice; private String createdAt;
    public long getId(){return id;} public void setId(long v){id=v;}
    public String getOpenid(){return openid;} public void setOpenid(String v){openid=v;}
    public long getContentId(){return contentId;} public void setContentId(long v){contentId=v;}
    public String getEventType(){return eventType;} public void setEventType(String v){eventType=v;}
    public int getBilled(){return billed;} public void setBilled(int v){billed=v;}
    public double getUnitPrice(){return unitPrice;} public void setUnitPrice(double v){unitPrice=v;}
    public String getCreatedAt(){return createdAt;} public void setCreatedAt(String v){createdAt=v;}
}
