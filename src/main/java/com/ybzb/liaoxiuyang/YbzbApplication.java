package com.ybzb.liaoxiuyang;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 工会疗休养管理系统 · 第一季
 * 启动类：点左边的绿色 ▶ 或在编辑器里右键 Run 即可，端口 8088（见 resources/application.yml）
 */
@SpringBootApplication
public class YbzbApplication {

    public static void main(String[] args) {
        SpringApplication.run(YbzbApplication.class, args);
        System.out.println("\n>>> 起来11了0-0，0-0： http://localhost:8088/hello");
        System.out.println(">>> H2 控制台： http://localhost:8088/h2-console （JDBC URL: jdbc:h2:mem:yb，用户 sa，密码空）\n");
    }
}
