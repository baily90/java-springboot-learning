package com.example.demo;

import com.baomidou.mybatisplus.annotation.*;
import org.apache.ibatis.annotations.Mapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import java.util.List;

// Entity：映射 user 表
@TableName("user")
class User {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private Integer age;
}

// Mapper：继承 BaseMapper，自动有 CRUD
@Mapper
interface UserMapper extends BaseMapper<User> {}

// 用法
class Demo {
    UserMapper userMapper;
    void run() {
        User u = userMapper.selectById(1L);
        List<User> list = userMapper.selectList(
            new LambdaQueryWrapper<User>().eq(User::getName, "牛马"));
        userMapper.insert(u);
    }
}
