package com.ybzb.liaoxiuyang.common;

/**
 * 业务异常：只带一个 ErrCode，不关心 HTTP 状态、也不拼返回体。
 * 业务里这么用：throw BizException.of(ErrCode.NAME_DUPLICATE);
 * 想覆盖默认提示：throw BizException.of(ErrCode.QUOTA_NOT_ENOUGH, "本批次仅剩 0 个名额");
 * 剩下的交给 GlobalExceptionHandler，业务代码永远不写 try-catch。
 */
public class BizException extends RuntimeException {

    private final ErrCode errCode;

    public BizException(ErrCode errCode) {
        super(errCode.getMsg());
        this.errCode = errCode;
    }

    public BizException(ErrCode errCode, String msg) {
        super(msg);
        this.errCode = errCode;
    }

    public static BizException of(ErrCode errCode) {
        return new BizException(errCode);
    }

    public static BizException of(ErrCode errCode, String msg) {
        return new BizException(errCode, msg);
    }

    public ErrCode getErrCode() { return errCode; }
}
