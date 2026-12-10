package com.example.order;

import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;

// 生产者
class OrderService {
    RocketMQTemplate rocketMQTemplate;
    void afterCreate(Order order) {
        rocketMQTemplate.convertAndSend("order-created", order);
    }
}

// 消费者
@RocketMQMessageListener(topic = "order-created", consumerGroup = "sms-group")
class SmsConsumer implements RocketMQListener<Order> {
    public void onMessage(Order order) { /* 发短信 */ }
}

class Order { Long id; }
