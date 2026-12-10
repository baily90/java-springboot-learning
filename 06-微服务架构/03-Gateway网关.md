# 第21章：Gateway 网关

## 引言

**场景**：你的电商 App 要调用户、商品、订单、库存几十个服务，App 不可能记住几十个服务地址。怎么办？

## 21.1 网关：统一入口的「前台」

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

## 21.2 网关还能干三件事

1. **统一鉴权**：登录校验放网关，不用每个服务各写一遍。
2. **限流**：某个接口限流，防止被打爆。
3. **日志/监控**：所有请求都过网关，方便统一记录。

## 21.3 路由配置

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

## 灵魂拷问

1. 网关解决什么问题？对照「前台」怎么理解？
2. 前端访问的是网关还是各个服务？
3. 网关还能干哪些事？
4. lb:// 是什么意思？

## 本章小结

- Gateway = 统一入口，按路径路由到各服务。
- 附加能力：统一鉴权、限流、日志。
- predicates 匹配路由，lb:// 负载均衡到注册中心的服务。

## 翻译练习（配合 labs）

labs/ch21-Gateway网关/ 给了路由配置示例。

下一章 → [第 22 章：OpenFeign 服务调用](/06-微服务架构/04-OpenFeign服务调用)
