# 第24章：消息队列 RocketMQ

## 场景引入

下单后要发确认短信、扣积分、同步 ERP——如果全在下单请求里同步做，用户要等十几秒。更糟的是发短信失败，整个下单接口报错，用户以为没下成，重复下单。

消息队列就是来解耦的：**下单接口快速返回，短信、积分这些"慢操作"丢给队列异步处理**。这一章讲清 RocketMQ 的机制，尤其是**消息可靠性**——怎么保证消息不丢、不重复。

## 核心概念

### 一句话说清它解决什么问题

**消息队列解决"耗时/非关键操作拖垮主流程"的问题——生产者丢消息，消费者异步处理，削峰解耦。**

### 通俗理解

消息队列 = 快递中转站：下单方（生产者）把"要发的短信"打包丢给中转站，就完事了；短信服务（消费者）有空了去中转站取件处理。**下单不用等短信发完，短信服务忙不过来时，件就堆在中转站（削峰）。**

### 深入原理（机制级）

#### 1. RocketMQ 架构

```text
Producer（生产者）──发消息──> Broker（存储，核心）
                                 ↑ 注册
                            NameServer（路由：Broker 在哪、Topic 在哪）
Consumer（消费者）──订阅 Topic──> Broker（拉消息）
```

| 角色 | 职责 |
|------|------|
| **NameServer** | 路由：记录 Broker 地址、Topic 分布 |
| **Broker** | 存储消息（核心，持久化到磁盘） |
| **Producer** | 发消息 |
| **Consumer** | 消费消息（按 Topic 订阅） |

关键机制：**NameServer 是"轻量注册中心"**，只存路由信息，不存消息。消息存 Broker，Broker 持久化到磁盘（这是 RocketMQ 消息可靠的基础）。

#### 2. 消息可靠性：怎么保证不丢

一条消息从生产到消费，可能在三处丢，各有对策：

| 阶段 | 丢失风险 | 对策 |
|------|---------|------|
| **生产** | 发送失败 | 同步发送 + 重试，或用事务消息 |
| **存储** | Broker 挂了 | 同步刷盘 + 同步复制（主从） |
| **消费** | 消费失败 | 手动确认（消费成功才 ack） |

关键机制：

- **同步刷盘**：消息写进内存后，再刷到磁盘才算成功（默认异步刷盘，性能高但可能丢；同步刷盘可靠但慢）。
- **事务消息（半消息）**：解决"本地事务 + 发消息"的一致性问题——先发"半消息"（不可见），本地事务提交后消息才可见，回滚则消息作废。这和 NestJS 里讲的"事务性 Outbox"是同一个问题、两种解法。

```java
// 事务消息：保证"本地事务和发消息"同生共死
@Transactional
public void createOrder(Order order) {
    // 半消息：先占位
    TransactionSendResult result = rocketMQTemplate.sendMessageInTransaction(
        "order-topic", message, order);
    // 本地事务提交后，消息才对消费者可见
}
```

#### 3. 消费幂等：怎么保证不重复

消息队列是"至少一次"投递——**可能重复**（消费了但没 ack，消息重新投递）。所以消费者要幂等：

```java
@RocketMQMessageListener(topic = "order-topic", consumerGroup = "order-group")
public class OrderConsumer implements RocketMQListener<OrderMessage> {
    @Override
    public void onMessage(OrderMessage msg) {
        // 幂等：已经处理过就跳过
        if (processedSet.contains(msg.getOrderId())) return;
        processOrder(msg);
        processedSet.add(msg.getOrderId());
    }
}
```

关键机制：**"至少一次" + 幂等 = "恰好一次"效果**。消息可能重复投递，但消费者按唯一 ID 去重，业务上就只处理一次。

#### 4. 其他特性：顺序消息、延迟消息、死信

| 特性 | 用途 |
|------|------|
| **顺序消息** | 保证同一条消息队列内有序（如订单状态流转） |
| **延迟消息** | 定时投递（如"30 分钟未支付自动取消"） |
| **死信队列** | 消费失败重试 N 次后进入死信，人工排查 |

### 行业最佳实践怎么用

- **只把"可异步、可重试、非强一致"的操作丢队列**（短信、积分、报表）。核心"下单写库"仍同步。
- **消费者必须幂等**（按唯一 ID 去重），因为队列是"至少一次"。
- **关键消息配同步刷盘 + 同步复制**（可靠性优先），非关键可异步刷盘（性能优先）。
- **消费失败进死信队列 + 告警**，绝不静默丢弃。

## 概念辨析

| 易混点 | 区别 |
|--------|------|
| **RocketMQ vs RabbitMQ vs Kafka** | RocketMQ 国产、事务消息强；RabbitMQ 路由灵活；Kafka 高吞吐事件流。 |
| **同步刷盘 vs 异步刷盘** | 同步刷盘可靠但慢；异步刷盘快但可能丢。 |
| **事务消息 vs 普通消息** | 事务消息保证"本地事务 + 发消息"一致；普通消息不保证。 |
| **至少一次 vs 恰好一次** | 队列保证"至少一次"（可能重复）；"恰好一次"靠消费幂等实现。 |

## 灵魂拷问

**Q1：为什么消息队列能"削峰"？**

因为生产者和消费者解耦了——突发流量时，生产者瞬间塞入海量消息，消费者按自己的速度慢慢处理。队列在中间当"蓄水池"，后端服务压力被拉平。**队列的价值之一是解耦生产速度和消费速度。**

**Q2：为什么说队列是"至少一次"而不是"恰好一次"？**

因为消费了但没 ack、或进程崩溃，消息会重新投递，导致重复消费。队列能保证"不丢"（持久化 + 重投），但保证不了"不重"。**"恰好一次"是业务层用幂等造出来的，不是队列自带的。**

**Q3：事务消息（半消息）解决什么问题？**

解决"本地事务 + 发消息"的一致性问题——如果先提交事务再发消息，发消息失败就丢了；先发消息再提交事务，事务回滚消息就错了。**半消息机制：先发占位消息，本地事务提交才可见，回滚则作废。**

**Q4：什么时候用同步刷盘，什么时候异步？**

**可靠性优先**（订单、支付）用同步刷盘 + 同步复制；**性能优先**（日志、埋点）用异步刷盘。**这是可靠性和性能的权衡，按消息的重要性选。**

## 最佳实践

**DO ✅**

- 耗时/非关键/可重试的操作丢队列；核心写库仍同步。
- 消费者幂等（唯一 ID 去重）；失败进死信 + 告警。
- 关键消息同步刷盘，非关键异步刷盘。

**DON'T ❌**

- 不要同步做耗时操作（短信、邮件、报表）。
- 不要假设队列是"恰好一次"（要幂等）。
- 不要让消费失败静默丢弃（进死信 + 告警）。

## 代码实战

电商下单发短信（生产者）+ 短信消费（幂等）：

```java
// 生产者：下单后发消息
@Service
public class OrderService {
    private final RocketMQTemplate rocketMQTemplate;

    @Transactional
    public Order createOrder(Order order) {
        orderMapper.insert(order);
        // 异步发消息（下单接口不等短信）
        rocketMQTemplate.convertAndSend("order-topic", new OrderMessage(order.getId()));
        return order;
    }
}
```

```java
// 消费者：幂等消费
@RocketMQMessageListener(topic = "order-topic", consumerGroup = "sms-group")
public class SmsConsumer implements RocketMQListener<OrderMessage> {
    @Override
    public void onMessage(OrderMessage msg) {
        if (smsSent(msg.getOrderId())) return;   // 幂等：发过就跳过
        sendSms(msg.getOrderId());
        markSent(msg.getOrderId());
    }
}
```

## 实操练习

1. 下单后异步发短信（RocketMQ）。
2. 让消费者做幂等处理。

**验收标准：**

- [ ] 下单接口立即返回，短信异步发送
- [ ] 消费者重复收到同一条消息时，只处理一次（幂等）
- [ ] 能说清同步/异步刷盘的区别和"至少一次"语义

## 踩坑与排障

**坑：消息重复消费，重复发短信**

- **症状**：用户收到两条一样的短信。
- **根因**：队列"至少一次"语义，消息重复投递。
- **修复**：消费者幂等（唯一 ID 去重）。

## 本章小结

- RocketMQ 架构：NameServer 路由 + Broker 存储 + Producer/Consumer。
- 消息可靠性：生产重试、存储刷盘复制、消费手动确认。
- "至少一次" + 幂等 = "恰好一次"效果。

**它在开发链上的位置**：消息队列是"异步解耦"的核心——把慢操作从主链路剥离，削峰解耦，是微服务必备组件。
