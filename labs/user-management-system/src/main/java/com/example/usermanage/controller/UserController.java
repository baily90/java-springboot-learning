package com.example.usermanage.controller;

import com.alibaba.excel.EasyExcel;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.usermanage.annotation.Log;
import com.example.usermanage.common.Result;
import com.example.usermanage.dto.CreateUserRequest;
import com.example.usermanage.entity.User;
import com.example.usermanage.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/users")
    public Result<List<User>> listUsers() {
        return Result.ok(userService.listUsers());
    }

    @GetMapping("/users/page")
    public Result<Page<User>> pageUsers(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String name) {
        return Result.ok(userService.pageUsers(page, size, name));
    }

    @GetMapping("/users/{id}")
    public Result<User> getUser(@PathVariable Long id) {
        return Result.ok(userService.getUser(id));
    }

    @PostMapping("/users")
    public Result<Void> createUser(@Valid @RequestBody CreateUserRequest req) {
        User user = new User();
        user.setUsername(req.getUsername());
        user.setPassword(req.getPassword());
        user.setName(req.getName());
        user.setAge(req.getAge());
        user.setEmail(req.getEmail());
        userService.createUser(user);
        return Result.ok(null);
    }

    @Log("更新用户")
    @PutMapping("/users/{id}")
    public Result<Void> updateUser(@PathVariable Long id, @RequestBody User user) {
        user.setId(id);
        userService.updateUser(user);
        return Result.ok(null);
    }

    @Log("删除用户")
    @DeleteMapping("/users/{id}")
    public Result<Void> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return Result.ok(null);
    }

    @GetMapping("/users/export")
    public void exportUsers(HttpServletResponse response) throws IOException {
        List<User> users = userService.listUsers();
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        response.setHeader("Content-Disposition", "attachment; filename=users.xlsx");
        EasyExcel.write(response.getOutputStream(), User.class)
                .sheet("用户列表")
                .doWrite(users);
    }

    @PostMapping("/users/import")
    public Result<Integer> importUsers(@RequestParam("file") MultipartFile file) throws IOException {
        List<User> users = EasyExcel.read(file.getInputStream())
                .head(User.class)
                .sheet()
                .doReadSync();
        return Result.ok(userService.batchSave(users));
    }

    @GetMapping("/me")
    public Result<Long> me(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.ok(userId);
    }
}