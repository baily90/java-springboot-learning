# 第20章：Nacos 注册与配置中心

## 场景引入

拆成微服务后，订单服务要调商品服务。问题来了：订单服务怎么知道商品服务在哪台机器、哪个端口？如果写死 IP，商品服务一扩容、一重启，IP 变了，订单服务全要改。

Nacos 就是来解决这个的：**服务注册 + 服务发现**，外加**配置中心**（动态改配置不用重启）。这一章讲清注册中心和配置中心的机制。

## 核心概念

### 一句话说清它解决什么问题

**注册中心解决"服务之间怎么互相找到对方"；配置中心解决"配置怎么集中管理、动态刷新"。**

### 通俗理解

- 注册中心 = 公司前台的花名册：每个服务启动时去前台"登记"（我是商品服务，地址 192.168.1.5:8080），调用方去前台"查"（商品服务在哪）。
- 配置中心 = 中央公告栏：配置集中放，改了大家实时看到，不用一个个通知。

### 深入原理（机制级）

#### 1. 服务注册与发现

```text
商品服务启动 ──注册──> Nacos（记录：商品服务 → [192.168.1.5:8080, 192.168.1.6:8080]）
                              ↑
订单服务调商品 ──发现──> 查 Nacos，拿到商品服务所有实例地址，负载均衡选一个
```

关键机制：

1. **注册**：服务启动时把自己的 IP + 端口报给 Nacos。
2. **心跳**：服务每 5 秒发一次心跳，Nacos 超过 15 秒没收到心跳，就认为服务挂了，把它摘除。
3. **发现**：调用方从 Nacos 拉取（或订阅）服务实例列表，负载均衡选一个调用。

#### 2. 为什么不能硬编码 IP

因为微服务是**动态的**：实例会扩缩容、会挂掉重启、IP 会变。硬编码 IP = 每次变化都改代码重新部署。**注册中心让"访问一个逻辑名字"，底层实例怎么变都透明。**

#### 3. 配置中心：动态刷新

```java
@RestController
@RefreshScope   // 配置改了，这个 Bean 自动刷新
public class ConfigController {
    @Value("${my.config.timeout}")
    private int timeout;
}
```

关键机制：配置放 Nacos，服务监听配置变化，`@RefreshScope` 的 Bean 在配置变更时自动刷新。**改配置不用重启、不用重新部署。**

#### 4. 代码接入

```yaml
# application.yml
spring:
  application:
    name: product-service          # 服务名（注册和发现的标识）
  cloud:
    nacos:
      discovery:
        server-addr: localhost:8848
      config:
        server-addr: localhost:8848
```

```java
// 服务调用方：用服务名调用，不写 IP
@FeignClient(name = "product-service")   // 服务名，不是 IP
public interface ProductClient {
    @GetMapping("/products/{id}")
    Product getProduct(@PathVariable("id") Long id);
}
```

关键机制：`@FeignClient(name = "product-service")` 里写的是**服务名**，不是 IP。OpenFeign 会去 Nacos 查"product-service"的实例列表，负载均衡选一个调用。**这就是"服务发现"落地到代码的样子。**

### 行业最佳实践怎么用

- **服务之间永远用服务名调用，不写 IP**（这是注册中心存在的意义）。
- **注册中心要配健康检查**，挂了自动摘除，不往坏实例打流量。
- **配置中心存"需要动态改"的配置**（开关、阈值），别存密钥（密钥走 KMS）。
- **Nacos 是国产主流，替代 Eureka/Consul**——Spring Cloud Alibaba 生态。

## 概念辨析

| 易混点 | 区别 |
|--------|------|
| **注册中心 vs 配置中心** | 注册中心管"服务在哪"；配置中心管"配置是什么"。Nacos 两者都做。 |
| **服务注册 vs 服务发现** | 注册=服务上报自己；发现=调用方查地址。 |
| **Nacos vs Eureka** | Nacos 国产、功能全（注册+配置）；Eureka 只有注册，已停止维护。 |

## 灵魂拷问

**Q1：为什么服务之间不能硬编码 IP？**

因为微服务是动态的——实例扩缩容、挂掉重启、IP 会变。硬编码 IP，每次变化都改代码重部署。**注册中心让"访问服务名"，底层实例怎么变都透明。**

**Q2：Nacos 怎么知道一个服务"挂了"？**

靠**心跳**：服务每 5 秒发心跳，Nacos 超过 15 秒没收到，就判定服务不健康，把它从实例列表摘除。**心跳是"服务还活着吗"的检测机制。**

**Q3：为什么配置中心能"改配置不用重启"？**

因为服务订阅了配置，Nacos 检测到配置变化后，推送通知给服务，`@RefreshScope` 的 Bean 自动重建。**配置中心 = 配置的"订阅-推送"机制。**

**Q4：Nacos 挂了，服务之间还能调吗？**

能（通常）。因为调用方本地缓存了服务实例列表，即使 Nacos 短暂不可用，也能用缓存的列表调用。但新实例的注册/摘除会延迟。**注册中心要集群部署，保证高可用。**

## 最佳实践

**DO ✅**

- 服务间用服务名调用，不写 IP。
- Nacos 集群部署（高可用），配健康检查。
- 需要动态改的配置放配置中心。

**DON'T ❌**

- 不要硬编码 IP/端口。
- 不要把密钥放配置中心（走 KMS）。
- 不要单机 Nacos 跑生产（挂了就是单点）。

## 代码实战

商品服务接入 Nacos（注册 + 配置）：

```yaml
spring:
  application:
    name: product-service
  cloud:
    nacos:
      discovery:
        server-addr: localhost:8848
      config:
        server-addr: localhost:8848
        file-extension: yaml
```

```java
// 启动类加 @EnableDiscoveryClient
@SpringBootApplication
@EnableDiscoveryClient
public class ProductApplication {
    public static void main(String[] args) {
        SpringApplication.run(ProductApplication.class, args);
    }
}
```

## 实操练习

1. 启动 Nacos，把商品服务注册进去。
2. 订单服务通过服务名调商品服务（不写 IP）。

**验收标准：**

- [ ] Nacos 控制台能看到商品服务已注册
- [ ] 订单服务用服务名（@FeignClient）能调到商品服务
- [ ] 能说清心跳、服务发现、动态刷新的机制

## 踩坑与排障

**坑：服务调不通，报"找不到服务"**

- **症状**：订单服务调商品服务报错，提示服务不存在。
- **根因**：商品服务没注册到 Nacos（没加 @EnableDiscoveryClient 或 server-addr 配错），或服务名不一致。
- **修复**：核对服务名一致、Nacos 地址正确、@EnableDiscoveryClient 已加。

## 本章小结

- 注册中心解决"服务怎么找到对方"：注册 + 心跳 + 发现。
- 配置中心解决"配置集中管理、动态刷新"。
- 服务间用服务名调用，不写 IP；Nacos 是国产主流（注册 + 配置一体）。

**它在开发链上的位置**：Nacos 是微服务的"电话簿 + 公告栏"——没有它，服务之间就是"失联"状态。
