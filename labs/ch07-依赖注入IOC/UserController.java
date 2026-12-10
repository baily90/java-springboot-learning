package com.example.demo;

import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
public class UserController {
    private final UserService userService;

    // 构造器注入：Spring 会自动把 UserService 塞进来
    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/users")
    public List<String> list() {
        return userService.list();
    }
}
