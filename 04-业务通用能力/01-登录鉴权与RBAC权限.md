# 第14章：登录鉴权与 RBAC 权限

## 引言

每个业务系统都要「登录 + 权限」。你在 NestJS 里见过 Guard + Passport，这章是它的 Java 版。

## 14.1 登录鉴权：JWT 是什么

JWT（JSON Web Token）= 一段签名的字符串，登录后发给前端，之后每次请求带上它证明「我是谁」。

```
登录流程：
1. 前端 POST /login 提交账号密码
2. 后端验证通过 → 生成 JWT token 返回
3. 前端存 token，之后每次请求 header 带上
4. 后端拦截器解析 token → 拿到 userId
```

对照 NestJS：Passport + JwtStrategy 干的是一样的事，只是 Spring 这边用**拦截器（HandlerInterceptor）**或 **Spring Security / Sa-Token**。

```java
// 登录接口
@PostMapping("/login")
public Result<String> login(@RequestBody LoginRequest req) {
    // 1. 验证账号密码（查库比对）
    // 2. 生成 token
    String token = jwtUtil.generate(req.getUserId());
    return Result.ok(token);
}
```

## 14.2 拦截器校验 token

```java
public class AuthInterceptor implements HandlerInterceptor {
    @Override
    public boolean preHandle(HttpServletRequest req, HttpServletResponse resp, Object handler) {
        String token = req.getHeader("Authorization");   // 从 header 拿 token
        if (token == null || !jwtUtil.verify(token)) {
            // 未登录，拦截
            return false;
        }
        // 解析出 userId，放进上下文，后续接口用
        return true;
    }
}
```

对照 NestJS 的 Guard：`CanActivate` 里校验 token，一样的意思。

## 14.3 RBAC 权限：用户-角色-权限

RBAC 是业务系统权限的事实标准，三张核心表 + 两张关联表：

```
user ──< user_role >── role ──< role_permission >── permission
      （用户有哪些角色）       （角色有哪些权限）
```

判断逻辑：某个用户能不能做某操作 → 查他的角色 → 查角色有没有这个权限。

```java
// 权限校验注解（自定义，配合 AOP 或拦截器）
@RequirePermission("user:delete")
@DeleteMapping("/users/{id}")
public Result<Void> delete(@PathVariable Long id) { ... }
```

## 灵魂拷问

1. JWT 解决什么问题？登录流程是怎样的？
2. token 每次请求放在哪？
3. RBAC 的核心是哪几张表？
4. 拦截器对照 NestJS 的什么？

## 本章小结

- JWT：登录发 token，后续请求带 token，拦截器校验。
- RBAC：用户-角色-权限三张表 + 两张关联表。
- 鉴权 = 拦截器/Guard 校验，权限 = 查角色权限。

## 翻译练习（配合 labs）

labs/ch14-登录鉴权与RBAC权限/ 给了 JWT + 拦截器骨架。

下一章 → [第 15 章：分页搜索与 Excel](/04-业务通用能力/02-分页搜索与Excel导入导出)
