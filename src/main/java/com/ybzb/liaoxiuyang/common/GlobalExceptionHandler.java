package com.ybzb.liaoxiuyang.common;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 全局异常收口（BR-08：错误必须给人话）。
 * 三类来源：主动抛的 BizException / 框架校验失败 / 没预料到的系统异常。
 * 对外统一 HTTP 200 + R，前端只读 code；内部把原始异常写进日志，不外泄堆栈。
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /** 1. 业务异常：ErrCode 原样变成人话 */
    @ExceptionHandler(BizException.class)
    public R<Object> biz(BizException e) {
        return R.fail(e.getErrCode(), e.getMessage());
    }

    /** 2. @Valid 作用在 @RequestBody 上时的失败 */
    @ExceptionHandler({MethodArgumentNotValidException.class, BindException.class})
    public R<Object> bodyValid(Exception e) {
        List<FieldError> errors = (e instanceof MethodArgumentNotValidException m)
                ? m.getBindingResult().getFieldErrors()
                : ((BindException) e).getBindingResult().getFieldErrors();
        List<Map<String, String>> fields = new ArrayList<>();
        for (FieldError fe : errors) {
            fields.add(field(fe.getField(), fe.getDefaultMessage()));
        }
        return R.<Object>fail(ErrCode.PARAM_ERROR, "参数错误", fields);
    }

    /** 3. Spring 6.1 起，controller 方法参数上的 @Min/@NotBlank 抛这个 */
    @ExceptionHandler(HandlerMethodValidationException.class)
    public R<Object> methodValid(HandlerMethodValidationException e) {
        List<Map<String, String>> fields = new ArrayList<>();
        e.getAllValidationResults().forEach(r -> {
            String param = shortName(r.getMethodParameter().getParameterName());
            r.getResolvableErrors().forEach(err -> fields.add(field(param, err.getDefaultMessage())));
        });
        return R.<Object>fail(ErrCode.PARAM_ERROR, "参数错误", fields);
    }

    /** 4. 非 controller 场景的 @Validated（service 层校验）抛这个 */
    @ExceptionHandler(ConstraintViolationException.class)
    public R<Object> constraint(ConstraintViolationException e) {
        List<Map<String, String>> fields = new ArrayList<>();
        for (ConstraintViolation<?> v : e.getConstraintViolations()) {
            // 类上加了 @Validated 时走这里，path 形如 "validate.age"，前端只需要参数名
            fields.add(field(shortName(v.getPropertyPath().toString()), v.getMessage()));
        }
        return R.<Object>fail(ErrCode.PARAM_ERROR, "参数错误", fields);
    }

    /** 5. 参数类型不对（?age=abc）、请求体读不出来 */
    @ExceptionHandler({MethodArgumentTypeMismatchException.class, HttpMessageNotReadableException.class})
    public R<Object> badParam(Exception e) {
        return R.fail(ErrCode.PARAM_ERROR, "参数格式不对，请检查后重试");
    }

    /** 6. 地址写错：Spring 6.1 会去静态资源里找，找不到抛这个，别让它掉进"系统开小差" */
    @ExceptionHandler(NoResourceFoundException.class)
    public R<Object> noResource(NoResourceFoundException e) {
        return R.fail(ErrCode.NOT_FOUND, "接口不存在：" + e.getResourcePath());
    }

    /** 7. 兜底：只给人话，原始异常留在服务端日志里 */
    @ExceptionHandler(Exception.class)
    public R<Object> unknown(Exception e) {
        log.error("未处理异常", e);
        return R.fail(ErrCode.SYSTEM_ERROR);
    }

    /** 校验框架给的是 "类.方法.参数" 或 "方法.参数"，前端只要最后一段 */
    private String shortName(String path) {
        if (path == null) return "";
        return path.contains(".") ? path.substring(path.lastIndexOf('.') + 1) : path;
    }

    private Map<String, String> field(String name, String message) {
        Map<String, String> m = new LinkedHashMap<>();
        m.put("field", name);
        m.put("message", message);
        return m;
    }
}
