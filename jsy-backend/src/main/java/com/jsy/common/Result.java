package com.jsy.common;

import lombok.Data;

@Data
public class Result<T> {
    private int code;
    private String message;
    private T data;
    private Long total;

    public static <T> Result<T> ok() { return build(200, "操作成功", null); }
    public static <T> Result<T> ok(String msg) { return build(200, msg, null); }
    public static <T> Result<T> ok(T data) { return build(200, "操作成功", data); }
    public static <T> Result<T> ok(String msg, T data) { return build(200, msg, data); }
    public static <T> Result<T> list(T data, long total) {
        Result<T> r = ok(data);
        r.setTotal(total);
        return r;
    }
    public static <T> Result<T> error(String msg) { return build(500, msg, null); }
    public static <T> Result<T> error(int code, String msg) { return build(code, msg, null); }

    private static <T> Result<T> build(int code, String message, T data) {
        Result<T> r = new Result<>();
        r.setCode(code);
        r.setMessage(message);
        r.setData(data);
        return r;
    }
}
