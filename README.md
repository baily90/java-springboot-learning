# java-springboot-learning

面向前端开发者的 **Java + Spring Boot 业务系统开发** 完整学习路径（VitePress 文档）。

## 定位

- 受众：十年前端 + 简单搭过 NestJS，零 Java 基础。
- 目标：从「单体 Spring Boot + MySQL + Redis」到「Spring Cloud 微服务 + MQ + 分库分表」，能承接业务系统开发。
- 方法：**语言用 TS 类比，Spring Boot 用 NestJS 类比，微服务用业务场景类比。**

## 目录结构

```
01-Java语言/         Java 语言（TS 类比）        5 章
02-SpringBoot核心/   Spring Boot（NestJS 类比）  5 章
03-数据层/           MySQL/MyBatis-Plus/Redis    3 章
04-业务通用能力/     鉴权/Excel/定时任务          3 章
05-工程化/           部署/安全/面试               2 章
06-微服务架构/       Spring Cloud/MQ/分库分表    10 章
labs/                每章对应的可运行示例代码
```

## 本地运行

```bash
npm install
npm run docs:dev
```

## 主线项目

教程用两个主线项目贯穿：

- **用户管理系统**（第 2-4 章）：从搭骨架 → 接数据库 → 加缓存/鉴权/分页/定时任务，长成一个完整业务系统。
- **电商订单系统**（第 6 章）：从单体拆微服务，用业务场景讲透每个分布式组件。

## labs 说明

`labs/` 是文档之外的独立代码目录，两类：

- **Java 语言部分（第 1-5 章）**：单文件，直接 `java Main.java` 运行（需 JDK 21）。
- **`user-management-system/`**：主线项目「用户管理系统」的**完整可运行 Maven 项目**，覆盖第 2-4 章全部代码（三层架构、MyBatis-Plus、Redis、JWT 鉴权、分页、Excel、定时任务、AOP 操作日志）。

运行：先 `mysql -u root < schema.sql` 建库建表，改 application.yml 里的 MySQL 密码，再用 IDEA 打开项目启动（需本地装 MySQL + Redis）。
