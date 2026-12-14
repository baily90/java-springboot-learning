package com.example.usermanage.interceptor;

import com.example.usermanage.util.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.servlet.HandlerInterceptor;

public class AuthInterceptor implements HandlerInterceptor {
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String token = request.getHeader("Authorization");
        Long userId = JwtUtil.parse(token);
        if (userId == null) {
            response.setStatus(401);
            return false;
        }
        request.setAttribute("userId", userId);
        return true;
    }
}