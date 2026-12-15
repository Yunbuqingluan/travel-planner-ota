package edu.travel.platform.model;
/** 投放活动：资源方分销计划审核通过后自动生成 */
public class Campaign {
    private long id; private long planId; private String promoCode; private long contentId;
    private String site; private String slot; private String status; private String createdAt;
    public long getId(){return id;} public void setId(long v){id=v;}
    public long getPlanId(){return planId;} public void setPlanId(long v){planId=v;}
    public String getPromoCode(){return promoCode;} public void setPromoCode(String v){promoCode=v;}
    public long getContentId(){return contentId;} public void setContentId(long v){contentId=v;}
    public String getSite(){return site;} public void setSite(String v){site=v;}
    public String getSlot(){return slot;} public void setSlot(String v){slot=v;}
    public String getStatus(){return status;} public void setStatus(String v){status=v;}
    public String getCreatedAt(){return createdAt;} public void setCreatedAt(String v){createdAt=v;}
}
