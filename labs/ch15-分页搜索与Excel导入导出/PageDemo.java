package com.example.demo;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import java.util.List;

class PageDemo {
    UserMapper userMapper;

    // 分页 + 搜索
    Page<User> search(int pageNo, String name, Integer age) {
        LambdaQueryWrapper<User> w = new LambdaQueryWrapper<>();
        w.like(name != null, User::getName, name)
         .eq(age != null, User::getAge, age);
        Page<User> p = new Page<>(pageNo, 10);
        return userMapper.selectPage(p, w);
    }
}

class User { Long id; String name; Integer age; }
interface UserMapper { Page<User> selectPage(Page<User> p, LambdaQueryWrapper<User> w); }
