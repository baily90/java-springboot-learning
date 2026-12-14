---
layout: home

hero:
  name: "Java + Spring Boot 业务系统开发"
  text: "面向前端开发者的完整学习路径"
  tagline: 语言用 TS 类比，Spring Boot 用 NestJS 类比，微服务用业务场景类比。
  actions:
    - theme: brand
      text: 迈出第一步
      link: /00-环境准备/01-环境准备
    - theme: alt
      text: 先看学习路线
      link: "#怎么学"

features:
  - title: 语言用 TS 类比
    details: Java 语法、面向对象、泛型、Stream——每个概念都用你熟的 TypeScript 对照，静态类型思维直接迁移。
  - title: Spring Boot 用 NestJS 类比
    details: 你已经搭过 NestJS。@Controller、依赖注入、三层架构、参数校验——全是 NestJS 的 Java 版，翻译式学习。
  - title: 微服务用业务场景类比
    details: 分库分表、熔断限流、消息队列、分布式事务——不再堆术语，而是用「电商订单系统」一个个具体场景讲懂。
  - title: 一条主线贯穿两阶段
    details: Stage 1 从「用户管理后台」单体起步；Stage 2 升级成「电商订单系统」微服务。每章一块肉，最后是完整系统。
  - title: 行业主流 + 最新
    details: Spring Boot 3.x + Java 21、Nacos、Sentinel、Seata、ShardingSphere、RocketMQ——只学 2025 还在用的，已死组件全部标红跳过。
  - title: 事无巨细 + 可运行代码
    details: 每节都是「场景引入 → 手把手实操 → 运行验证 → 常见坑」的实操手册；labs/ 里还有一个完整可跑的「用户管理系统」Maven 项目。
---

## 怎么学

你是十年前端 + 简单搭过 NestJS。目标不是当 Java 专家，而是能承接业务系统开发。学法分两阶段：

1. **Stage 1（单体）**：Java 语言用 TS 类比，Spring Boot 用 NestJS 类比，做一个「用户管理后台」。
2. **Stage 2（微服务）**：用「电商订单系统」的业务场景讲透每个分布式组件。

## 章节地图

| 篇 | 章数 | 内容 | 类比方式 |
|---|---|---|---|
| 00 · 环境准备 | 1 | JDK / IDEA / Maven / 插件 | 纯新手向 |
| 01 · Java 语言 | 5 | 语法、OOP、Stream、注解 | 前端 TS 类比 |
| 02 · Spring Boot 核心 | 5 | IOC、三层架构、校验、配置 | NestJS 类比 |
| 03 · 数据层 | 3 | MySQL、MyBatis-Plus、Redis | Prisma 类比 |
| 04 · 业务通用能力 | 3 | 登录鉴权、Excel、定时任务 | 业务场景 |
| 05 · 工程化 | 2 | 部署、安全、面试 | 前端类比 |
| 06 · 微服务架构 | 10 | Spring Cloud、MQ、分库分表 | 业务场景类比 |

下一章，迈出第一步 → [第 1 章：从一个 NestJS 项目说起](/01-Java语言/01-从一个NestJS项目说起)
