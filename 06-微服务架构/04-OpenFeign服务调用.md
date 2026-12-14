# 第22章：OpenFeign 服务调用

> **场景**：用户下单时，订单服务要调「用户服务查收货地址」、调「商品服务查价格」。服务拆开了，但互相还得调用。怎么调？答案是 OpenFeign。

## 场景引入

微服务拆开后，第三个问题：**服务之间怎么调用**。订单服务要拿用户信息、商品信息，不能直接注入（那是同一个 JVM 里的），得跨网络调。

## 核心概念

### OpenFeign：像调本地方法一样调远程服务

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

## 手把手实操

### 第 1 步：加依赖

```xml
<dependency>
    <groupId>org.springframework.cloud</groupId>
    <artifactId>spring-cloud-starter-openfeign</artifactId>
</dependency>
```

### 第 2 步：启动类开启 Feign

```java
@SpringBootApplication
@EnableFeignClients     // 开启 Feign
public class OrderApplication { ... }
```

### 第 3 步：定义客户端 + 使用

上面 UserClient 就是客户端。定义好 @FeignClient 接口，直接注入使用。

## 深入原理：完整调用流程

```
订单服务调 userClient.getUser(1)
   → Feign 问 Nacos：user-service 在哪？
   → 拿到地址，发 HTTP GET /users/1
   → 拿到 JSON，反序列化成 User 对象返回
```

没有 Feign，你得手写：查注册中心 → 拼 URL → 发 HTTP → 解析 JSON。Feign 把这些全封装了。

### Feign 的负载均衡

Feign 默认集成了负载均衡（lb:// 或直接服务名），从 Nacos 拉取多个实例，自动选一个调用。

## 常见坑与报错

### 坑 1：@FeignClient 的 name 写错

name 必须和 Nacos 里注册的服务名一致，否则找不到服务。

### 坑 2：Feign 调用超时

默认超时短，下游慢就超时。配置 feign 的超时时间：

```yaml
feign:
  client:
    config:
      default:
        connectTimeout: 5000
        readTimeout: 5000
```

### 坑 3：Feign 传递 header（如 token）

Feign 默认不传 header。要传 token 等，配 RequestInterceptor 拦截器。

### 坑 4：Feign 接口方法签名和提供方不一致

@GetMapping 的路径、参数要和提供方 Controller 完全对上，否则 404。

## 灵魂拷问

1. @FeignClient 的 name 填什么？
2. Feign 帮你自动做了哪几件事？
3. 对照前端，Feign 像什么？
4. 服务地址从哪来？
5. Feign 调用超时怎么配？

## 本章小结

- OpenFeign 声明式服务调用：定义接口，自动发 HTTP。
- @FeignClient(name=服务名) + 方法上标 @GetMapping。
- 地址由 Nacos 提供，负载均衡自动完成。
- 注意超时配置和 header 传递。

## 练习

写一个订单服务，用 Feign 调用用户服务的接口，验证跨服务调用。

下一章 → [第 23 章：Sentinel 限流熔断](/06-微服务架构/05-Sentinel限流熔断)
