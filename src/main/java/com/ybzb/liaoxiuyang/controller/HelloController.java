package com.ybzb.liaoxiuyang.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * W1 的验收物：一个能访问的接口。
 * 浏览器打开 http://localhost:8088/hello 看到 pong，说明 骨架 → 端口 → Web 这条链通了。
 * W2 开始会换成统一的 R<T> 返回格式和真实业务接口，这个类可以直接删。
 */
@RestController
public class HelloController {

    @GetMapping("/hello")
    public String hello() {
        return "pong";
    }
}
