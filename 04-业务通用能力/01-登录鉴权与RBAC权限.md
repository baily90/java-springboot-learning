# 第14章：登录鉴权与 RBAC 权限

## 场景引入

用户的密码你一开始存明文，数据库一泄露，全平台账号裸奔。改成哈希后，又要解决"登录态怎么维持"——每个请求都带账号密码？那接口多了得疯。最后还要解决"谁能干什么"——普通用户能看订单不能删商品，管理员能删商品。

这一章讲三件事：**密码怎么存（哈希）、登录态怎么维持（JWT）、权限怎么控（RBAC）**。

## 核心概念

### 一句话说清它解决什么问题

**鉴权解决"你是谁"（认证）和"你能干什么"（授权）——密码安全存储、登录态维持、角色权限控制。**

### 通俗理解

- 认证 = 门禁刷卡：确认"你是谁"。
- 授权 = 门禁看权限：确认"你能不能进这个房间"。
- 密码哈希 = 存"指纹"不存"密码本身"，泄露了也还原不出。

### 深入原理（机制级）

#### 1. 密码哈希：bcrypt

密码永远存哈希，不存明文：

```java
// 注册：存哈希
String hash = BCrypt.hashpw(password, BCrypt.gensalt());
user.setPassword(hash);

// 登录：比对
boolean ok = BCrypt.checkpw(inputPassword, user.getPassword());
```

关键机制：哈希**单向不可逆**，且 bcrypt 带**盐（salt）**——两个用户密码相同，哈希结果也不同，无法用"彩虹表"批量破解。**存哈希不是"更安全"，是"泄露后损失可控"。**

#### 2. JWT 登录态

JWT 是三段 base64 编码的令牌：

```text
header.payload.signature
```

```java
// 登录成功，签发 JWT
String token = JWT.create()
    .withClaim("userId", user.getId())
    .withClaim("role", user.getRole())
    .withExpiresAt(new Date(System.currentTimeMillis() + 15 * 60 * 1000))  // 15 分钟
    .sign(Algorithm.HMAC256(secret));

// 后续请求带 token，服务端验证
DecodedJWT jwt = JWT.require(Algorithm.HMAC256(secret)).build().verify(token);
```

关键机制：**JWT 无状态**——服务端不存 session，靠签名验证 token 没被篡改、用过期时间判断是否失效。代价是"发出去收不回"（改密码后旧 token 在过期前仍有效）。**payload 是明文的（base64 只是编码不是加密），不能放敏感信息。**

#### 3. 拦截器做鉴权

JWT 验证放在**拦截器**里（Spring MVC 的 HandlerInterceptor），每个请求进来先验证：

```java
public class AuthInterceptor implements HandlerInterceptor {
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String token = request.getHeader("Authorization");
        if (token == null) {
            response.setStatus(401);
            return false;   // 拦截，不放行
        }
        try {
            DecodedJWT jwt = JWT.require(Algorithm.HMAC256(secret)).build().verify(token);
            request.setAttribute("userId", jwt.getClaim("userId").asLong());
            return true;    // 放行
        } catch (Exception e) {
            response.setStatus(401);
            return false;
        }
    }
}
```

关键机制：**拦截器在 Controller 之前执行**，验证通过才放行，验证失败直接返回 401。这就是"登录态维持"落地——每个请求带 token，拦截器统一验证。

#### 4. RBAC 权限模型

RBAC：**用户 → 角色 → 权限**，不直接给用户授权，而是给角色授权。

```text
张三（用户）── 属于 ──> admin（角色）── 拥有 ──> product:delete（权限）
```

```java
// 接口标注需要的角色
@PreAuthorize("hasRole('admin')")   // 或自定义注解 @RequireRole("admin")
@DeleteMapping("/products/{id}")
public Result<Void> delete(@PathVariable Long id) { }
```

关键机制：**角色是权限的"中间层"**——新增用户只需分配角色，不用逐个配权限。权限判断集中在拦截器/注解，业务代码里不写 if。

### 行业最佳实践怎么用

- **密码 bcrypt 哈希**（成本因子 10~12），绝不存明文/可逆加密。
- **JWT 短过期 + 双 token**（access 短 + refresh 长），refresh 轮换。
- **权限判断集中**（注解/拦截器），业务代码零 if。
- **资源归属校验**（只能操作自己的数据）——这是 RBAC 覆盖不到、最容易漏的越权漏洞。

## 概念辨析

| 易混点 | 区别 |
|--------|------|
| **认证 vs 授权** | 认证="你是谁"（先）；授权="你能干什么"（后）。 |
| **哈希 vs 加密** | 哈希单向不可逆（存密码）；加密双向可逆。 |
| **JWT vs Session** | JWT 无状态、可水平扩展但难吊销；Session 有状态、可吊销但难扩展。 |
| **过滤器 vs 拦截器** | 过滤器在 Servlet 层（最外层）；拦截器在 Spring MVC 层（能拿到 handler）。 |

## 灵魂拷问

**Q1：为什么密码不能明文存，也不能用可逆加密？**

因为数据库泄露是"必然会发生"的风险。明文/可逆加密泄露后密码全部可还原；bcrypt 带盐哈希泄露后只能暴力破解，成本高到不可行。**存哈希 = 泄露后损失可控。**

**Q2：JWT 无状态是优点还是缺点？**

都是。优点：服务端不存 session，天然水平扩展；缺点：发出去收不回（改密码后旧 token 仍有效）。**用"短 access + 轮换 refresh"对冲——access 短到泄露影响小，refresh 轮换能及时作废。**

**Q3：为什么"只能看自己的订单"这类规则，RBAC 覆盖不了？**

因为 RBAC 只有"角色"维度，回答"admin 能不能看订单"，回答不了"张三能不能看李四的订单"。**资源归属校验（order.userId == currentUserId）是防越权漏洞的关键，RBAC 覆盖不到。**

**Q4：为什么权限判断要集中（注解/拦截器），不散在业务代码？**

因为散在业务代码里 = 靠人记得，漏一个就是越权漏洞。集中在拦截器/注解，一处定义、处处生效、可审计。**权限是"横切关注点"，必须集中处理。**

## 最佳实践

**DO ✅**

- 密码 bcrypt 哈希；JWT 短 access + 轮换 refresh。
- 权限集中在拦截器/注解；资源归属校验（防越权）。
- 登录接口限流（防暴力破解）。

**DON'T ❌**

- 不要明文/可逆加密存密码。
- 不要往 JWT payload 放敏感信息（明文）。
- 不要只做角色判断，漏掉资源归属。

## 代码实战

登录签发 JWT + 拦截器鉴权 + RBAC：

```java
// 登录
@Service
public class AuthService {
    public String login(String email, String password) {
        User user = userMapper.selectByEmail(email);
        if (user == null || !BCrypt.checkpw(password, user.getPassword())) {
            throw new BusinessException(401, "邮箱或密码错误");
        }
        return JWT.create()
            .withClaim("userId", user.getId())
            .withClaim("role", user.getRole())
            .withExpiresAt(new Date(System.currentTimeMillis() + 15 * 60 * 1000))
            .sign(Algorithm.HMAC256(secret));
    }
}
```

```java
// 资源归属校验（防越权）
public Order getOrder(Long orderId, Long currentUserId) {
    Order order = orderMapper.selectById(orderId);
    if (order == null) throw new BusinessException(404, "订单不存在");
    // 管理员或订单归属者才能看
    if (!"admin".equals(currentUserRole) && !order.getUserId().equals(currentUserId)) {
        throw new BusinessException(403, "无权访问");
    }
    return order;
}
```

## 实操练习

1. 实现注册（bcrypt 哈希）和登录（签发 JWT）。
2. 实现鉴权拦截器 + RBAC 权限。
3. 给"查看订单"加资源归属校验。

**验收标准：**

- [ ] 数据库存的是 bcrypt 哈希，不是明文
- [ ] 带 token 能访问，不带返回 401
- [ ] 普通用户访问别人的订单返回 403（越权被拦）

## 踩坑与排障

**坑：越权漏洞——改 URL 里的 ID 看到别人数据**

- **症状**：用户把 /orders/1 改成 /orders/2，看到别人订单。
- **根因**：只做了"是否登录"，没做"资源是否属于当前用户"。
- **修复**：所有"按 ID 取资源"的接口加资源归属校验。

## 本章小结

- 密码 bcrypt 哈希；JWT 维持登录态（无状态、payload 明文）。
- 鉴权用拦截器；权限用 RBAC（用户→角色→权限）。
- 资源归属校验是防越权的关键，RBAC 覆盖不到。

**它在开发链上的位置**：鉴权是"入口守门"——拦截器在 Controller 前验证身份，RBAC 决定能进哪些接口，资源归属防越权。
