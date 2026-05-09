package com.example.wzaitest.controller;

import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 测试接口控制器
 *
 * @author Administrator
 * @date 2026-03-09
 */
@RestController
@RequestMapping("/api")
public class TestController {

    /**
     * 健康检查接口
     */
    @GetMapping("/health")
    public Map<String, Object> health() {
        Map<String, Object> result = new HashMap<>();
        result.put("status", "success");
        result.put("message", "WZ AI Test Application is running!");
        result.put("timestamp", System.currentTimeMillis());
        return result;
    }

    /**
     * 简单的测试接口 - GET
     */
    @GetMapping("/hello")
    public Map<String, Object> hello(@RequestParam(required = false, defaultValue = "World") String name) {
        Map<String, Object> result = new HashMap<>();
        result.put("status", "success");
        result.put("message", "Hello, " + name + "!");
        result.put("timestamp", System.currentTimeMillis());
        return result;
    }

    /**
     * 测试接口 - POST
     */
    @PostMapping("/echo")
    public Map<String, Object> echo(@RequestBody Map<String, Object> data) {
        Map<String, Object> result = new HashMap<>();
        result.put("status", "success");
        result.put("message", "数据接收成功");
        result.put("data", data);
        result.put("timestamp", System.currentTimeMillis());
        return result;
    }

    /**
     * 登录接口 - 模拟登录验证
     */
    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody Map<String, String> loginData) {
        Map<String, Object> result = new HashMap<>();
        String username = loginData.get("username");
        String password = loginData.get("password");
        String captcha = loginData.get("captcha");

        // 简单验证逻辑（实际项目中应该连接数据库或验证服务）
        if (username == null || password == null || captcha == null) {
            result.put("status", "error");
            result.put("message", "用户名、密码和验证码不能为空");
            result.put("timestamp", System.currentTimeMillis());
            return result;
        }

        // 模拟验证码验证
        if (captcha.length() != 4) {
            result.put("status", "error");
            result.put("message", "验证码格式错误");
            result.put("timestamp", System.currentTimeMillis());
            return result;
        }

        // 模拟用户名密码验证
        if ("admin".equals(username) && "123456".equals(password)) {
            result.put("status", "success");
            result.put("message", "登录成功");
            result.put("token", "mock-token-" + System.currentTimeMillis());
            result.put("username", username);
            result.put("timestamp", System.currentTimeMillis());
        } else {
            result.put("status", "error");
            result.put("message", "用户名或密码错误");
            result.put("timestamp", System.currentTimeMillis());
        }

        return result;
    }

    /**
     * 获取用户信息接口
     */
    @GetMapping("/user/{id}")
    public Map<String, Object> getUser(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        Map<String, Object> user = new HashMap<>();
        user.put("id", id);
        user.put("username", "user_" + id);
        user.put("email", "user" + id + "@example.com");
        user.put("status", "active");

        result.put("status", "success");
        result.put("message", "获取用户信息成功");
        result.put("data", user);
        result.put("timestamp", System.currentTimeMillis());
        return result;
    }

    /**
     * 测试接口集合
     */
    @GetMapping("/endpoints")
    public Map<String, Object> getEndpoints() {
        Map<String, Object> result = new HashMap<>();
        result.put("status", "success");
        result.put("message", "可用接口列表");
        result.put("endpoints", new String[]{
                "GET  /api/health - 健康检查",
                "GET  /api/hello - 问候接口",
                "POST /api/echo - 回显接口",
                "POST /api/login - 登录接口",
                "GET  /api/user/{id} - 获取用户信息",
                "GET  /api/endpoints - 接口列表"
        });
        result.put("timestamp", System.currentTimeMillis());
        return result;
    }
}