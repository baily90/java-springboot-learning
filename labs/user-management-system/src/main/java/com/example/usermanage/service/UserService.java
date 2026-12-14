package com.example.usermanage.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.usermanage.entity.User;
import com.example.usermanage.mapper.UserMapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.Duration;
import java.util.List;

@Service
public class UserService {

    private final UserMapper userMapper;
    private final StringRedisTemplate redis;
    private final ObjectMapper objectMapper;

    public UserService(UserMapper userMapper, StringRedisTemplate redis, ObjectMapper objectMapper) {
        this.userMapper = userMapper;
        this.redis = redis;
        this.objectMapper = objectMapper;
    }

    public List<User> listUsers() {
        return userMapper.selectList(null);
    }

    public Page<User> pageUsers(int page, int size, String name) {
        Page<User> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(name), User::getName, name)
                .orderByDesc(User::getId);
        return userMapper.selectPage(pageParam, wrapper);
    }

    public User getUser(Long id) {
        String cacheKey = "user:" + id;
        String json = redis.opsForValue().get(cacheKey);
        if (json != null) {
            try {
                return objectMapper.readValue(json, User.class);
            } catch (Exception ignored) {
            }
        }
        User user = userMapper.selectById(id);
        if (user != null) {
            try {
                redis.opsForValue().set(cacheKey, objectMapper.writeValueAsString(user), Duration.ofMinutes(10));
            } catch (Exception ignored) {
            }
        }
        return user;
    }

    public User findByUsername(String username) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, username);
        return userMapper.selectOne(wrapper);
    }

    public void createUser(User user) {
        userMapper.insert(user);
    }

    public void updateUser(User user) {
        userMapper.updateById(user);
    }

    public void deleteUser(Long id) {
        userMapper.deleteById(id);
    }

    public int batchSave(List<User> users) {
        int count = 0;
        for (User user : users) {
            userMapper.insert(user);
            count++;
        }
        return count;
    }
}