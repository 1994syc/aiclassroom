package com.qingxue.admin.common;
import java.io.Serializable;
public class R<T> implements Serializable {
    private int code;
    private String msg;
    private T data;
    public R() {}
    public R(int c,String m,T d){this.code=c;this.msg=m;this.data=d;}
    public static <T> R<T> ok(T d){return new R<>(200,"ok",d);}
    public static <T> R<T> fail(int c,String m){return new R<>(c,m,null);}
    public int getCode(){return code;} public String getMsg(){return msg;} public T getData(){return data;}
}
