package edu.travel.platform.dto;
public class Bop {
    private String code; private String message; private Object data;
    public Bop(){} public Bop(String c,String m){this(c,m,null);} public Bop(String c,String m,Object d){code=c;message=m;data=d;}
    public String getCode(){return code;} public void setCode(String v){code=v;}
    public String getMessage(){return message;} public void setMessage(String v){message=v;}
    public Object getData(){return data;} public void setData(Object v){data=v;}
}
