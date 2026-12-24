package com.ybzb.liaoxiuyang.common;

/**
 * 错误码集中地：业务代码里不写字面量数字，一律 ErrCode.XXX。
 * 看板 T0-3 要求先定 6 个，这里多一个 SYSTEM_ERROR 作为兜底（任何漏网异常都归它）。
 * 后续 T1/T2 遇到新错误，只在这个枚举里加，不散落到各处。
 */
public enum ErrCode {

    PARAM_ERROR(40001, "参数错误"),
    NOT_FOUND(40401, "数据不存在"),
    STATUS_NOT_ALLOWED(40901, "当前状态不允许此操作"),
    NAME_DUPLICATE(40902, "名称已存在"),
    QUOTA_NOT_ENOUGH(40903, "名额不足"),
    NO_PERMISSION(40301, "无权限"),
    SYSTEM_ERROR(50000, "系统开小差了，请稍后重试");

    private final int code;
    private final String msg;

    ErrCode(int code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    public int getCode() { return code; }
    public String getMsg() { return msg; }
}
