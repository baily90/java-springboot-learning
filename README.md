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

## labs 说明

`labs/` 是文档之外的独立代码目录。Java 语言部分（第 1-5 章）用单文件，可直接 `java Main.java` 运行（需 JDK 21）；Spring Boot 及之后用 Maven 项目。
