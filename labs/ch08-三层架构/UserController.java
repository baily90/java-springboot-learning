package com.example.demo;

import org.springframework.web.bind.annotation.*;
import org.springframework.stereotype.Service;
import org.apache.ibatis.annotations.*;
import java.util.List;

// Controller 层
@RestController
public class UserController {
    private final UserService userService;
    public UserController(UserService userService) { this.userService = userService; }
    @GetMapping("/users")
    public List<String> list() { return userService.list(); }
}

// Service 层
@Service
class UserService {
    private final UserMapper userMapper;
    public UserService(UserMapper userMapper) { this.userMapper = userMapper; }
    public List<String> list() { return userMapper.selectAll(); }
}

// Mapper 层（接口，MyBatis 第 12 章细讲）
@Mapper
interface UserMapper {
    @Select("SELECT name FROM user")
    List<String> selectAll();
}
