# SBPK_shop - 赛博朋克风格电商网站 项目计划

## 一、项目概述

SBPK_shop 是一个赛博朋克（Cyberpunk）风格的电子商务平台，采用 Java 技术栈开发，提供沉浸式的未来科技购物体验。网站以深色主题为基调，搭配霓虹光效、故障艺术（Glitch Art）和全息投影风格UI，打造独具特色的赛博朋克电商体验。

## 二、核心功能需求

### 2.1 用户模块
- 用户注册/登录（JWT认证）
- 个人信息管理
- 收货地址管理
- 用户等级与积分系统

### 2.2 商品模块
- 商品分类浏览
- 商品列表（分页、筛选、排序）
- 商品详情展示
- 商品搜索（关键字搜索）
- 商品评价系统

### 2.3 购物车模块
- 添加/删除商品
- 修改商品数量
- 购物车结算
- 选中/取消选中商品

### 2.4 订单模块
- 创建订单
- 订单列表查看
- 订单详情查看
- 订单状态管理（待付款、已付款、已发货、已完成、已取消）
- 模拟支付

### 2.5 前端展示
- 赛博朋克风格首页
- 霓虹光效导航栏
- 商品卡片悬浮特效
- 故障艺术动画效果
- 全息投影风格商品展示
- 深色主题全局UI

## 三、技术方案

### 3.1 技术栈

| 层级 | 技术 | 说明 |
|------|------|------|
| 后端框架 | Spring Boot 3.2 | 主框架 |
| 持久层 | MyBatis-Plus | ORM框架 |
| 数据库 | MySQL 8.0 | 关系型数据库 |
| 缓存 | Redis | 会话缓存、热点数据 |
| 认证 | Spring Security + JWT | 安全认证 |
| API文档 | Swagger/Knife4j | 接口文档 |
| 前端 | Thymeleaf + CSS3 + JavaScript | 服务端渲染+交互 |
| 构建工具 | Maven | 项目构建 |

### 3.2 项目架构

```
SBPK_shop/
├── src/
│   ├── main/
│   │   ├── java/com/sbpk/shop/
│   │   │   ├── config/          # 配置类
│   │   │   ├── controller/      # 控制层
│   │   │   ├── service/         # 服务层
│   │   │   │   └── impl/        # 服务实现
│   │   │   ├── mapper/          # 数据访问层
│   │   │   ├── entity/          # 实体类
│   │   │   ├── dto/             # 数据传输对象
│   │   │   ├── vo/              # 视图对象
│   │   │   ├── common/          # 公共组件
│   │   │   │   ├── result/      # 统一返回结果
│   │   │   │   ├── exception/   # 全局异常处理
│   │   │   │   └── constant/    # 常量定义
│   │   │   └── util/            # 工具类
│   │   └── resources/
│   │       ├── mapper/          # MyBatis XML映射
│   │       ├── static/          # 静态资源
│   │       │   ├── css/         # 样式文件(赛博朋克主题)
│   │       │   ├── js/          # JavaScript脚本
│   │       │   └── images/      # 图片资源
│   │       ├── templates/       # Thymeleaf模板
│   │       └── application.yml  # 配置文件
│   └── test/                    # 测试代码
├── sql/                         # 数据库脚本
├── pom.xml                      # Maven配置
├── CLAUDE.md                    # 编码规范
└── plan.md                      # 项目计划
```

### 3.3 数据库设计

#### 用户表 (t_user)
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键 |
| username | VARCHAR(50) | 用户名 |
| password | VARCHAR(100) | 密码(加密) |
| nickname | VARCHAR(50) | 昵称 |
| email | VARCHAR(100) | 邮箱 |
| phone | VARCHAR(20) | 手机号 |
| avatar | VARCHAR(255) | 头像 |
| level | INT | 用户等级 |
| points | INT | 积分 |
| status | TINYINT | 状态(0禁用/1启用) |
| create_time | DATETIME | 创建时间 |
| update_time | DATETIME | 更新时间 |

#### 商品分类表 (t_category)
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键 |
| name | VARCHAR(50) | 分类名称 |
| parent_id | BIGINT | 父分类ID |
| sort_order | INT | 排序 |
| icon | VARCHAR(255) | 图标 |
| status | TINYINT | 状态 |
| create_time | DATETIME | 创建时间 |
| update_time | DATETIME | 更新时间 |

#### 商品表 (t_product)
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键 |
| name | VARCHAR(200) | 商品名称 |
| description | TEXT | 商品描述 |
| price | DECIMAL(10,2) | 价格 |
| original_price | DECIMAL(10,2) | 原价 |
| stock | INT | 库存 |
| sales | INT | 销量 |
| category_id | BIGINT | 分类ID |
| main_image | VARCHAR(255) | 主图 |
| sub_images | VARCHAR(1000) | 子图 |
| detail | TEXT | 详情(富文本) |
| status | TINYINT | 状态(0下架/1上架) |
| is_hot | TINYINT | 是否热销 |
| is_new | TINYINT | 是否新品 |
| create_time | DATETIME | 创建时间 |
| update_time | DATETIME | 更新时间 |

#### 购物车表 (t_cart_item)
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键 |
| user_id | BIGINT | 用户ID |
| product_id | BIGINT | 商品ID |
| quantity | INT | 数量 |
| selected | TINYINT | 是否选中 |
| create_time | DATETIME | 创建时间 |
| update_time | DATETIME | 更新时间 |

#### 订单表 (t_order)
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键 |
| order_no | VARCHAR(64) | 订单号 |
| user_id | BIGINT | 用户ID |
| total_amount | DECIMAL(10,2) | 总金额 |
| pay_amount | DECIMAL(10,2) | 实付金额 |
| status | TINYINT | 订单状态 |
| pay_time | DATETIME | 支付时间 |
| delivery_time | DATETIME | 发货时间 |
| receive_time | DATETIME | 收货时间 |
| close_time | DATETIME | 关闭时间 |
| receiver_name | VARCHAR(50) | 收货人 |
| receiver_phone | VARCHAR(20) | 收货电话 |
| receiver_address | VARCHAR(255) | 收货地址 |
| remark | VARCHAR(500) | 备注 |
| create_time | DATETIME | 创建时间 |
| update_time | DATETIME | 更新时间 |

#### 订单项表 (t_order_item)
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键 |
| order_id | BIGINT | 订单ID |
| product_id | BIGINT | 商品ID |
| product_name | VARCHAR(200) | 商品名称 |
| product_image | VARCHAR(255) | 商品图片 |
| price | DECIMAL(10,2) | 购买价格 |
| quantity | INT | 购买数量 |
| total_price | DECIMAL(10,2) | 小计 |

#### 收货地址表 (t_address)
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键 |
| user_id | BIGINT | 用户ID |
| receiver_name | VARCHAR(50) | 收货人 |
| receiver_phone | VARCHAR(20) | 电话 |
| province | VARCHAR(20) | 省 |
| city | VARCHAR(20) | 市 |
| district | VARCHAR(20) | 区 |
| detail | VARCHAR(255) | 详细地址 |
| is_default | TINYINT | 是否默认 |
| create_time | DATETIME | 创建时间 |
| update_time | DATETIME | 更新时间 |

#### 商品评价表 (t_review)
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键 |
| product_id | BIGINT | 商品ID |
| user_id | BIGINT | 用户ID |
| rating | TINYINT | 评分(1-5) |
| content | VARCHAR(500) | 评价内容 |
| images | VARCHAR(1000) | 评价图片 |
| status | TINYINT | 状态 |
| create_time | DATETIME | 创建时间 |

### 3.4 API设计

#### 用户相关
- POST   /api/user/register     - 用户注册
- POST   /api/user/login        - 用户登录
- GET    /api/user/info         - 获取用户信息
- PUT    /api/user/info         - 更新用户信息

#### 商品相关
- GET    /api/product/list      - 商品列表
- GET    /api/product/{id}      - 商品详情
- GET    /api/product/search    - 商品搜索
- GET    /api/category/list     - 分类列表

#### 购物车相关
- GET    /api/cart/list         - 购物车列表
- POST   /api/cart/add          - 添加到购物车
- PUT    /api/cart/update       - 更新购物车项
- DELETE /api/cart/delete/{id}  - 删除购物车项

#### 订单相关
- POST   /api/order/create      - 创建订单
- GET    /api/order/list        - 订单列表
- GET    /api/order/{id}        - 订单详情
- PUT    /api/order/cancel/{id} - 取消订单
- PUT    /api/order/pay/{id}    - 模拟支付

#### 地址相关
- GET    /api/address/list      - 地址列表
- POST   /api/address/add       - 添加地址
- PUT    /api/address/update     - 更新地址
- DELETE /api/address/delete/{id} - 删除地址

#### 评价相关
- GET    /api/review/list/{productId} - 商品评价列表
- POST   /api/review/add        - 添加评价

### 3.5 赛博朋克UI设计要点

#### 配色方案
- 主背景: #0a0a1a (深蓝黑)
- 次背景: #1a1a2e (暗紫蓝)
- 主色调: #00f0ff (霓虹青)
- 强调色: #ff00ff (霓虹粉)
- 警告色: #ff6600 (霓虹橙)
- 成功色: #00ff41 (矩阵绿)
- 文字色: #e0e0ff (冷白)
- 次文字: #8888aa (暗紫灰)

#### 视觉特效
- 霓虹发光边框 (box-shadow + text-shadow)
- 故障文字动画 (CSS Glitch Effect)
- 扫描线覆盖效果 (Scanline Overlay)
- 全息投影渐变 (Holographic Gradient)
- 矩阵雨背景动画 (Matrix Rain)
- 卡片悬浮光效 (Hover Glow)
- 打字机效果文字 (Typewriter Text)

## 四、实施计划

### 阶段一：项目基础搭建
1. 创建Maven项目，配置pom.xml依赖
2. 配置application.yml
3. 创建数据库和表结构
4. 搭建项目包结构
5. 编写公共组件(统一返回结果、全局异常处理、常量)

### 阶段二：后端核心功能
6. 编写实体类(Entity)
7. 编写Mapper层
8. 编写Service层
9. 编写Controller层
10. 配置Spring Security + JWT认证
11. 配置Swagger接口文档

### 阶段三：赛博朋克前端
12. 编写赛博朋克主题CSS样式
13. 编写公共JavaScript
14. 编写页面模板(首页、商品列表、商品详情、购物车、订单、个人中心)
15. 编写前端交互逻辑

### 阶段四：整合测试
16. 初始化测试数据
17. 功能联调测试

## 五、项目亮点

1. **沉浸式赛博朋克体验** - 全站深色主题配合霓虹光效，打造未来科技感购物环境
2. **JWT无状态认证** - 安全高效的用户认证机制
3. **RESTful API设计** - 规范的接口设计，前后端分离友好
4. **统一异常处理** - 优雅的错误处理机制
5. **MyBatis-Plus** - 简化CRUD操作，提高开发效率
