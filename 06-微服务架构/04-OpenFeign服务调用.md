# 第22章：OpenFeign 服务调用

## 引言

**场景**：用户下单时，订单服务要调「用户服务查收货地址」、调「商品服务查价格」。服务拆开了，但互相还得调用。怎么调？

## 22.1 OpenFeign：像调本地方法一样调远程服务

OpenFeign 是「声明式」服务调用：你定义一个接口，标注目标服务和方法，Feign 自动帮你发 HTTP 请求。

```java
// 声明一个「用户服务客户端」
@FeignClient(name = "user-service")   // 目标服务名（从 Nacos 找到地址）
public interface UserClient {

    @GetMapping("/users/{id}")
    User getUser(@PathVariable("id") Long id);
}
```

使用它，就像调本地方法：

```java
@Autowired
private UserClient userClient;

public Order createOrder(Long userId) {
    User user = userClient.getUser(userId);   // 实际发了 HTTP 到 user-service
    // ...
}
```

> 心智模型：OpenFeign = 一个「自动发 HTTP 的接口」。你写接口方法签名，它帮你完成「找地址（Nacos）→ 发请求 → 序列化 → 返回」。对照前端的 axios 封装，但它是「接口级别」的声明式调用。

## 22.2 完整流程

```
订单服务调 userClient.getUser(1)
   → Feign 问 Nacos：user-service 在哪？
   → 拿到地址，发 HTTP GET /users/1
   → 拿到 JSON，反序列化成 User 对象返回
```

## 22.3 对照：不用 Feign 要写什么

没有 Feign，你得手写：查注册中心 → 拼 URL → 发 HTTP → 解析 JSON。Feign 把这些全封装了，你只写接口。

## 灵魂拷问

1. @FeignClient 的 name 填什么？
2. Feign 帮你自动做了哪几件事？
3. 对照前端，Feign 像什么？
4. 服务地址从哪来？

## 本章小结

- OpenFeign 声明式服务调用：定义接口，自动发 HTTP。
- @FeignClient(name=服务名) + 方法上标 @GetMapping。
- 地址由 Nacos 提供，负载均衡自动完成。

## 翻译练习（配合 labs）

labs/ch22-OpenFeign服务调用/ 给了 UserClient 示例。

下一章 → [第 23 章：Sentinel 限流熔断](/06-微服务架构/05-Sentinel限流熔断)
