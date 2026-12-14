package com.example.usermanage.controller;

import com.example.usermanage.common.Result;
import com.example.usermanage.dto.LoginRequest;
import com.example.usermanage.entity.User;
import com.example.usermanage.service.UserService;
import com.example.usermanage.util.JwtUtil;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/login")
    public Result<String> login(@RequestBody LoginRequest req) {
        User user = userService.findByUsername(req.getUsername());
        if (user == null || !user.getPassword().equals(req.getPassword())) {
            return Result.error(401, "账号或密码错误");
        }
        return Result.ok(JwtUtil.generate(user.getId()));
    }
}