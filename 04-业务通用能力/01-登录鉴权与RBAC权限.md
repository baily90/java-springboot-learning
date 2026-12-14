# 第14章：登录鉴权与 RBAC 权限

> 每个业务系统都要「登录 + 权限」。这一节给用户系统加 JWT 登录鉴权，并讲清 RBAC 权限模型。

## 场景引入

用户系统现在谁都能访问接口。真实系统必须：

- 登录后才能访问（鉴权）
- 不同用户看到不同功能（权限）
- 比如「管理员能删用户，普通用户只能看」

这一节解决「你是谁」（鉴权）和「你能干什么」（权限）两件事。

## 核心概念

### JWT 是什么

**JWT（JSON Web Token）= 一段签名的字符串**，登录后发给前端，之后每次请求带上它证明「我是谁」。

```
登录流程：
1. 前端 POST /login 提交账号密码
2. 后端验证通过 → 生成 JWT token 返回
3. 前端存 token，之后每次请求 header 带上
4. 后端拦截器解析 token → 拿到 userId
```

### RBAC 权限模型

**RBAC（Role-Based Access Control）= 用户-角色-权限**，业务系统权限的事实标准：

```
user（用户）──< user_role >── role（角色）──< role_permission >── permission（权限）
              用户有哪些角色                角色有哪些权限
```

判断逻辑：某用户能不能做某操作 → 查他的角色 → 查角色有没有这个权限。

## 前置准备：加依赖

pom.xml 加 JWT 库（jjwt）：

```xml
<dependency>
    <groupId>io.jsonwebtoken</groupId>
    <artifactId>jjwt-api</artifactId>
    <version>0.12.6</version>
</dependency>
<dependency>
    <groupId>io.jsonwebtoken</groupId>
    <artifactId>jjwt-impl</artifactId>
    <version>0.12.6</version>
    <scope>runtime</scope>
</dependency>
<dependency>
    <groupId>io.jsonwebtoken</groupId>
    <artifactId>jjwt-jackson</artifactId>
    <version>0.12.6</version>
    <scope>runtime</scope>
</dependency>
```

## 手把手实操

### 第 1 步：写 JwtUtil 工具类

```java
package com.example.usermanage.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

public class JwtUtil {

    // 密钥（生产环境要放配置里，且要足够长）
    private static final String SECRET = "your-secret-key-please-change-me-1234567890";
    private static final long EXPIRE_MS = 3600_000;   // 1 小时

    private static SecretKey key() {
        return Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8));
    }

    // 生成 token
    public static String generate(Long userId) {
        return Jwts.builder()
            .subject(String.valueOf(userId))
            .expiration(new Date(System.currentTimeMillis() + EXPIRE_MS))
            .signWith(key())
            .compact();
    }

    // 解析 token，返回 userId（无效返回 null）
    public static Long parse(String token) {
        try {
            Claims claims = Jwts.parser()
                .verifyWith(key())
                .build()
                .parseSignedClaims(token)
                .getPayload();
            return Long.parseLong(claims.getSubject());
        } catch (Exception e) {
            return null;   // token 无效或过期
        }
    }
}
```

### 第 2 步：写登录接口

```java
@RestController
public class AuthController {

    private final UserService userService;
    public AuthController(UserService userService) { this.userService = userService; }

    @PostMapping("/login")
    public Result<String> login(@RequestBody LoginRequest req) {
        // 1. 验证账号密码（真实项目要查库比对，且密码要加密存储）
        User user = userService.findByUsername(req.getUsername());
        if (user == null || !user.getPassword().equals(req.getPassword())) {
            return Result.error(401, "账号或密码错误");
        }
        // 2. 生成 token
        String token = JwtUtil.generate(user.getId());
        return Result.ok(token);
    }
}
```

### 第 3 步：写拦截器校验 token

```java
package com.example.usermanage.interceptor;

import com.example.usermanage.util.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.servlet.HandlerInterceptor;

public class AuthInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String token = request.getHeader("Authorization");   // 从 header 拿 token
        Long userId = JwtUtil.parse(token);
        if (userId == null) {
            response.setStatus(401);   // 未登录，拦截
            return false;
        }
        // 把 userId 放进请求上下文，后续接口用
        request.setAttribute("userId", userId);
        return true;
    }
}
```

注册拦截器：

```java
@Configuration
public class WebConfig implements WebMvcConfigurer {
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new AuthInterceptor())
            .addPathPatterns("/**")
            .excludePathPatterns("/login");  // 登录接口放行
    }
}
```

### 第 4 步：接口里拿当前用户

拦截器把 userId 放进了 request，接口里可以取出来：

```java
@GetMapping("/me")
public Result<Long> me(HttpServletRequest request) {
    Long userId = (Long) request.getAttribute("userId");
    return Result.ok(userId);
}
```

## 深入原理

### RBAC 五张表

```sql
-- 用户表
CREATE TABLE user (id BIGINT PRIMARY KEY AUTO_INCREMENT, username VARCHAR(50), password VARCHAR(100), ...);

-- 角色表
CREATE TABLE role (id BIGINT PRIMARY KEY AUTO_INCREMENT, name VARCHAR(50), code VARCHAR(50));

-- 权限表
CREATE TABLE permission (id BIGINT PRIMARY KEY AUTO_INCREMENT, name VARCHAR(50), code VARCHAR(50));

-- 用户-角色关联表
CREATE TABLE user_role (user_id BIGINT, role_id BIGINT);

-- 角色-权限关联表
CREATE TABLE role_permission (role_id BIGINT, permission_id BIGINT);
```

判断「某用户能否删用户」：查他的角色 → 查角色有没有 user:delete 权限。

### 密码不能明文存储

登录里比对密码，真实项目绝不能存明文。要用 BCrypt 加盐哈希：

```java
// 存：注册时把密码哈希后存储
// 查：登录时用 BCrypt 比对
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
String hashed = encoder.encode("明文密码");          // 存这个
boolean match = encoder.matches("明文密码", hashed);  // 登录时比对
```

（需要引入 spring-security-crypto 依赖）

### 前端权限 vs 后端鉴权

- 前端隐藏按钮/菜单 → 只是体验，可被绕过
- 后端每个接口鉴权 → 真正的安全边界

所以「前端做体验，后端做强制鉴权」，缺一不可。

## 常见坑与报错

### 坑 1：token 过期后接口全 401

token 有有效期，过期要重新登录。实际项目用「短期 access token + 刷新 token」机制，避免频繁登录。

### 坑 2：token 放 query 参数泄露

token 应该放 Authorization 头，别放 URL（URL 会进日志、历史记录）。

### 坑 3：拦截器放行了登录，但忘了放行健康检查等接口

登录、健康检查、静态资源这些要 excludePathPatterns 放行，否则全被拦。

### 坑 4：JWT 密钥太短或写死在代码

密钥要足够长（HS256 要求至少 32 字节），且放配置里，别硬编码。

## 灵魂拷问

1. JWT 解决什么问题？登录流程是怎样的？
2. token 每次请求放在哪？为什么不能放 URL？
3. RBAC 的核心是哪几张表？
4. 密码为什么不能明文存？BCrypt 干嘛的？
5. 前端权限和后端鉴权的关系？哪个是安全边界？

## 本章小结

- JWT：登录发 token，后续请求带 token，拦截器校验。
- RBAC：用户-角色-权限，五张表 + 两张关联表。
- 密码用 BCrypt 加盐哈希，不存明文。
- 前端权限是体验，后端鉴权是安全边界。

## 练习（配合 labs）

跑 labs/ch14-登录鉴权与RBAC权限/，看 JWT + 拦截器代码。

练习：给用户系统加「注销」接口（客户端删 token 即可，服务端无状态）。

下一章 → [第 15 章：分页搜索与 Excel](/04-业务通用能力/02-分页搜索与Excel导入导出)
