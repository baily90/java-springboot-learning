# 第21章：Gateway 网关

## 场景引入

拆成微服务后，前端要调用户、商品、订单、库存、支付几十个服务——难道前端要记住几十个服务地址？而且每个服务都要自己做鉴权、限流、跨域，重复劳动还容易漏。

网关（Gateway）就是**所有请求的统一入口**：前端只调网关，网关负责路由到具体服务，并在入口统一做鉴权、限流、日志。这一章讲清网关的机制。

## 核心概念

### 一句话说清它解决什么问题

**网关解决"几十个服务对外暴露混乱"的问题——统一入口，统一路由、鉴权、限流、跨域。**

### 通俗理解

网关 = 大厦的前台 + 保安 + 门禁：所有访客（请求）从前台进，前台问"你去哪"（路由）、查证件（鉴权）、限制人流（限流），然后放行到对应的楼层（服务）。**访客不需要知道每层楼怎么走，只需要过前台。**

### 深入原理（机制级）

#### 1. 路由：把请求转发到对应服务

```yaml
spring:
  cloud:
    gateway:
      routes:
        - id: product-route
          uri: lb://product-service        # 转发到商品服务（负载均衡）
          predicates:
            - Path=/products/**            # 匹配 /products/** 的请求
        - id: order-route
          uri: lb://order-service
          predicates:
            - Path=/orders/**
```

关键机制：网关根据**路由规则**（predicates 谓词），把匹配的请求转发到对应服务。`lb://product-service` 里的 `lb` 表示**负载均衡**——去 Nacos 查 product-service 的实例，选一个转发。

#### 2. 过滤器：统一处理横切逻辑

网关的 GlobalFilter 做统一鉴权、日志：

```java
@Component
public class AuthFilter implements GlobalFilter {
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String token = exchange.getRequest().getHeaders().getFirst("Authorization");
        if (token == null) {
            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
            return exchange.getResponse().setComplete();
        }
        // 校验 token，解析用户信息，往下传
        return chain.filter(exchange);
    }
}
```

关键机制：**鉴权在网关统一做，而不是每个服务各自做**。这样每个服务假设"进来的请求已鉴权"，不用重复写鉴权逻辑——这也是网关的价值之一：**横切关注点（鉴权、限流、日志）上收到入口**。

#### 3. 网关 vs 服务各自做鉴权

| 方式 | 优点 | 缺点 |
|------|------|------|
| **网关统一鉴权** | 只写一次，服务不用管 | 网关是单点，要保证高可用 |
| **服务各自鉴权** | 无单点 | 重复劳动、容易漏 |

业界主流是**网关做粗粒度鉴权（有没有登录），服务做细粒度鉴权（有没有权限）**。

### 行业最佳实践怎么用

- **前端只调网关，不直接调服务**（服务地址对前端隐藏）。
- **鉴权、限流、跨域、日志在网关统一做**，服务不重复。
- **网关集群部署**（网关是入口，挂了全挂，必须高可用）。
- **网关做粗粒度鉴权，服务做细粒度权限**（分层）。

## 概念辨析

| 易混点 | 区别 |
|--------|------|
| **网关 vs 注册中心** | 网关是"统一入口 + 路由"；注册中心是"服务发现"。网关路由时去注册中心查地址。 |
| **路由 vs 过滤器** | 路由决定"转发到哪"；过滤器在转发前后做处理（鉴权、日志）。 |
| **Gateway vs Nginx** | Gateway 是应用层网关（能做鉴权、限流等业务逻辑）；Nginx 是网络层（转发、静态资源、负载均衡）。 |

## 灵魂拷问

**Q1：为什么前端不能直接调各个服务？**

因为几十个服务地址对前端暴露，前端要记住所有地址；而且鉴权、限流、跨域每个服务要各自做，重复且易漏。**网关把"多个服务"收拢成"一个入口"，横切逻辑集中处理。**

**Q2：网关会不会成为性能瓶颈？**

会有一点（多一跳转发），但网关是异步非阻塞的（基于 WebFlux），吞吐很高，通常不是瓶颈。**真正的瓶颈还是业务服务本身，网关的高可用（集群）比性能更重要。**

**Q3：鉴权到底放网关还是放服务？**

分层：**网关做粗粒度（有没有登录、token 合不合法），服务做细粒度（这个用户有没有权限操作这个资源）**。全放网关会漏（服务间内部调用没鉴权），全放服务会重复。

**Q4：网关挂了会怎样？**

所有对外请求都进不来。所以**网关必须集群部署 + 前面加负载均衡**，单个网关实例挂了，其他实例顶上。

## 最佳实践

**DO ✅**

- 前端只调网关；鉴权、限流、日志在网关统一做。
- 网关集群部署，保证高可用。
- 网关粗粒度鉴权 + 服务细粒度权限。

**DON'T ❌**

- 不要让前端直接调服务。
- 不要网关单机跑生产。
- 不要把所有鉴权都放网关（服务间调用没鉴权）。

## 代码实战

电商网关：路由 + 统一鉴权。

```yaml
spring:
  cloud:
    gateway:
      routes:
        - id: product
          uri: lb://product-service
          predicates: [Path=/products/**]
        - id: order
          uri: lb://order-service
          predicates: [Path=/orders/**]
```

```java
@Component
public class AuthFilter implements GlobalFilter {
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String token = exchange.getRequest().getHeaders().getFirst("Authorization");
        if (token == null) {
            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
            return exchange.getResponse().setComplete();
        }
        return chain.filter(exchange);   // 放行，往下游服务走
    }
}
```

## 实操练习

1. 启动网关，配路由把 /products/** 转发到商品服务。
2. 写一个 GlobalFilter 统一鉴权。

**验收标准：**

- [ ] 前端调网关能访问到商品服务（路由生效）
- [ ] 不带 token 的请求在网关被拦（401），带 token 放行
- [ ] 能说清路由和过滤器的区别

## 踩坑与排障

**坑：请求到网关后 404 / 路由不生效**

- **症状**：调网关某个路径返回 404。
- **根因**：路由的 predicates 没匹配上（路径写错），或目标服务没注册到 Nacos。
- **修复**：核对 Path 匹配规则，确认目标服务在 Nacos 里已注册。

## 本章小结

- 网关是统一入口：路由 + 鉴权 + 限流 + 日志集中处理。
- 前端只调网关；网关做粗粒度鉴权，服务做细粒度权限。
- 网关必须集群部署（挂了全挂）。

**它在开发链上的位置**：网关是微服务的"大门"——所有外部请求的入口，横切逻辑的集中点。
