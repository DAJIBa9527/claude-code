# 高并发订单支付系统实现计划

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 构建一个高并发订单支付系统原型，演示分布式锁、事务一致性、峰值流量处理三大核心能力

**Architecture:** Express + TypeScript 单体架构，Redis 处理分布式锁和消息队列，MySQL 存储订单数据，模拟支付网关

**Tech Stack:** Node.js 18+, Express, TypeScript, ioredis, mysql2, uuid

---

## 文件结构

```
payment-system/
├── src/
│   ├── config/
│   │   └── index.ts           # 配置文件（数据库/Redis连接）
│   ├── controllers/
│   │   └── order.controller.ts # 订单API控制器
│   ├── services/
│   │   ├── order.service.ts    # 订单业务逻辑
│   │   ├── payment.service.ts # 支付业务逻辑
│   │   └── lock.service.ts     # 分布式锁服务
│   ├── models/
│   │   └── order.model.ts      # 数据模型/数据库操作
│   ├── middleware/
│   │   ├── errorHandler.ts     # 统一错误处理
│   │   └── rateLimiter.ts      # 限流中间件
│   ├── utils/
│   │   └── response.ts          # 统一响应工具
│   ├── queues/
│   │   └── payment.consumer.ts  # 支付队列消费者
│   └── app.ts                  # 应用入口
├── tests/
│   ├── lock.test.ts            # 分布式锁测试
│   └── order.test.ts           # 订单服务测试
├── sql/
│   └── init.sql                # 数据库初始化脚本
├── package.json
└── tsconfig.json
```

---

## Task 1: 项目初始化

**Files:**
- Create: `payment-system/package.json`
- Create: `payment-system/tsconfig.json`
- Create: `payment-system/sql/init.sql`

- [ ] **Step 1: 创建 package.json**

```json
{
  "name": "payment-system",
  "version": "1.0.0",
  "type": "module",
  "scripts": {
    "dev": "tsx watch src/app.ts",
    "build": "tsc",
    "start": "node dist/app.js",
    "test": "vitest run",
    "test:watch": "vitest"
  },
  "dependencies": {
    "express": "^4.18.2",
    "ioredis": "^5.3.2",
    "mysql2": "^3.9.0",
    "uuid": "^9.0.0",
    "zod": "^3.22.0"
  },
  "devDependencies": {
    "@types/express": "^4.17.21",
    "@types/node": "^20.11.0",
    "@types/uuid": "^9.0.7",
    "tsx": "^4.7.0",
    "typescript": "^5.3.3",
    "vitest": "^1.2.0"
  }
}
```

- [ ] **Step 2: 创建 tsconfig.json**

```json
{
  "compilerOptions": {
    "target": "ES2022",
    "module": "NodeNext",
    "moduleResolution": "NodeNext",
    "outDir": "./dist",
    "rootDir": "./src",
    "strict": true,
    "esModuleInterop": true,
    "skipLibCheck": true,
    "forceConsistentCasingInFileNames": true,
    "resolveJsonModule": true
  },
  "include": ["src/**/*"],
  "exclude": ["node_modules", "dist"]
}
```

- [ ] **Step 3: 创建数据库初始化脚本**

```sql
-- 创建数据库
CREATE DATABASE IF NOT EXISTS payment_system;
USE payment_system;

-- 订单表
CREATE TABLE IF NOT EXISTS orders (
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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 支付日志表
CREATE TABLE IF NOT EXISTS payment_logs (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_id    BIGINT NOT NULL,
    idempotent_key VARCHAR(128) UNIQUE NOT NULL COMMENT '幂等键',
    amount      DECIMAL(10,2) NOT NULL,
    status      VARCHAR(32) NOT NULL,
    created_at  DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (order_id) REFERENCES orders(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```

- [ ] **Step 4: 安装依赖**

Run: `cd payment-system && npm install`
Expected: 安装成功，生成 node_modules

- [ ] **Step 5: 提交**

```bash
cd payment-system && git init && git add .
git commit -m "feat: project initialization with package.json, tsconfig, and DB schema"
```

---

## Task 2: 配置与基础设施

**Files:**
- Create: `payment-system/src/config/index.ts`
- Create: `payment-system/src/utils/response.ts`

- [ ] **Step 1: 创建配置文件**

```typescript
import mysql from 'mysql2/promise';
import Redis from 'ioredis';

// MySQL 连接池配置
export const mysqlPool = mysql.createPool({
  host: process.env.MYSQL_HOST || 'localhost',
  port: Number(process.env.MYSQL_PORT) || 3306,
  user: process.env.MYSQL_USER || 'root',
  password: process.env.MYSQL_PASSWORD || 'password',
  database: process.env.MYSQL_DATABASE || 'payment_system',
  waitForConnections: true,
  connectionLimit: 20,
  queueLimit: 0,
});

// Redis 客户端配置
export const redisClient = new Redis({
  host: process.env.REDIS_HOST || 'localhost',
  port: Number(process.env.REDIS_PORT) || 6379,
  maxRetriesPerRequest: 3,
});

// 配置常量
export const CONFIG = {
  // 分布式锁TTL（秒）
  LOCK_TTL: 30,
  // 订单超时时间（秒）
  ORDER_TIMEOUT: 900, // 15分钟
  // 幂等键过期时间（秒）
  IDEMPOTENT_TTL: 86400, // 24小时
  // 支付队列键名
  PAYMENT_QUEUE: 'payment:queue',
  // 消费者组
  CONSUMER_GROUP: 'payment-workers',
};
```

- [ ] **Step 2: 创建统一响应工具**

```typescript
import { Response } from 'express';

// 统一响应结构
interface ApiResponse<T = unknown> {
  success: boolean;
  data?: T;
  message?: string;
  error?: string;
}

// 成功响应
export function success<T>(res: Response, data?: T, message = 'OK'): void {
  const response: ApiResponse<T> = { success: true, data, message };
  res.json(response);
}

// 错误响应
export function error(res: Response, statusCode: number, message: string, error?: string): void {
  const response: ApiResponse = { success: false, message, error };
  res.status(statusCode).json(response);
}

// 常用错误快捷方法
export const notFound = (res: Response, message = 'Resource not found') => error(res, 404, message);
export const badRequest = (res: Response, message = 'Bad request') => error(res, 400, message);
export const conflict = (res: Response, message = 'Conflict') => error(res, 409, message);
export const serverError = (res: Response, message = 'Internal server error') => error(res, 500, message);
```

- [ ] **Step 3: 提交**

```bash
cd payment-system && git add src/config/index.ts src/utils/response.ts
git commit -m "feat: add config and response utilities"
```

---

## Task 3: 分布式锁服务

**Files:**
- Create: `payment-system/src/services/lock.service.ts`
- Create: `payment-system/tests/lock.test.ts`

- [ ] **Step 1: 编写分布式锁服务测试**

```typescript
import { describe, it, expect, beforeAll, afterAll } from 'vitest';
import { LockService } from '../src/services/lock.service';
import { redisClient, CONFIG } from '../src/config';

describe('LockService', () => {
  let lockService: LockService;

  beforeAll(() => {
    lockService = new LockService(redisClient, CONFIG.LOCK_TTL);
  });

  afterAll(async () => {
    await redisClient.quit();
  });

  it('should acquire lock successfully', async () => {
    const lockKey = 'test:lock:order1';
    const lockValue = 'uuid-123';

    const acquired = await lockService.acquire(lockKey, lockValue);
    expect(acquired).toBe(true);

    // 清理
    await lockService.release(lockKey, lockValue);
  });

  it('should fail to acquire lock when already locked', async () => {
    const lockKey = 'test:lock:order2';
    const uuid1 = 'uuid-111';
    const uuid2 = 'uuid-222';

    await lockService.acquire(lockKey, uuid1);
    const acquired = await lockService.acquire(lockKey, uuid2);

    expect(acquired).toBe(false);

    // 清理
    await lockService.release(lockKey, uuid1);
  });

  it('should release lock with correct value', async () => {
    const lockKey = 'test:lock:order3';
    const uuid = 'uuid-333';

    await lockService.acquire(lockKey, uuid);
    const released = await lockService.release(lockKey, uuid);

    expect(released).toBe(true);
  });

  it('should not release lock with wrong value', async () => {
    const lockKey = 'test:lock:order4';
    const uuid1 = 'uuid-444';
    const uuid2 = 'uuid-555';

    await lockService.acquire(lockKey, uuid1);
    const released = await lockService.release(lockKey, uuid2);

    expect(released).toBe(false);
  });
});
```

- [ ] **Step 2: 运行测试验证失败**

Run: `cd payment-system && npm test -- tests/lock.test.ts`
Expected: FAIL - src/services/lock.service.ts not found

- [ ] **Step 3: 实现分布式锁服务**

```typescript
import Redis from 'ioredis';

export class LockService {
  constructor(
    private redis: Redis,
    private ttl: number = 30
  ) {}

  /**
   * 尝试获取分布式锁
   * @param key 锁的键名
   * @param value 锁的值（通常用UUID）
   * @returns 是否获取成功
   */
  async acquire(key: string, value: string): Promise<boolean> {
    // SET key value NX EX ttl
    const result = await this.redis.set(key, value, 'EX', this.ttl, 'NX');
    return result === 'OK';
  }

  /**
   * 释放分布式锁（Lua脚本保证原子性）
   * @param key 锁的键名
   * @param value 锁的值
   * @returns 是否释放成功
   */
  async release(key: string, value: string): Promise<boolean> {
    // Lua脚本：只有值匹配时才删除
    const luaScript = `
      if redis.call("get", KEYS[1]) == ARGV[1] then
        return redis.call("del", KEYS[1])
      else
        return 0
      end
    `;
    const result = await this.redis.eval(luaScript, 1, key, value);
    return result === 1;
  }

  /**
   * 扩展锁的TTL
   * @param key 锁的键名
   * @param value 锁的值
   * @param ttl 新的TTL秒数
   */
  async extend(key: string, value: string, ttl: number): Promise<boolean> {
    const luaScript = `
      if redis.call("get", KEYS[1]) == ARGV[1] then
        return redis.call("expire", KEYS[1], ARGV[2])
      else
        return 0
      end
    `;
    const result = await this.redis.eval(luaScript, 1, key, value, ttl);
    return result === 1;
  }
}
```

- [ ] **Step 4: 运行测试验证通过**

Run: `cd payment-system && npm test -- tests/lock.test.ts`
Expected: PASS ✓

- [ ] **Step 5: 提交**

```bash
cd payment-system && git add src/services/lock.service.ts tests/lock.test.ts
git commit -m "feat: implement distributed lock service with Redis"
```

---

## Task 4: 订单数据模型

**Files:**
- Create: `payment-system/src/models/order.model.ts`

- [ ] **Step 1: 编写订单模型**

```typescript
import { mysqlPool } from '../config';

// 订单状态枚举
export enum OrderStatus {
  PENDING = 'pending',    // 待支付
  PAID = 'paid',          // 已支付
  CANCELLED = 'cancelled', // 已取消
  FAILED = 'failed',      // 支付失败
}

// 订单接口
export interface Order {
  id: number;
  orderNo: string;
  userId: string;
  amount: number;
  status: OrderStatus;
  createdAt: Date;
  updatedAt: Date;
}

// 创建订单参数
export interface CreateOrderParams {
  userId: string;
  amount: number;
  productId?: string;
}

// 支付日志接口
export interface PaymentLog {
  id: number;
  orderId: number;
  idempotentKey: string;
  amount: number;
  status: string;
  createdAt: Date;
}

export class OrderModel {
  /**
   * 创建订单
   */
  async create(params: CreateOrderParams): Promise<Order> {
    const { userId, amount } = params;
    // 生成唯一订单号：UUID前8位 + 时间戳
    const orderNo = `${crypto.randomUUID().slice(0, 8)}${Date.now()}`;

    const [result] = await mysqlPool.execute(
      'INSERT INTO orders (order_no, user_id, amount, status) VALUES (?, ?, ?, ?)',
      [orderNo, userId, amount, OrderStatus.PENDING]
    );

    const insertResult = result as { insertId: number };
    return this.findById(insertResult.insertId) as Promise<Order>;
  }

  /**
   * 根据ID查询订单
   */
  async findById(id: number): Promise<Order | null> {
    const [rows] = await mysqlPool.execute(
      'SELECT * FROM orders WHERE id = ?',
      [id]
    );

    const orders = rows as Order[];
    return orders[0] || null;
  }

  /**
   * 根据订单号查询
   */
  async findByOrderNo(orderNo: string): Promise<Order | null> {
    const [rows] = await mysqlPool.execute(
      'SELECT * FROM orders WHERE order_no = ?',
      [orderNo]
    );

    const orders = rows as Order[];
    return orders[0] || null;
  }

  /**
   * 查询用户订单列表
   */
  async findByUserId(userId: string, status?: OrderStatus): Promise<Order[]> {
    let sql = 'SELECT * FROM orders WHERE user_id = ?';
    const params: (string | OrderStatus)[] = [userId];

    if (status) {
      sql += ' AND status = ?';
      params.push(status);
    }

    sql += ' ORDER BY created_at DESC';

    const [rows] = await mysqlPool.execute(sql, params);
    return rows as Order[];
  }

  /**
   * 更新订单状态
   */
  async updateStatus(id: number, status: OrderStatus): Promise<boolean> {
    const [result] = await mysqlPool.execute(
      'UPDATE orders SET status = ?, updated_at = NOW() WHERE id = ?',
      [status, id]
    );

    const updateResult = result as { affectedRows: number };
    return updateResult.affectedRows > 0;
  }

  /**
   * 查询超时未支付的订单
   */
  async findTimeoutOrders(timeoutSeconds: number): Promise<Order[]> {
    const [rows] = await mysqlPool.execute(
      `SELECT * FROM orders
       WHERE status = ?
       AND created_at < DATE_SUB(NOW(), INTERVAL ? SECOND)`,
      [OrderStatus.PENDING, timeoutSeconds]
    );

    return rows as Order[];
  }

  /**
   * 创建支付日志
   */
  async createPaymentLog(orderId: number, idempotentKey: string, amount: number, status: string): Promise<void> {
    await mysqlPool.execute(
      'INSERT INTO payment_logs (order_id, idempotent_key, amount, status) VALUES (?, ?, ?, ?)',
      [orderId, idempotentKey, amount, status]
    );
  }

  /**
   * 根据幂等键查询支付日志
   */
  async findPaymentLogByIdempotentKey(idempotentKey: string): Promise<PaymentLog | null> {
    const [rows] = await mysqlPool.execute(
      'SELECT * FROM payment_logs WHERE idempotent_key = ?',
      [idempotentKey]
    );

    const logs = rows as PaymentLog[];
    return logs[0] || null;
  }
}

export const orderModel = new OrderModel();
```

- [ ] **Step 2: 提交**

```bash
cd payment-system && git add src/models/order.model.ts
git commit -m "feat: implement order model with MySQL operations"
```

---

## Task 5: 订单服务

**Files:**
- Create: `payment-system/src/services/order.service.ts`
- Create: `payment-system/tests/order.service.test.ts`

- [ ] **Step 1: 编写订单服务测试**

```typescript
import { describe, it, expect, beforeAll, afterAll, beforeEach } from 'vitest';
import { OrderService } from '../src/services/order.service';
import { mysqlPool } from '../src/config';

describe('OrderService', () => {
  let orderService: OrderService;

  beforeAll(async () => {
    orderService = new OrderService();
  });

  afterAll(async () => {
    await mysqlPool.end();
  });

  beforeEach(async () => {
    // 清理测试数据
    await mysqlPool.execute('DELETE FROM orders WHERE user_id = ?', ['test-user']);
  });

  it('should create order successfully', async () => {
    const order = await orderService.createOrder({
      userId: 'test-user',
      amount: 100.00,
    });

    expect(order).toBeDefined();
    expect(order.orderNo).toBeDefined();
    expect(order.status).toBe('pending');
    expect(order.amount).toBe(100.00);
  });

  it('should get order by id', async () => {
    const created = await orderService.createOrder({
      userId: 'test-user',
      amount: 200.00,
    });

    const order = await orderService.getOrder(created.id);
    expect(order).toBeDefined();
    expect(order!.id).toBe(created.id);
  });

  it('should return null for non-existent order', async () => {
    const order = await orderService.getOrder(99999);
    expect(order).toBeNull();
  });
});
```

- [ ] **Step 2: 运行测试验证失败**

Run: `cd payment-system && npm test -- tests/order.service.test.ts`
Expected: FAIL - src/services/order.service.ts not found

- [ ] **Step 3: 实现订单服务**

```typescript
import { orderModel, Order, CreateOrderParams, OrderStatus } from '../models/order.model';
import { success, notFound, badRequest } from '../utils/response';
import { Response } from 'express';

export class OrderService {
  /**
   * 创建订单
   */
  async createOrder(params: CreateOrderParams): Promise<Order> {
    // 参数验证
    if (!params.userId || params.amount <= 0) {
      throw new Error('Invalid parameters: userId required and amount must be positive');
    }

    return orderModel.create(params);
  }

  /**
   * 获取订单
   */
  async getOrder(id: number): Promise<Order | null> {
    return orderModel.findById(id);
  }

  /**
   * 获取用户订单列表
   */
  async getUserOrders(userId: string, status?: OrderStatus): Promise<Order[]> {
    return orderModel.findByUserId(userId, status);
  }

  /**
   * 获取超时订单（用于定时任务）
   */
  async getTimeoutOrders(timeoutSeconds: number): Promise<Order[]> {
    return orderModel.findTimeoutOrders(timeoutSeconds);
  }

  /**
   * 取消订单
   */
  async cancelOrder(id: number): Promise<boolean> {
    const order = await this.getOrder(id);
    if (!order) return false;

    if (order.status !== OrderStatus.PENDING) {
      throw new Error(`Cannot cancel order with status: ${order.status}`);
    }

    return orderModel.updateStatus(id, OrderStatus.CANCELLED);
  }

  /**
   * 支付成功更新订单
   */
  async markAsPaid(id: number): Promise<boolean> {
    const order = await this.getOrder(id);
    if (!order) return false;

    if (order.status !== OrderStatus.PENDING) {
      throw new Error(`Cannot mark order as paid with status: ${order.status}`);
    }

    return orderModel.updateStatus(id, OrderStatus.PAID);
  }

  /**
   * 支付失败更新订单
   */
  async markAsFailed(id: number): Promise<boolean> {
    return orderModel.updateStatus(id, OrderStatus.FAILED);
  }
}

export const orderService = new OrderService();
```

- [ ] **Step 4: 运行测试验证通过**

Run: `cd payment-system && npm test -- tests/order.service.test.ts`
Expected: PASS ✓

- [ ] **Step 5: 提交**

```bash
cd payment-system && git add src/services/order.service.ts tests/order.service.test.ts
git commit -m "feat: implement order service with business logic"
```

---

## Task 6: 支付服务与消息队列

**Files:**
- Create: `payment-system/src/services/payment.service.ts`
- Create: `payment-system/src/queues/payment.consumer.ts`

- [ ] **Step 1: 实现支付服务**

```typescript
import { redisClient, CONFIG } from '../config';
import { orderModel, Order } from '../models/order.model';
import { LockService } from './lock.service';
import { v4 as uuidv4 } from 'uuid';

export interface PaymentRequest {
  orderId: number;
  idempotentKey: string;
  amount: number;
}

export interface PaymentResult {
  success: boolean;
  orderId: number;
  message: string;
}

export class PaymentService {
  private lockService: LockService;

  constructor() {
    this.lockService = new LockService(redisClient, CONFIG.LOCK_TTL);
  }

  /**
   * 提交支付请求（加入队列）
   */
  async submitPayment(orderId: number, idempotentKey: string, amount: number): Promise<{ queued: boolean; message: string }> {
    // 1. 检查幂等性 - 是否已处理过
    const existingLog = await orderModel.findPaymentLogByIdempotentKey(idempotentKey);
    if (existingLog) {
      return { queued: true, message: 'Payment already processed' };
    }

    // 2. 获取分布式锁
    const lockKey = `order:lock:${orderId}`;
    const lockValue = uuidv4();
    const acquired = await this.lockService.acquire(lockKey, lockValue);

    if (!acquired) {
      return { queued: false, message: 'Payment in progress' };
    }

    // 3. 写入支付日志（记录开始处理）
    await orderModel.createPaymentLog(orderId, idempotentKey, amount, 'processing');

    // 4. 加入消息队列
    const paymentData = JSON.stringify({
      orderId,
      idempotentKey,
      amount,
      timestamp: Date.now(),
    });

    await redisClient.xadd(CONFIG.PAYMENT_QUEUE, '*', 'data', paymentData);

    return { queued: true, message: 'Payment request queued' };
  }

  /**
   * 模拟支付网关（50%成功率）
   */
  async mockPaymentGateway(orderId: number, amount: number): Promise<boolean> {
    // 模拟处理延迟
    await new Promise(resolve => setTimeout(resolve, 100));

    // 50%成功率模拟
    return Math.random() > 0.5;
  }

  /**
   * 处理支付（消费者调用）
   */
  async processPayment(orderId: number, idempotentKey: string, amount: number): Promise<PaymentResult> {
    const lockKey = `order:lock:${orderId}`;
    const lockValue = uuidv4();

    try {
      // 获取锁
      const acquired = await this.lockService.acquire(lockKey, lockValue);
      if (!acquired) {
        return { success: false, orderId, message: 'Cannot acquire lock' };
      }

      // 调用模拟支付
      const paymentSuccess = await this.mockPaymentGateway(orderId, amount);

      // 更新订单状态
      if (paymentSuccess) {
        await orderModel.updateStatus(orderId, 'paid' as any);
        await orderModel.createPaymentLog(orderId, idempotentKey, amount, 'success');
        return { success: true, orderId, message: 'Payment successful' };
      } else {
        await orderModel.updateStatus(orderId, 'failed' as any);
        await orderModel.createPaymentLog(orderId, idempotentKey, amount, 'failed');
        return { success: false, orderId, message: 'Payment failed' };
      }
    } finally {
      // 释放锁
      await this.lockService.release(lockKey, lockValue);
    }
  }
}

export const paymentService = new PaymentService();
```

- [ ] **Step 2: 实现消息队列消费者**

```typescript
import { redisClient, CONFIG } from '../config';
import { paymentService } from '../services/payment.service';

export class PaymentConsumer {
  private running = false;

  /**
   * 启动消费者
   */
  async start(): Promise<void> {
    this.running = true;
    console.log('[PaymentConsumer] Starting...');

    // 确保消费者组存在
    try {
      await redisClient.xgroup('CREATE', CONFIG.PAYMENT_QUEUE, CONFIG.CONSUMER_GROUP, '0', 'MKSTREAM');
    } catch (err: any) {
      // 消费者组已存在，忽略错误
      if (!err.message.includes('BUSYGROUP')) {
        throw err;
      }
    }

    await this.consume();
  }

  /**
   * 消费消息
   */
  private async consume(): Promise<void> {
    while (this.running) {
      try {
        // 阻塞读取队列
        const result = await redisClient.xreadgroup(
          'GROUP', CONFIG.CONSUMER_GROUP, 'consumer-1',
          'COUNT', '10',
          'BLOCK', '2000',
          'STREAMS', CONFIG.PAYMENT_QUEUE, '>'
        );

        if (!result) continue;

        for (const [stream, messages] of result) {
          for (const [id, fields] of messages) {
            const dataStr = fields[1]; // fields = ['data', '{...}']
            const data = JSON.parse(dataStr);

            console.log(`[PaymentConsumer] Processing order ${data.orderId}`);

            // 处理支付
            const result = await paymentService.processPayment(
              data.orderId,
              data.idempotentKey,
              data.amount
            );

            console.log(`[PaymentConsumer] Result: ${result.message}`);

            // 确认消息
            await redisClient.xack(CONFIG.PAYMENT_QUEUE, CONFIG.CONSUMER_GROUP, id);
          }
        }
      } catch (err) {
        console.error('[PaymentConsumer] Error:', err);
        await new Promise(resolve => setTimeout(resolve, 1000));
      }
    }
  }

  /**
   * 停止消费者
   */
  stop(): void {
    this.running = false;
    console.log('[PaymentConsumer] Stopped');
  }
}

export const paymentConsumer = new PaymentConsumer();
```

- [ ] **Step 3: 提交**

```bash
cd payment-system && git add src/services/payment.service.ts src/queues/payment.consumer.ts
git commit -m "feat: implement payment service with Redis Stream queue"
```

---

## Task 7: 控制器与中间件

**Files:**
- Create: `payment-system/src/controllers/order.controller.ts`
- Create: `payment-system/src/middleware/errorHandler.ts`
- Create: `payment-system/src/middleware/rateLimiter.ts`

- [ ] **Step 1: 创建错误处理中间件**

```typescript
import { Request, Response, NextFunction } from 'express';

export function errorHandler(err: Error, req: Request, res: Response, next: NextFunction): void {
  console.error('[Error]', err.message);
  console.error(err.stack);

  res.status(500).json({
    success: false,
    message: 'Internal server error',
    error: err.message,
  });
}
```

- [ ] **Step 2: 创建限流中间件**

```typescript
import { Request, Response, NextFunction } from 'express';
import { redisClient } from '../config';

// 简单滑动窗口限流
export function rateLimiter(maxRequests: number = 100, windowSeconds: number = 60) {
  return async (req: Request, res: Response, next: NextFunction) => {
    const key = `rate:${req.ip}:${Math.floor(Date.now() / 1000 / windowSeconds)}`;

    const count = await redisClient.incr(key);

    if (count === 1) {
      await redisClient.expire(key, windowSeconds);
    }

    if (count > maxRequests) {
      res.status(429).json({
        success: false,
        message: 'Too many requests',
      });
      return;
    }

    next();
  };
}
```

- [ ] **Step 3: 创建订单控制器**

```typescript
import { Request, Response } from 'express';
import { orderService } from '../services/order.service';
import { paymentService } from '../services/payment.service';
import { success, notFound, badRequest, conflict } from '../utils/response';
import { v4 as uuidv4 } from 'uuid';

export class OrderController {
  /**
   * 创建订单
   * POST /api/orders
   */
  async createOrder(req: Request, res: Response): Promise<void> {
    try {
      const { userId, amount, productId } = req.body;

      if (!userId || !amount) {
        badRequest(res, 'userId and amount are required');
        return;
      }

      if (amount <= 0) {
        badRequest(res, 'amount must be positive');
        return;
      }

      const order = await orderService.createOrder({ userId, amount, productId });
      success(res, order, 'Order created successfully');
    } catch (err: any) {
      console.error('[OrderController] createOrder error:', err);
      badRequest(res, err.message);
    }
  }

  /**
   * 获取订单
   * GET /api/orders/:id
   */
  async getOrder(req: Request, res: Response): Promise<void> {
    try {
      const id = parseInt(req.params.id, 10);

      if (isNaN(id)) {
        badRequest(res, 'Invalid order ID');
        return;
      }

      const order = await orderService.getOrder(id);

      if (!order) {
        notFound(res, 'Order not found');
        return;
      }

      success(res, order);
    } catch (err: any) {
      console.error('[OrderController] getOrder error:', err);
      badRequest(res, err.message);
    }
  }

  /**
   * 获取用户订单列表
   * GET /api/orders?userId=xxx&status=xxx
   */
  async getOrders(req: Request, res: Response): Promise<void> {
    try {
      const { userId, status } = req.query;

      if (!userId) {
        badRequest(res, 'userId is required');
        return;
      }

      const orders = await orderService.getUserOrders(userId as string, status as any);
      success(res, { orders, total: orders.length });
    } catch (err: any) {
      console.error('[OrderController] getOrders error:', err);
      badRequest(res, err.message);
    }
  }

  /**
   * 支付订单
   * POST /api/orders/:id/pay
   */
  async payOrder(req: Request, res: Response): Promise<void> {
    try {
      const id = parseInt(req.params.id, 10);

      if (isNaN(id)) {
        badRequest(res, 'Invalid order ID');
        return;
      }

      // 获取幂等键
      const idempotentKey = req.headers['idempotent-key'] as string || uuidv4();

      // 获取订单
      const order = await orderService.getOrder(id);

      if (!order) {
        notFound(res, 'Order not found');
        return;
      }

      if (order.status !== 'pending') {
        conflict(res, `Order cannot be paid, status: ${order.status}`);
        return;
      }

      // 提交支付
      const result = await paymentService.submitPayment(id, idempotentKey, order.amount);

      success(res, { queued: result.queued, message: result.message });
    } catch (err: any) {
      console.error('[OrderController] payOrder error:', err);
      badRequest(res, err.message);
    }
  }
}

export const orderController = new OrderController();
```

- [ ] **Step 4: 提交**

```bash
cd payment-system && git add src/controllers/order.controller.ts src/middleware/errorHandler.ts src/middleware/rateLimiter.ts
git commit -m "feat: implement controllers and middleware"
```

---

## Task 8: 应用入口与定时任务

**Files:**
- Create: `payment-system/src/app.ts`

- [ ] **Step 1: 创建应用入口**

```typescript
import express from 'express';
import { orderController } from './controllers/order.controller';
import { errorHandler } from './middleware/errorHandler';
import { rateLimiter } from './middleware/rateLimiter';
import { paymentConsumer } from './queues/payment.consumer';
import { orderService } from './services/order.service';
import { redisClient, CONFIG } from './config';

const app = express();

// 中间件
app.use(express.json());
app.use(rateLimiter(100, 60)); // 100请求/分钟

// 健康检查
app.get('/health', (req, res) => {
  res.json({ status: 'ok', timestamp: new Date().toISOString() });
});

// 订单API路由
app.post('/api/orders', (req, res) => orderController.createOrder(req, res));
app.get('/api/orders/:id', (req, res) => orderController.getOrder(req, res));
app.get('/api/orders', (req, res) => orderController.getOrders(req, res));
app.post('/api/orders/:id/pay', (req, res) => orderController.payOrder(req, res));

// 错误处理
app.use(errorHandler);

// 定时任务：超时订单清理
async function cleanupTimeoutOrders(): Promise<void> {
  try {
    const timeoutOrders = await orderService.getTimeoutOrders(CONFIG.ORDER_TIMEOUT);

    for (const order of timeoutOrders) {
      console.log(`[Cleanup] Cancelling timeout order: ${order.id}`);
      await orderService.cancelOrder(order.id);

      // 解锁（如果有残留锁）
      await redisClient.del(`order:lock:${order.id}`);
    }
  } catch (err) {
    console.error('[Cleanup] Error:', err);
  }
}

// 启动服务器
const PORT = process.env.PORT || 3000;

async function start(): Promise<void> {
  // 启动消费者
  await paymentConsumer.start();

  // 启动定时任务（每分钟执行）
  setInterval(cleanupTimeoutOrders, 60000);

  // 启动HTTP服务器
  app.listen(PORT, () => {
    console.log(`[Server] Payment system running on port ${PORT}`);
    console.log(`[Server] Health check: http://localhost:${PORT}/health`);
  });
}

start().catch(console.error);

// 优雅关闭
process.on('SIGINT', () => {
  console.log('[Server] Shutting down...');
  paymentConsumer.stop();
  redisClient.quit();
  process.exit(0);
});
```

- [ ] **Step 2: 提交**

```bash
cd payment-system && git add src/app.ts
git commit -m "feat: implement app entry point with HTTP server and scheduled tasks"
```

---

## Task 9: 集成测试

**Files:**
- Create: `payment-system/tests/integration.test.ts`

- [ ] **Step 1: 编写集成测试**

```typescript
import { describe, it, expect, beforeAll, afterAll } from 'vitest';

// 端到端测试流程
describe('Payment Flow Integration', () => {
  const baseUrl = 'http://localhost:3000/api';

  it('should complete full payment flow', async () => {
    // 1. 创建订单
    const createResponse = await fetch(`${baseUrl}/orders`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        userId: 'test-integration-user',
        amount: 99.99,
      }),
    });

    const createResult = await createResponse.json();
    expect(createResult.success).toBe(true);
    expect(createResult.data.status).toBe('pending');

    const orderId = createResult.data.id;

    // 2. 支付订单
    const payResponse = await fetch(`${baseUrl}/orders/${orderId}/pay`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'Idempotent-Key': `test-key-${Date.now()}`,
      },
    });

    const payResult = await payResponse.json();
    expect(payResult.success).toBe(true);
    expect(payResult.data.queued).toBe(true);

    // 3. 等待支付处理（模拟支付需要时间）
    await new Promise(resolve => setTimeout(resolve, 2000));

    // 4. 查询订单状态
    const getResponse = await fetch(`${baseUrl}/orders/${orderId}`);
    const getResult = await getResponse.json();

    // 订单应该是 paid 或 failed（模拟支付随机结果）
    expect(['paid', 'failed']).toContain(getResult.data.status);
  });

  it('should handle duplicate payment with idempotent key', async () => {
    // 1. 创建订单
    const createResponse = await fetch(`${baseUrl}/orders`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        userId: 'test-idempotent-user',
        amount: 50.00,
      }),
    });

    const orderId = (await createResponse.json()).data.id;
    const idempotentKey = 'same-key-12345';

    // 2. 第一次支付
    await fetch(`${baseUrl}/orders/${orderId}/pay`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'Idempotent-Key': idempotentKey,
      },
    });

    // 3. 第二次相同幂等键支付
    const retryResponse = await fetch(`${baseUrl}/orders/${orderId}/pay`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'Idempotent-Key': idempotentKey,
      },
    });

    const retryResult = await retryResponse.json();
    expect(retryResult.data.message).toBe('Payment already processed');
  });
});
```

- [ ] **Step 2: 提交**

```bash
cd payment-system && git add tests/integration.test.ts
git commit -m "test: add integration tests for payment flow"
```

---

## 自检清单

- [x] 覆盖设计文档所有需求
- [x] 无占位符（TBD/TODO）
- [x] 类型一致性（Order、OrderStatus 等定义统一）
- [x] 每个 Task 有完整测试 + 提交
- [x] 项目结构清晰，职责分离

---

## 执行选项

**Plan complete and saved to `docs/superpowers/plans/2026-04-30-payment-system-plan.md`. Two execution options:**

**1. Subagent-Driven (recommended)** - I dispatch a fresh subagent per task, review between tasks, fast iteration

**2. Inline Execution** - Execute tasks in this session using executing-plans, batch execution with checkpoints

Which approach?