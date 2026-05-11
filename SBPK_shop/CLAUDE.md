# SBPK_shop Java项目编码规范

## 项目概述
SBPK_shop是一个赛博朋克风格的电商网站，基于Spring Boot 3.2 + MyBatis-Plus + MySQL + Redis开发。
所有代码生成必须严格遵循以下规范。

## 一、Java编码规范

### 1.1 命名规范
- **类名**: UpperCamelCase，如 `UserController`、`ProductServiceImpl`
- **方法名**: lowerCamelCase，如 `getById`、`listByCategory`
- **常量**: UPPER_SNAKE_CASE，如 `MAX_PAGE_SIZE`、`ORDER_STATUS_PAID`
- **变量名**: lowerCamelCase，如 `userId`、`orderNo`
- **包名**: 全小写，如 `com.sbpk.shop.controller`
- **Entity类**: 与表名对应，去掉`t_`前缀并转驼峰，如表`t_user`对应`User`
- **Mapper接口**: 以`Mapper`结尾，如`UserMapper`
- **Service接口**: 以`Service`结尾，如`UserService`
- **Service实现**: 以`ServiceImpl`结尾，如`UserServiceImpl`
- **Controller**: 以`Controller`结尾，如`UserController`
- **DTO**: 以`DTO`结尾，如`UserLoginDTO`
- **VO**: 以`VO`结尾，如`ProductVO`

### 1.2 代码格式
- 缩进: 4个空格
- 行宽: 不超过120字符
- 大括号: 左大括号不换行(K&R风格)
- 类/方法之间空一行
- 变量声明与使用之间不留空行
- 使用空行分隔逻辑块

### 1.3 注释规范
- 类注释: 使用Javadoc，说明类的用途
- 方法注释: 公共方法使用Javadoc，说明参数和返回值
- 行内注释: 使用`//`，仅在逻辑复杂时添加
- 不写无意义的注释，不翻译代码本身
- 数据库字段必须有注释

### 1.4 异常处理
- 使用项目自定义异常类`BusinessException`
- 业务逻辑异常抛出`BusinessException`，携带错误码和消息
- 不允许捕获异常后忽略(e catch空块)
- Controller层不处理异常，由全局异常处理器统一处理
- 校验参数使用`@Valid`注解 + BindingResult

### 1.5 日志规范
- 使用SLF4J + Logback
- Logger声明: `private static final Logger log = LoggerFactory.getLogger(ClassName.class);`
- 或使用Lombok: `@Slf4j`
- 关键业务操作记录INFO日志
- 异常记录ERROR日志，包含异常堆栈
- 禁止使用`System.out.println`

## 二、Spring Boot规范

### 2.1 分层规范
- **Controller**: 仅做参数接收、校验、调用Service、返回结果。不含业务逻辑
- **Service**: 业务逻辑层，事务控制在此层。接口+实现分离
- **Mapper**: 数据访问层，继承MyBatis-Plus的`BaseMapper`
- **Entity**: 与数据库表对应，使用MyBatis-Plus注解
- **DTO**: 接收前端参数的对象
- **VO**: 返回给前端的对象

### 2.2 Controller规范
```java
@RestController
@RequestMapping("/api/product")
@Slf4j
public class ProductController {
    @Autowired
    private ProductService productService;

    @GetMapping("/list")
    public Result<PageResult<ProductVO>> list(@Valid ProductQueryDTO queryDTO) {
        return Result.success(productService.list(queryDTO));
    }
}
```
- 所有接口统一返回`Result<T>`对象
- RESTful风格URL，名词复数形式
- GET查询、POST新增、PUT修改、DELETE删除
- 参数校验使用`@Valid`

### 2.3 Service规范
```java
public interface ProductService extends IService<Product> {
    PageResult<ProductVO> list(ProductQueryDTO queryDTO);
}

@Service
@Slf4j
public class ProductServiceImpl extends ServiceImpl<ProductMapper, Product> implements ProductService {
    // 实现
}
```
- 接口继承`IService<T>`，实现类继承`ServiceImpl<M, T>`
- 事务注解`@Transactional`加在需要事务的方法上
- 只读操作使用`@Transactional(readOnly = true)`

### 2.4 Entity规范
```java
@Data
@TableName("t_product")
public class Product {
    @TableId(type = IdType.AUTO)
    private Long id;

    private String name;
    private BigDecimal price;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
```
- 使用Lombok简化代码(`@Data`、`@Getter`、`@Setter`等)
- 表名使用`@TableName`指定
- 主键使用`@TableId(type = IdType.AUTO)`
- 时间字段使用`@TableField(fill = FieldFill.INSERT)`自动填充

## 三、数据库规范

### 3.1 表设计
- 表名: `t_`前缀 + 小写下划线，如`t_user`、`t_product`
- 字段名: 小写下划线，如`user_name`、`create_time`
- 每张表必须有`id`(BIGINT自增主键)、`create_time`、`update_time`
- 金额字段使用`DECIMAL(10,2)`，不用FLOAT/DOUBLE
- 状态字段使用`TINYINT`
- 字符串使用`VARCHAR`，长文本使用`TEXT`
- 逻辑删除字段: `deleted` (TINYINT, 0未删除/1已删除)

### 3.2 SQL脚本
- SQL文件放在项目根目录`sql/`文件夹下
- 文件命名: `schema.sql`(建表)、`data.sql`(初始数据)
- SQL关键字大写，表名/字段名小写
- 每条SQL语句以分号结尾

## 四、前端规范

### 4.1 模板规范(Thymeleaf)
- 使用Thymeleaf标准表达式: `th:text`、`th:href`、`th:src`
- 片段抽取: 公共部分(头部、尾部)使用`th:fragment`和`th:replace`
- 变量使用`th:object`和`th:field`绑定表单

### 4.2 CSS规范
- 赛博朋克主题变量定义在`:root`中
- 类名使用BEM命名: `.block__element--modifier`
- 动画效果封装为独立class
- 响应式布局使用CSS Grid + Flexbox
- 所有颜色引用CSS变量，不硬编码

### 4.3 JavaScript规范
- 使用ES6+语法(const/let, 箭头函数, 模板字符串)
- API请求封装为统一函数
- DOM操作使用原生JS，不引入jQuery
- 事件绑定使用`addEventListener`
- 异步操作使用`async/await` + `fetch`

## 五、安全规范

- 密码使用BCrypt加密存储
- JWT Token有效期: 访问令牌2小时
- 所有API接口(除登录注册)需要认证
- SQL注入防护: 使用MyBatis-Plus参数绑定，不拼接SQL
- XSS防护: 输入过滤 + 输出转义
- CSRF防护: 使用JWT无状态认证天然防护
- 敏感信息(密码、Token)不记录到日志

## 六、Git规范

- 提交信息格式: `<type>: <subject>`
- type: feat(新功能)/fix(修复)/docs(文档)/style(样式)/refactor(重构)/test(测试)
- 示例: `feat: 添加用户登录功能`
- 不提交IDE配置、编译产物、敏感信息

## 七、依赖版本规范

- Spring Boot: 3.2.x
- MyBatis-Plus: 3.5.x
- MySQL Connector: 8.0.x
- Java版本: 17+
- Lombok: 最新稳定版

## 八、赛博朋克主题UI规范

### 8.1 配色方案
```css
:root {
  /* 主背景 */
  --cyber-bg-primary: #0a0a1a;
  --cyber-bg-secondary: #1a1a2e;
  --cyber-bg-card: rgba(26, 26, 46, 0.8);
  
  /* 霓虹光效 */
  --cyber-neon-blue: #00f0ff;
  --cyber-neon-pink: #ff00ff;
  --cyber-neon-orange: #ff6600;
  --cyber-neon-green: #00ff41;
  --cyber-neon-yellow: #ffff00;
  
  /* 文字 */
  --cyber-text-primary: #e0e0ff;
  --cyber-text-secondary: #8888aa;
  --cyber-text-disabled: #666688;
  
  /* 边框 */
  --cyber-border-primary: rgba(0, 240, 255, 0.3);
  --cyber-border-hover: rgba(0, 240, 255, 0.6);
  
  /* 阴影 */
  --cyber-shadow-blue: 0 0 20px rgba(0, 240, 255, 0.5);
  --cyber-shadow-pink: 0 0 20px rgba(255, 0, 255, 0.5);
  --cyber-shadow-green: 0 0 20px rgba(0, 255, 65, 0.5);
}
```

### 8.2 视觉效果
- **霓虹边框**: 使用`box-shadow`创建发光效果
- **故障效果**: 使用CSS `::before`/`::after`伪元素创建Glitch效果
- **扫描线**: 使用线性渐变覆盖背景创建扫描线效果
- **矩阵雨**: 使用Canvas绘制动态Matrix背景
- **悬浮光效**: 鼠标悬停时添加发光边框
- **打字机效果**: 使用`animation`实现字符逐个显示

### 8.3 组件样式
```css
/* 霓虹按钮 */
.cyber-btn {
  background: transparent;
  border: 2px solid var(--cyber-neon-blue);
  color: var(--cyber-neon-blue);
  padding: 8px 24px;
  position: relative;
  overflow: hidden;
  transition: all 0.3s ease;
}

.cyber-btn:hover {
  box-shadow: var(--cyber-shadow-blue);
  color: white;
}

/* 故障文字 */
.glitch-text {
  position: relative;
  color: var(--cyber-neon-pink);
  text-shadow: 2px 2px 0 var(--cyber-neon-blue);
}

.glitch-text::before,
.glitch-text::after {
  content: attr(data-text);
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
}

.glitch-text::before {
  animation: glitch-1 0.3s infinite;
  color: var(--cyber-neon-blue);
  z-index: -1;
}

.glitch-text::after {
  animation: glitch-2 0.3s infinite;
  color: var(--cyber-neon-orange);
  z-index: -2;
}

@keyframes glitch-1 {
  0%, 100% { clip-path: inset(0 0 0 0); transform: translate(0); }
  20% { clip-path: inset(20% 0 30% 0); transform: translate(-2px, 2px); }
  40% { clip-path: inset(50% 0 20% 0); transform: translate(2px, -2px); }
  60% { clip-path: inset(10% 0 60% 0); transform: translate(-1px, 1px); }
  80% { clip-path: inset(80% 0 5% 0); transform: translate(1px, -1px); }
}

/* 网格背景 */
.grid-background {
  background-image: 
    linear-gradient(rgba(0, 240, 255, 0.1) 1px, transparent 1px),
    linear-gradient(90deg, rgba(0, 240, 255, 0.1) 1px, transparent 1px);
  background-size: 50px 50px;
}
```

### 8.4 JavaScript交互效果
```javascript
// 扫描线效果
function createScanlines() {
  const scanlines = document.createElement('div');
  scanlines.className = 'scanlines';
  scanlines.style.cssText = `
    position: fixed;
    top: 0;
    left: 0;
    width: 100%;
    height: 100%;
    pointer-events: none;
    background: linear-gradient(
      to bottom,
      transparent 0%,
      rgba(0, 0, 0, 0.1) 50%,
      transparent 100%
    );
    background-size: 100% 4px;
    animation: scanlines 8s linear infinite;
  `;
  document.body.appendChild(scanlines);
}

// 矩阵雨背景
class MatrixRain {
  constructor(canvas) {
    this.canvas = canvas;
    this.ctx = canvas.getContext('2d');
    this.fontSize = 14;
    this.columns = canvas.width / this.fontSize;
    this.drops = new Array(this.columns).fill(1);
  }
  
  draw() {
    this.ctx.fillStyle = 'rgba(10, 10, 26, 0.05)';
    this.ctx.fillRect(0, 0, this.canvas.width, this.canvas.height);
    
    this.ctx.fillStyle = '#00f0ff';
    this.ctx.font = `${this.fontSize}px monospace`;
    
    for (let i = 0; i < this.drops.length; i++) {
      const text = String.fromCharCode(Math.random() * 128);
      this.ctx.fillText(text, i * this.fontSize, this.drops[i] * this.fontSize);
      
      if (this.drops[i] * this.fontSize > this.canvas.height && Math.random() > 0.975) {
        this.drops[i] = 0;
      }
      this.drops[i]++;
    }
  }
}
```

## 九、性能优化

### 9.1 数据库优化
- 合理使用索引，但不过度创建
- 避免N+1查询，使用JOIN或IN查询
- 大数据查询使用分页
- 常用数据使用Redis缓存

### 9.2 前端优化
- 图片懒加载
- CSS和JS文件压缩合并
- 使用CDN加速资源加载
- 关键CSS内联，非关键CSS异步加载
- 组件按需加载

### 9.3 缓存策略
- Redis缓存热点数据
- 使用`@Cacheable`注解缓存查询结果
- 合理设置缓存过期时间
- 缓存击穿防护：互斥锁
- 缓存雪崩防护：随机过期时间