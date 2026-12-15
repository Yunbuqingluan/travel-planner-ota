package edu.travel.guide.model;
public class Content {
    private Long id; private String title; private String summary; private String body;
    private String videoUrl; private String destination; private String coverUrl;
    private Long authorId; private String authorName; private String duration; private Integer viewCount;
    private String status; private java.util.Date createdAt;
    public Long getId(){return id;} public void setId(Long v){id=v;}
    public String getTitle(){return title;} public void setTitle(String v){title=v;}
    public String getSummary(){return summary;} public void setSummary(String v){summary=v;}
    public String getBody(){return body;} public void setBody(String v){body=v;}
    public String getVideoUrl(){return videoUrl;} public void setVideoUrl(String v){videoUrl=v;}
    public String getDestination(){return destination;} public void setDestination(String v){destination=v;}
    public String getCoverUrl(){return coverUrl;} public void setCoverUrl(String v){coverUrl=v;}
    public Long getAuthorId(){return authorId;} public void setAuthorId(Long v){authorId=v;}
    public String getStatus(){return status;} public void setStatus(String v){status=v;}
    public String getAuthorName(){return authorName;} public void setAuthorName(String v){authorName=v;}
    public String getDuration(){return duration;} public void setDuration(String v){duration=v;}
    public Integer getViewCount(){return viewCount;} public void setViewCount(Integer v){viewCount=v;}
    public java.util.Date getCreatedAt(){return createdAt;} public void setCreatedAt(java.util.Date v){createdAt=v;}
}
