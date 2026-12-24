package com.ybzb.liaoxiuyang.common;

/**
 * 统一返回体：所有接口都返回 {code, msg, data}。
 * HTTP 状态码恒为 200，前端只看 code 判断成败（对应看板 T1-4）。
 * 第一版故意不用 Lombok，getter 全写出来，方便一行行对照；后面写 entity 时再用 @Data。
 */
public class R<T> {

    /** 0 = 成功，其余见 ErrCode */
    private int code;
    /** 给人看的话，不返回堆栈、不返回英文异常名 */
    private String msg;
    /** 成功时的业务数据；失败时放字段级错误列表或 null */
    private T data;

    private R() {}

    private R(int code, String msg, T data) {
        this.code = code;
        this.msg = msg;
        this.data = data;
    }

    public static <T> R<T> ok() {
        return new R<>(0, "ok", null);
    }

    public static <T> R<T> ok(T data) {
        return new R<>(0, "ok", data);
    }

    public static <T> R<T> fail(ErrCode ec) {
        return new R<>(ec.getCode(), ec.getMsg(), null);
    }

    public static <T> R<T> fail(ErrCode ec, String msg) {
        return new R<>(ec.getCode(), msg, null);
    }

    /** 失败且带附加数据，例如字段级错误 [{field, message}] */
    public static <T> R<T> fail(ErrCode ec, String msg, T data) {
        return new R<>(ec.getCode(), msg, data);
    }

    public int getCode() { return code; }
    public String getMsg() { return msg; }
    public T getData() { return data; }
}
