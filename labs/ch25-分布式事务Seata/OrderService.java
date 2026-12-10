package com.example.order;

import io.seata.spring.annotation.GlobalTransactional;

class OrderService {
    @GlobalTransactional   // 全局事务
    public void createOrder() {
        inventoryService.deduct();   // 扣库存（远程）
        accountService.deduct();     // 扣余额（远程）
        orderMapper.insert();        // 生成订单（本地）
    }
}

class InventoryService { void deduct() {} }
class AccountService { void deduct() {} }
class OrderMapper { void insert() {} }
