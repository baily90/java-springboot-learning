# 第21章：Gateway 网关

> **场景**：你的电商 App 要调用户、商品、订单、库存几十个服务，App 不可能记住几十个服务地址。怎么办？答案是网关。

## 场景引入

微服务拆开后，第二个问题：**前端怎么访问几十个服务**。让 App 记几十个服务地址不现实，而且每个服务的鉴权、限流都要重复写。网关就是「统一入口」。

## 核心概念

### 网关：统一入口的「前台」

Gateway 就是整个系统的**唯一入口**，像一个前台：

```
App / 前端
   ↓ 只访问一个地址 gateway.example.com
Gateway 网关
   ├── /user/**   → 路由到 user-service
   ├── /goods/**  → 路由到 goods-service
   └── /order/**  → 路由到 order-service
```

前端只认网关，网关按 URL 路径把请求转发到对应服务。

### 网关还能干三件事

1. **统一鉴权**：登录校验放网关，不用每个服务各写一遍。
2. **限流**：某个接口限流，防止被打爆。
3. **日志/监控**：所有请求都过网关，方便统一记录。

## 手把手实操

### 第 1 步：加依赖

```xml
<dependency>
    <groupId>org.springframework.cloud</groupId>
    <artifactId>spring-cloud-starter-gateway</artifactId>
</dependency>
```

### 第 2 步：路由配置

```yaml
spring:
  cloud:
    gateway:
      routes:
        - id: order-route
          uri: lb://order-service        # lb = 负载均衡，从 Nacos 找服务
          predicates:
            - Path=/order/**             # /order 开头的转发到订单服务
        - id: user-route
          uri: lb://user-service
          predicates:
            - Path=/user/**
```

`predicates` 是路由规则（按路径匹配），`uri` 是目标服务（lb:// 表示从注册中心负载均衡）。

## 深入原理

### 请求经过网关的完整链路

```
前端 → Gateway → 匹配路由（Path）→ 从 Nacos 找目标服务 → 负载均衡选实例 → 转发
```

### predicates 和 filters

- **predicates**（断言）：决定「这个请求走哪条路由」，按路径、请求头、参数等匹配。
- **filters**（过滤器）：对请求/响应做处理，如加请求头、重写路径、限流。

```yaml
routes:
  - id: order-route
    uri: lb://order-service
    predicates:
      - Path=/order/**
    filters:
      - StripPrefix=1        # 去掉 /order 前缀再转发
```

## 常见坑与报错

### 坑 1：路由匹配不上，返回 404

predicates 的 Path 写错，或服务没注册到 Nacos。确认路径匹配规则和服务名。

### 坑 2：转发后路径多了前缀

网关转发时路径原样带过去，目标服务可能不认识 /order 前缀。用 StripPrefix 过滤器去掉前缀。

### 坑 3：网关超时

下游服务慢，网关默认超时短。调整 gateway 的超时配置。

### 坑 4：跨域问题

前后端分离有跨域，网关统一配 CORS，别每个服务各配。

## 灵魂拷问

1. 网关解决什么问题？对照「前台」怎么理解？
2. 前端访问的是网关还是各个服务？
3. 网关还能干哪些事？
4. lb:// 是什么意思？
5. predicates 和 filters 的区别？

## 本章小结

- Gateway = 统一入口，按路径路由到各服务。
- 附加能力：统一鉴权、限流、日志。
- predicates 匹配路由，lb:// 负载均衡到注册中心的服务。
- filters 对请求/响应做处理（如 StripPrefix）。

## 练习

配一个网关，把 /user 和 /order 分别路由到两个服务，验证转发。

下一章 → [第 22 章：OpenFeign 服务调用](/06-微服务架构/04-OpenFeign服务调用)
