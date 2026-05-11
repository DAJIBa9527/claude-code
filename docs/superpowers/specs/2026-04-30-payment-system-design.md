# 高并发订单支付系统设计文档

## 概述

设计一个小型原型系统，演示高并发订单支付的核心能力：分布式锁、事务一致性、峰值流量处理。

## 技术栈

| 组件 | 技术选型 | 说明 |
|------|----------|------|
| 后端框架 | Express + TypeScript | 轻量易上手 |
| 数据库 | MySQL | 订单持久化存储 |
| 缓存/队列 | Redis | 分布式锁、消息队列 |
| 支付 | 模拟支付 | 快速验证核心流程 |

## 系统架构

```
┌─────────────────────────────────────────────────────┐
│                    API Gateway                       │
│              (Express + Rate Limiter)               │
└──────────────┬─────────────────────┬─────────────────┘
               │                     │
       ┌───────▼───────┐     ┌──────▼──────┐
       │  Order Service │     │  Payment Service │
       └───────┬───────┘     └──────┬──────┘
               │                    │
       ┌───────▼───────┐     ┌──────▼──────┐
       │     Redis      │     │     MySQL    │
       │  (锁/队列/缓存) │     │  (订单存储) │
       └───────────────┘     └─────────────┘
```

## 核心流程

### 1. 订单创建
```
用户 -> POST /api/orders
     -> 生成唯一订单号 (UUID + 时间戳)
     -> 写入 MySQL (状态=待支付)
     -> 返回订单信息
```

### 2. 订单支付（分布式锁保护）
```
用户 -> POST /api/orders/:id/pay
     -> 检查幂等Key，防止重复支付
     -> Redis SET NX 获取分布式锁 (SET order:lock:{id} {uuid} NX EX 30)
     -> 锁获取成功: 进入支付队列
     -> 锁获取失败: 返回"正在处理中"
```

### 3. 异步支付处理（削峰）
```
支付请求 -> 入队 Redis Stream (key: payment:queue)
      -> 消费者异步消费
      -> 调用模拟支付网关 (50%成功/50%失败随机)
      -> 更新 MySQL 订单状态
      -> 释放分布式锁
```

### 4. 超时补偿
```
定时任务 (每分钟执行)
  -> 扫描 MySQL 超时订单 (created_at < NOW - 15分钟 AND status='待支付')
  -> 逐个加锁取消
  -> 更新状态为"已取消"
  -> 释放相关资源
```

## 数据库设计

### orders 表
```sql
CREATE TABLE orders (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_no    VARCHAR(64) UNIQUE NOT NULL COMMENT '订单号',
    user_id     VARCHAR(64) NOT NULL COMMENT '用户ID',
    amount      DECIMAL(10,2) NOT NULL COMMENT '金额',
    status      ENUM('pending', 'paid', 'cancelled', 'failed') DEFAULT 'pending' COMMENT '订单状态',
    created_at  DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at  DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id),
    INDEX idx_status (status),
    INDEX idx_created_at (created_at)
);
```

### payment_logs 表（支付流水）
```sql
CREATE TABLE payment_logs (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_id    BIGINT NOT NULL,
    idempotent_key VARCHAR(128) UNIQUE NOT NULL COMMENT '幂等键',
    amount      DECIMAL(10,2) NOT NULL,
    status      VARCHAR(32) NOT NULL,
    created_at  DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (order_id) REFERENCES orders(id)
);
```

## Redis 数据结构

### 分布式锁
```
Key: order:lock:{order_id}
Value: {uuid}
TTL: 30秒
操作: SET NX EX
```

### 消息队列 (Stream)
```
Key: payment:queue
结构: { orderId, idempotentKey, timestamp }
消费者组: payment-workers
```

### 幂等键
```
Key: idempotent:{key}
Value: order_id
TTL: 24小时
```

## API 设计

### 创建订单
```
POST /api/orders
Request: { userId: string, amount: number, productId: string }
Response: { orderId: number, orderNo: string, amount: number, status: 'pending' }
```

### 支付订单
```
POST /api/orders/:id/pay
Headers: { Idempotent-Key: string }
Response: { success: true, message: '支付请求已提交' }
```

### 查询订单
```
GET /api/orders/:id
Response: { orderId, orderNo, status, amount, createdAt }
```

### 订单列表
```
GET /api/orders?userId={userId}&status={status}
Response: { orders: [...], total: number }
```

## 错误处理

| 场景 | HTTP Code | 错误信息 |
|------|-----------|----------|
| 订单不存在 | 404 | Order not found |
| 订单已支付 | 400 | Order already paid |
| 订单已取消 | 400 | Order is cancelled |
| 正在处理中 | 409 | Payment in progress |
| 重复支付(幂等) | 200 | { success: true, cached: true } |
| 系统错误 | 500 | Internal server error |

## 部署要求

- Node.js >= 18.x
- Redis >= 6.x
- MySQL >= 8.x

## 项目结构
```
src/
├── config/          # 配置文件
├── controllers/     # 路由控制器
├── services/        # 业务逻辑
│   ├── order.service.ts
│   ├── payment.service.ts
│   └── lock.service.ts
├── models/          # 数据模型
├── middleware/      # 中间件
├── utils/           # 工具函数
└── queues/          # 消息队列处理
```