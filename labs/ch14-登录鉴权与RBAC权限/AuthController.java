package com.example.demo;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.HandlerInterceptor;
import jakarta.servlet.http.*;

// 登录接口
class AuthController {
    @PostMapping("/login")
    public String login(@RequestBody LoginRequest req) {
        // 验证账号密码...，生成 token
        return "jwt-token-xxx";
    }
}

class LoginRequest { String userId; String password; }

// 拦截器校验 token（对照 NestJS Guard）
class AuthInterceptor implements HandlerInterceptor {
    @Override
    public boolean preHandle(HttpServletRequest req, HttpServletResponse resp, Object handler) {
        String token = req.getHeader("Authorization");
        if (token == null) return false;   // 未登录，拦截
        // 解析 token、校验、拿 userId...
        return true;
    }
}
