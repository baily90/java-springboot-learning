import { defineConfig } from 'vitepress'

const base = process.env.BASE || '/'

export default defineConfig({
  lang: 'zh-CN',
  title: 'Java + Spring Boot 业务系统开发学习指南',
  description: '面向前端开发者的 Java 业务系统开发完整学习路径',
  base,
  cleanUrls: true,
  lastUpdated: true,
  srcExclude: ['README.md', 'labs/**'],

  themeConfig: {
    nav: [{ text: '首页', link: '/' }],
    sidebar: [
  {
    "text": "00 · 环境准备",
    "collapsed": false,
    "items": [
      {
        "text": "环境准备：JDK / IDEA / Maven / 插件",
        "link": "/00-环境准备/01-环境准备"
      }
    ]
  },
  {
    "text": "01 · Java 语言（前端 TS 类比）",
    "collapsed": false,
    "items": [
      {
        "text": "01 · 从一个 NestJS 项目说起",
        "link": "/01-Java语言/01-从一个NestJS项目说起"
      },
      {
        "text": "02 · Java 语法速查（TS 对照）",
        "link": "/01-Java语言/02-Java语法速查"
      },
      {
        "text": "03 · 面向对象：class / interface / 泛型",
        "link": "/01-Java语言/03-面向对象"
      },
      {
        "text": "04 · 集合与 Stream",
        "link": "/01-Java语言/04-集合与Stream"
      },
      {
        "text": "05 · 注解 @：Java 的装饰器",
        "link": "/01-Java语言/05-注解"
      }
    ]
  },
  {
    "text": "02 · Spring Boot 核心（NestJS 类比）",
    "collapsed": false,
    "items": [
      {
        "text": "06 · Spring Boot 起手与第一个接口",
        "link": "/02-SpringBoot核心/01-SpringBoot起手"
      },
      {
        "text": "07 · 依赖注入 IOC",
        "link": "/02-SpringBoot核心/02-依赖注入IOC"
      },
      {
        "text": "08 · 三层架构 Controller / Service / Mapper",
        "link": "/02-SpringBoot核心/03-三层架构"
      },
      {
        "text": "09 · 参数校验与异常处理",
        "link": "/02-SpringBoot核心/04-校验与异常处理"
      },
      {
        "text": "10 · 配置与环境",
        "link": "/02-SpringBoot核心/05-配置与环境"
      }
    ]
  },
  {
    "text": "03 · 数据层",
    "collapsed": false,
    "items": [
      {
        "text": "11 · MySQL 与数据库设计",
        "link": "/03-数据层/01-MySQL与数据库设计"
      },
      {
        "text": "12 · MyBatis-Plus",
        "link": "/03-数据层/02-MyBatis-Plus"
      },
      {
        "text": "13 · Redis 缓存与分布式锁",
        "link": "/03-数据层/03-Redis缓存与分布式锁"
      }
    ]
  },
  {
    "text": "04 · 业务通用能力",
    "collapsed": false,
    "items": [
      {
        "text": "14 · 登录鉴权与 RBAC 权限",
        "link": "/04-业务通用能力/01-登录鉴权与RBAC权限"
      },
      {
        "text": "15 · 分页搜索与 Excel 导入导出",
        "link": "/04-业务通用能力/02-分页搜索与Excel导入导出"
      },
      {
        "text": "16 · 定时任务与操作日志",
        "link": "/04-业务通用能力/03-定时任务与操作日志"
      }
    ]
  },
  {
    "text": "05 · 工程化",
    "collapsed": false,
    "items": [
      {
        "text": "17 · 部署：Docker 与 Nginx",
        "link": "/05-工程化/01-部署Docker与Nginx"
      },
      {
        "text": "18 · 安全、性能与面试高频",
        "link": "/05-工程化/02-安全性能与面试"
      }
    ]
  },
  {
    "text": "06 · 微服务架构（业务场景类比）",
    "collapsed": false,
    "items": [
      {
        "text": "19 · 从单体到微服务",
        "link": "/06-微服务架构/01-从单体到微服务"
      },
      {
        "text": "20 · Nacos 注册与配置中心",
        "link": "/06-微服务架构/02-Nacos注册与配置中心"
      },
      {
        "text": "21 · Gateway 网关",
        "link": "/06-微服务架构/03-Gateway网关"
      },
      {
        "text": "22 · OpenFeign 服务调用",
        "link": "/06-微服务架构/04-OpenFeign服务调用"
      },
      {
        "text": "23 · Sentinel 限流熔断",
        "link": "/06-微服务架构/05-Sentinel限流熔断"
      },
      {
        "text": "24 · 消息队列 RocketMQ",
        "link": "/06-微服务架构/06-消息队列RocketMQ"
      },
      {
        "text": "25 · 分布式事务 Seata",
        "link": "/06-微服务架构/07-分布式事务Seata"
      },
      {
        "text": "26 · 分库分表 ShardingSphere",
        "link": "/06-微服务架构/08-分库分表ShardingSphere"
      },
      {
        "text": "27 · 分布式锁与分布式 ID",
        "link": "/06-微服务架构/09-分布式锁与分布式ID"
      },
      {
        "text": "28 · 链路追踪与容器化部署",
        "link": "/06-微服务架构/10-链路追踪与容器化部署"
      }
    ]
  }
],
    outline: { label: '本页目录', level: [2, 3] },
    docFooter: { prev: '上一章', next: '下一章' },
    lastUpdated: { text: '最后更新' },
    search: { provider: 'local' }
  }
})
