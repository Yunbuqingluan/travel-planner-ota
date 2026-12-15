package edu.travel.platform.model;
public class Account {
    private Long id; private String username; private String role; private java.util.Date createdAt;
    private Long memberId; private String displayName; private String openid; private String token; private String siteScope;
    public Long getId(){return id;} public void setId(Long v){id=v;}
    public String getUsername(){return username;} public void setUsername(String v){username=v;}
    public String getRole(){return role;} public void setRole(String v){role=v;}
    public java.util.Date getCreatedAt(){return createdAt;} public void setCreatedAt(java.util.Date v){createdAt=v;}
    public Long getMemberId(){return memberId;} public void setMemberId(Long v){memberId=v;}
    public String getDisplayName(){return displayName;} public void setDisplayName(String v){displayName=v;}
    public String getOpenid(){return openid;} public void setOpenid(String v){openid=v;}
    public String getToken(){return token;} public void setToken(String v){token=v;}
    public String getSiteScope(){return siteScope;} public void setSiteScope(String v){siteScope=v;}
}
