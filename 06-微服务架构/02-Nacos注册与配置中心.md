# 第20章：Nacos 注册与配置中心

## 引言

**场景**：订单服务要调库存服务，但库存服务部署了 3 台机器、IP 还会变，订单服务怎么知道去哪调？

## 20.1 注册中心：服务的「通讯录」

Nacos 就是一份**动态通讯录**：

```
1. 库存服务启动时，向 Nacos 登记：我是 inventory-service，地址 10.0.1.2:8081
2. 订单服务要调库存，问 Nacos：inventory-service 在哪？
3. Nacos 返回所有存活的库存服务地址
4. 订单服务挑一个调，库存挂了 Nacos 会把它从通讯录删掉
```

所以服务之间**不用知道对方的 IP**，只认「服务名」，地址由 Nacos 动态维护。

## 20.2 代码：注册 + 发现

引入依赖后，几乎零代码，加个注解 + 配置即可：

```java
@SpringBootApplication
@EnableDiscoveryClient     // 开启服务发现
public class OrderApplication { ... }
```

```yaml
# application.yml
spring:
  application:
    name: order-service        # 服务名（通讯录里的名字）
  cloud:
    nacos:
      server-addr: localhost:8848   # Nacos 地址
```

## 20.3 配置中心：配置集中管理

微服务有几十个服务，每个都有 application.yml，散落各处难管理。Nacos 配置中心把配置**集中存放、动态刷新**：

```
改配置不用改代码、不用重新部署，Nacos 里改了，服务自动刷新
```

典型场景：改个开关、调个参数、切换环境，都不用重新发版。

## 灵魂拷问

1. 注册中心解决什么问题？对照「通讯录」怎么理解？
2. 服务之间调用来用什么名字？还是 IP？
3. 服务挂了，Nacos 会怎样？
4. 配置中心比「每个服务自己的 yml」好在哪？

## 本章小结

- Nacos 注册中心 = 服务通讯录，服务按名字互相发现。
- Nacos 配置中心 = 配置集中管理 + 动态刷新。

## 翻译练习（配合 labs）

labs/ch20-Nacos注册与配置中心/ 给了注册配置示例。

下一章 → [第 21 章：Gateway 网关](/06-微服务架构/03-Gateway网关)
