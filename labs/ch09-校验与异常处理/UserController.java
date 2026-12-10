package com.example.demo;

import jakarta.validation.constraints.*;
import org.springframework.web.bind.annotation.*;

// 校验 DTO
class CreateUserRequest {
    @NotBlank(message = "姓名不能为空")
    private String name;
    @Min(value = 0, message = "年龄不能为负")
    private Integer age;
}

// 统一返回
class Result<T> {
    int code; String msg; T data;
}

@RestController
public class UserController {
    @PostMapping("/users")
    public Result<Void> create(@Valid @RequestBody CreateUserRequest req) {
        return null; // 校验通过才到这里
    }
}
