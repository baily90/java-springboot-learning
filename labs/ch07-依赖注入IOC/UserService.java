package com.example.demo;

import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class UserService {
    public List<String> list() {
        return List.of("牛马", "旺财");
    }
}
