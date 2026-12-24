package com.ybzb.liaoxiuyang.controller;

import com.ybzb.liaoxiuyang.common.BizException;
import com.ybzb.liaoxiuyang.common.ErrCode;
import com.ybzb.liaoxiuyang.common.R;
import jakarta.validation.constraints.Min;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * T0-3 的效果演示：每个地址对应一种返回形态，浏览器直接打开就能看。
 * 这一版是"看得见"的样板，W3 写真实接口时照着这个形状来；确认完可以删。
 */
@Validated
@RestController
@RequestMapping("/api/demo")
public class DemoController {

    /** 成功 + 简单 data */
    @GetMapping("/ok")
    public R<String> ok() {
        return R.ok("pong");
    }

    /** 成功 + 对象 data */
    @GetMapping("/data")
    public R<Map<String, Object>> data() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("planName", "2026年度职工疗休养计划");
        m.put("totalQuota", 20);
        m.put("usedQuota", 0);
        return R.ok(m);
    }

    /** 业务异常：自定义提示覆盖默认提示 */
    @GetMapping("/biz")
    public R<Object> biz() {
        throw BizException.of(ErrCode.QUOTA_NOT_ENOUGH, "本批次仅剩 0 个名额，无法添加");
    }

    /** 业务异常：用枚举默认提示 */
    @GetMapping("/notfound")
    public R<Object> notfound() {
        throw BizException.of(ErrCode.NOT_FOUND);
    }

    /** 参数校验失败：返回字段级错误 [{field, message}] */
    @GetMapping("/validate")
    public R<String> validate(@RequestParam @Min(value = 18, message = "年龄必须大于等于18") int age) {
        return R.ok("age=" + age);
    }

    /** 参数类型不对：?age=abc */
    @GetMapping("/type")
    public R<String> type(@RequestParam int age) {
        return R.ok("age=" + age);
    }

    /** 没预料到的异常：兜底给人话，不泄漏堆栈 */
    @GetMapping("/boom")
    public R<Object> boom() {
        int x = 1 / 0;
        return R.ok(x);
    }
}
