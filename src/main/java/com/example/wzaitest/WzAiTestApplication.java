package com.example.wzaitest;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * WZ AI Test 主启动类
 *
 * @author Administrator
 * @date 2026-03-09
 */
@SpringBootApplication
public class WzAiTestApplication {

    public static void main(String[] args) {
        SpringApplication.run(WzAiTestApplication.class, args);
        System.out.println("========================================");
        System.out.println("WZ AI Test Application Started Successfully!");
        System.out.println("访问地址: http://localhost:8080");
        System.out.println("========================================");
    }
}