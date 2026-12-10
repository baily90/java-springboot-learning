package com.example.order;

import com.alibaba.csp.sentinel.annotation.SentinelResource;

class StockService {
    // 扣库存，带降级
    @SentinelResource(value = "deductStock", fallback = "deductStockFallback")
    public boolean deductStock(Long goodsId) {
        // 调库存服务
        return true;
    }

    // 降级方法：扣库存失败走这里
    public boolean deductStockFallback(Long goodsId, Throwable e) {
        return false;   // 兜底
    }
}
