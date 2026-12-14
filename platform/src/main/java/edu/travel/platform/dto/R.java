package edu.travel.platform.dto;
public class R {
    private String code;
    private String message;
    private Object data;
    public R() {}
    private R(String code, String message, Object data){ this.code=code; this.message=message; this.data=data; }
    public static R ok(Object data){ return new R("SUCCESS","ok",data); }
    public static R ok(String message, Object data){ return new R("SUCCESS",message,data); }
    public static R fail(String code, String message){ return new R(code,message,null); }
    public String getCode(){return code;} public void setCode(String c){code=c;}
    public String getMessage(){return message;} public void setMessage(String m){message=m;}
    public Object getData(){return data;} public void setData(Object d){data=d;}
}
