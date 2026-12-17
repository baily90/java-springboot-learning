# 第22章：OpenFeign 服务调用

## 场景引入

订单服务要调商品服务查价格。如果用 RestTemplate 手写 HTTP 调用，每个调用都要写 URL、序列化、反序列化、错误处理，几十个接口就是几十份样板代码。

OpenFeign 是**声明式 HTTP 客户端**：你定义一个接口，加上注解，它自动帮你发 HTTP 请求、序列化参数、反序列化结果。这一章讲清它怎么做到，以及背后的负载均衡和超时。

## 核心概念

### 一句话说清它解决什么问题

**OpenFeign 解决"服务间 HTTP 调用样板代码"的问题——声明接口，自动调用，像调本地方法一样调远程服务。**

### 通俗理解

OpenFeign = 一个"远程服务的本地代理"。你想调商品服务，不用写 HTTP 代码，而是定义一个"和商品服务接口一模一样的"本地接口，加个注解，OpenFeign 就自动帮你把"调本地方法"翻译成"发 HTTP 请求到商品服务"。

### 深入原理（机制级）

#### 1. 声明式调用

```java
@FeignClient(name = "product-service")   // 服务名，去 Nacos 查地址
public interface ProductClient {
    @GetMapping("/products/{id}")
    Product getProduct(@PathVariable("id") Long id);
}
```

```java
// 使用：像调本地方法一样
@Autowired
private ProductClient productClient;

Product product = productClient.getProduct(1L);   // 自动发 HTTP 到商品服务
```

关键机制：`@FeignClient` 让 Spring 为这个接口生成一个**动态代理**——你调 `productClient.getProduct(1L)`，代理拦截到调用，把方法名、参数、注解翻译成 HTTP 请求（GET /products/1），发到商品服务，再把响应反序列化成 Product 返回。**这就是"声明式"——你声明接口，代理干活。**

#### 2. 负载均衡

`@FeignClient(name = "product-service")` 里的 `name` 是服务名。OpenFeign 集成了负载均衡器（Spring Cloud LoadBalancer），去 Nacos 查 product-service 的所有实例，按策略（默认轮询）选一个调用。

```text
订单服务调 ProductClient.getProduct(1)
  → 负载均衡器问 Nacos：product-service 有哪些实例？
      → [192.168.1.5:8080, 192.168.1.6:8080]
  → 选一个（轮询）→ 发 HTTP 到 192.168.1.5:8080/products/1
```

#### 3. 超时配置

```yaml
spring:
  cloud:
    openfeign:
      client:
        config:
          default:
            connect-timeout: 1000      # 连接超时 1 秒
            read-timeout: 3000         # 读超时 3 秒
```

关键机制：**服务间调用必须设超时**——不设超时，下游服务一挂，调用方无限等待，线程池被耗尽，级联故障。超时 + 熔断（第 23 章 Sentinel）是服务调用的标配。

### 行业最佳实践怎么用

- **服务间调用用 OpenFeign（声明式），别手写 RestTemplate**——样板代码全免了。
- **OpenFeign + Sentinel 集成**：服务调用要配熔断降级，下游挂了快速失败。
- **接口定义用独立 DTO 对象**（不是直接复用对方的 Entity），避免服务间耦合。
- **设置超时**，别用默认的无限等。

## 概念辨析

| 易混点 | 区别 |
|--------|------|
| **OpenFeign vs RestTemplate** | OpenFeign 声明式（接口+注解）；RestTemplate 命令式（手写 HTTP 代码）。 |
| **OpenFeign vs Dubbo** | OpenFeign 是 HTTP 调用；Dubbo 是 RPC（TCP 二进制），性能更高。 |
| **服务名 vs IP** | @FeignClient 写服务名（去 Nacos 查）；写 IP 就退化成硬编码。 |

## 灵魂拷问

**Q1：OpenFeign 为什么能"像调本地方法一样调远程服务"？**

因为它用**动态代理**：Spring 为 `@FeignClient` 接口生成代理对象，你调接口方法，代理拦截 → 读方法上的注解（URL、参数）→ 拼 HTTP 请求 → 发出去 → 反序列化响应。**代理把"远程调用"藏在了"本地方法调用"的外壳下。**

**Q2：服务间调用为什么不设超时会出事？**

因为下游服务一挂或变慢，调用方就无限等待，线程池被耗尽，整个服务被拖垮（级联故障）。**超时是"快速失败"的第一道防线，配合熔断一起用。**

**Q3：为什么接口定义要用独立 DTO，不直接复用对方的 Entity？**

因为服务间是"契约"关系，对方的 Entity 一改，你的调用就崩。独立 DTO 是"你自己的接口契约"，对方内部怎么变，只要契约不变，你就不受影响。**服务间解耦 = 契约隔离。**

**Q4：OpenFeign 和 Dubbo 怎么选？**

简单说：**HTTP 调用、跨语言、网关友好，选 OpenFeign；高性能 RPC、全 Java 内部调用，选 Dubbo。** 大多数业务场景 OpenFeign 够用，Dubbo 在追求极致性能时选。

## 最佳实践

**DO ✅**

- 服务间调用用 OpenFeign + Sentinel 熔断。
- 接口定义用独立 DTO（契约隔离）。
- 设置超时。

**DON'T ❌**

- 不要手写 RestTemplate 样板代码。
- 不要复用对方的 Entity（契约耦合）。
- 不要服务间调用不设超时。

## 代码实战

订单服务调商品服务：

```java
// ProductClient.java —— 声明式接口
@FeignClient(name = "product-service", fallbackFactory = ProductClientFallback.class)
public interface ProductClient {
    @GetMapping("/products/{id}")
    Product getProduct(@PathVariable("id") Long id);
}
```

```java
// 降级工厂：商品服务挂了走这里
@Component
public class ProductClientFallback implements FallbackFactory<ProductClient> {
    @Override
    public ProductClient create(Throwable cause) {
        return id -> null;   // 降级：返回 null，下单逻辑做兜底
    }
}
```

```java
// OrderService 里使用
@Service
public class OrderService {
    private final ProductClient productClient;

    public Order createOrder(Long productId) {
        Product product = productClient.getProduct(productId);   // 远程调用
        if (product == null) {
            throw new BusinessException(4001, "商品服务不可用");
        }
        // ...
    }
}
```

## 实操练习

1. 订单服务通过 OpenFeign 调商品服务（不写 IP）。
2. 给调用加超时 + 降级。

**验收标准：**

- [ ] 订单服务能通过 @FeignClient 调到商品服务
- [ ] 商品服务宕机时，调用走降级逻辑（不无限等待）
- [ ] 能说清动态代理和负载均衡的机制

## 踩坑与排障

**坑：Feign 调用报"服务找不到"或超时**

- **症状**：调用报错，提示连接超时或服务不存在。
- **根因**：服务没注册到 Nacos、服务名拼错、或没配超时（无限等）。
- **修复**：核对服务名、Nacos 地址、@EnableFeignClients；配超时 + 降级。

## 本章小结

- OpenFeign 是声明式 HTTP 客户端：接口 + 注解，动态代理自动调用。
- 服务名 + 负载均衡 = 服务发现落地；要设超时 + 熔断降级。
- 接口用独立 DTO（契约隔离）。

**它在开发链上的位置**：OpenFeign 是微服务间调用的"语言"——服务之间靠它互相通信。
