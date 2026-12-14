package edu.travel.platform.model;
public class BehaviorLog {
    private long id; private String openid; private String site; private String eventType;
    private String destination; private long refId; private String createdAt;
    public long getId(){return id;} public void setId(long v){id=v;}
    public String getOpenid(){return openid;} public void setOpenid(String v){openid=v;}
    public String getSite(){return site;} public void setSite(String v){site=v;}
    public String getEventType(){return eventType;} public void setEventType(String v){eventType=v;}
    public String getDestination(){return destination;} public void setDestination(String v){destination=v;}
    public long getRefId(){return refId;} public void setRefId(long v){refId=v;}
    public String getCreatedAt(){return createdAt;} public void setCreatedAt(String v){createdAt=v;}
}
