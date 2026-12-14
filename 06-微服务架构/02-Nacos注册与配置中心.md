# 第20章：Nacos 注册与配置中心

> **场景**：订单服务要调库存服务，但库存服务部署了 3 台机器、IP 还会变，订单服务怎么知道去哪调？答案是注册中心。

## 场景引入

微服务拆开后，第一个问题：**服务之间怎么找到对方**。单体里调一个类直接注入就行，微服务里库存服务在 3 台机器上、IP 会变、可能重启，订单服务不能写死 IP。

## 核心概念

### 注册中心：服务的「通讯录」

Nacos 就是一份**动态通讯录**：

```
1. 库存服务启动时，向 Nacos 登记：我是 inventory-service，地址 10.0.1.2:8081
2. 订单服务要调库存，问 Nacos：inventory-service 在哪？
3. Nacos 返回所有存活的库存服务地址
4. 订单服务挑一个调，库存挂了 Nacos 会把它从通讯录删掉
```

所以服务之间**不用知道对方的 IP**，只认「服务名」，地址由 Nacos 动态维护。

### 配置中心：配置集中管理

微服务有几十个服务，每个都有 application.yml，散落各处难管理。Nacos 配置中心把配置**集中存放、动态刷新**——改了配置不用重新部署。

## 前置准备：装 Nacos

```bash
# 下载 Nacos（或 Docker）
docker run -d --name nacos -p 8848:8848 -e MODE=standalone nacos/nacos-server:v2.3.2
# 访问 http://localhost:8848/nacos，默认账号密码 nacos/nacos
```

## 手把手实操

### 第 1 步：加依赖

```xml
<dependency>
    <groupId>com.alibaba.cloud</groupId>
    <artifactId>spring-cloud-starter-alibaba-nacos-discovery</artifactId>
</dependency>
```

### 第 2 步：服务注册

启动类加 @EnableDiscoveryClient：

```java
@SpringBootApplication
@EnableDiscoveryClient     // 开启服务发现
public class OrderApplication { ... }
```

application.yml 配置：

```yaml
spring:
  application:
    name: order-service        # 服务名（通讯录里的名字）
  cloud:
    nacos:
      server-addr: localhost:8848   # Nacos 地址
```

### 第 3 步：验证

启动服务后，去 Nacos 控制台「服务列表」能看到 order-service 注册进去了。

## 深入原理

### 服务发现流程

```
服务启动 → 注册到 Nacos（服务名 + IP:端口）
        → 定期心跳（证明自己活着）
调用方   → 从 Nacos 拉取服务地址列表
        → 负载均衡选一个 → 调用
        → 服务挂了，Nacos 剔除，调用方更新列表
```

### Nacos 同时是注册中心 + 配置中心

一个 Nacos 干两件事：服务发现（注册中心）+ 配置管理（配置中心）。这也是它相对 Eureka（只做注册）的优势。

## 常见坑与报错

### 坑 1：服务注册不上，Nacos 控制台看不到

检查 server-addr 对不对、Nacos 起没起、服务名配没配（spring.application.name）。

### 坑 2：调用报 No instances available

目标服务没注册，或服务名写错。去 Nacos 控制台确认服务名和实例。

### 坑 3：Nacos 端口 8848 被占

换端口，或确认没有别的进程占用 8848。

### 坑 4：注册中心挂了怎么办

注册中心（Nacos）是高可用部署（集群），单机挂了会影响新服务注册，但已建立的调用通常能继续（本地缓存了服务列表）。生产要 Nacos 集群。

## 灵魂拷问

1. 注册中心解决什么问题？对照「通讯录」怎么理解？
2. 服务之间调用来用什么名字？还是 IP？
3. 服务挂了，Nacos 会怎样？
4. 配置中心比「每个服务自己的 yml」好在哪？
5. 为什么说 Nacos 一鱼两吃（注册 + 配置）？

## 本章小结

- Nacos 注册中心 = 服务通讯录，服务按名字互相发现。
- Nacos 配置中心 = 配置集中管理 + 动态刷新。
- 服务注册 @EnableDiscoveryClient + application.yml 配置。

## 练习

跑一个 Spring Boot 服务，注册到本地 Nacos，去控制台看服务列表。

下一章 → [第 21 章：Gateway 网关](/06-微服务架构/03-Gateway网关)
