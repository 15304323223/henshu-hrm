# 衡枢人力资源系统 · hengshu-hrm

一个可直接运行的 HRM 后端：**员工 / 部门 / 考勤 / 绩效 / 薪资** 五个模块，覆盖统一返回、全局异常、分页、逻辑删除、乐观锁、审计字段自动填充和 JWT 鉴权。

> 一句话价值：不是脚手架截图，是 `mvn spring-boot:run` 就能打开 Swagger 点着调的完整后端，HC 场景下的工程规范全部落地。

## 技术栈

| 层次 | 选型 | 说明 |
|---|---|---|
| 运行时 | JDK 17 | Spring Boot 3 的最低要求 |
| 框架 | Spring Boot 3.2.12 | Web / Validation / Actuator |
| 持久层 | MyBatis-Plus 3.5.7 | 分页插件、乐观锁插件、逻辑删除、自动填充 |
| 数据库 | MySQL 8（生产）/ H2（demo） | demo 用 H2 的 `MODE=MySQL`，SQL 几乎无需改写 |
| 鉴权 | JWT（jjwt 0.12.6）+ 拦截器 | 不用 Spring Security 过滤器链，登录逻辑自己掌控 |
| 文档 | springdoc-openapi 2.5.0 | Swagger UI 直接调试 |
| 构建 | Maven | 单模块，包结构按业务域拆分 |

## 架构与请求链路

```mermaid
flowchart LR
    Client[前端 / Swagger] -->|Authorization: Bearer token| Filter[Spring MVC]
    Filter --> Interceptor[TokenInterceptor<br/>白名单 + JWT 解析]
    Interceptor --> Context[LoginUserContext<br/>ThreadLocal]
    Context --> Controller[Controller<br/>参数校验 / 统一返回]
    Controller --> Service[Service<br/>业务规则 / 事务]
    Service --> Mapper[Mapper<br/>MyBatis-Plus]
    Mapper --> DB[(MySQL / H2)]
    Service -.异常.-> Handler[GlobalExceptionHandler]
    Controller -.异常.-> Handler
```

分层约定：

```
cn.hengshu.hrm
├── framework/            基础设施（与业务无关，可整体复用）
│   ├── common            CommonResult / PageResult / PageParam
│   ├── exception         ServiceException / CommonResultCode / 全局异常处理
│   ├── mybatis           BaseDO / 自动填充 / 插件配置
│   ├── security          JWT、拦截器、登录上下文、BCrypt
│   └── swagger           OpenAPI 配置
└── module/               业务域，每个域自带 controller / service / dal
    ├── auth              登录与令牌
    ├── system            sys_user
    ├── dept              部门树
    ├── employee          员工
    ├── attendance        打卡与月度统计
    ├── performance       考核单 + 指标 + 加权算分
    └── salary            薪资项
```

## 快速开始

前置：JDK 17、Maven 3.9+。

```bash
git clone https://github.com/15304323223/henshu-hrm.git
cd henshu-hrm
mvn spring-boot:run
```

默认激活 `demo` profile，使用 **H2 内存库**，启动即有部门和员工示例数据，无需安装数据库。

| 入口 | 地址 |
|---|---|
| Swagger UI | http://localhost:8080/swagger-ui.html |
| OpenAPI JSON | http://localhost:8080/v3/api-docs |
| H2 控制台 | http://localhost:8080/h2-console （JDBC URL：`jdbc:h2:mem:hrm`，用户 `sa`，密码空） |
| 健康检查 | http://localhost:8080/actuator/health |

演示账号：`admin` / `admin123`（启动时由 `InitPasswordRunner` 用 BCrypt 写入，仓库里不存任何密码哈希）。

### 调用示例

```bash
# 1. 登录拿 token
curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}'

# 2. 带 token 调业务接口
curl http://localhost:8080/employee/page?pageNo=1&pageSize=10 \
  -H "Authorization: Bearer <token>"
```

## 切换到 MySQL

1. 执行建表脚本：`src/main/resources/db/mysql/schema.sql`（含库名、索引、注释）
2. 可选导入 `db/mysql/data.sql`
3. 用环境变量启动，敏感信息不落仓库：

```bash
export DB_HOST=127.0.0.1 DB_PORT=3306 DB_NAME=hengshu_hr DB_USERNAME=root DB_PASSWORD=******
export HRM_TOKEN_SECRET=$(openssl rand -base64 48)
java -jar target/henshu-hrm-1.0.0.jar --spring.profiles.active=prod
```

Docker 方式：

```bash
docker compose up -d --build
```

## 接口一览

| 模块 | 接口 | 说明 |
|---|---|---|
| 认证 | `POST /auth/login`、`GET /auth/profile` | 签发 / 校验 JWT |
| 部门 | `/dept/create`、`/update`、`/delete`、`/get`、`/list` | 删除前校验子部门与在职员工，父级改环检测 |
| 员工 | `/employee/create`、`/update`、`/delete`、`/resign`、`/get`、`/page`、`/list-all` | 工号唯一、部门存在性、乐观锁 |
| 考勤 | `/attendance/clock`、`/page`、`/month-stat`、`/delete` | 同日同类型防重复打卡、按月统计 |
| 绩效 | `/performance/create`、`/get`、`/page`、`/submit-self-score`、`/review` | 权重合计必须 100%，加权总分在一个事务里算完 |
| 薪资 | `/salary/option/create`、`/update`、`/delete`、`/get`、`/list` | 薪资项编码唯一 |

统一返回：

```json
{ "code": 0, "msg": "ok", "data": {} }
```

分页返回：

```json
{ "code": 0, "msg": "ok", "data": { "list": [], "total": 0 } }
```

## 关键设计

- **统一返回与异常**：业务代码只抛 `ServiceException(code, msg)`，`GlobalExceptionHandler` 负责把参数校验、绑定失败、404 和未知异常分别收敛；未知异常只回「系统繁忙」，堆栈只进日志。
- **逻辑删除**：`BaseDO.deleted` + `@TableLogic`，删除接口不物理删数据；自定义 SQL 需自己补 `deleted = 0`。
- **乐观锁**：`EmployeeDO.version` + `OptimisticLockerInnerInterceptor`，更新返回 0 行时抛冲突提示，而不是静默覆盖别人的修改。
- **审计字段**：`MetaObjectHandler` 统一填 creator / createTime / updater / updateTime，操作人取自登录上下文，定时任务等无登录场景记为 `system`。
- **鉴权**：`TokenInterceptor` 在 Controller 之前完成解析，白名单在 `application.yml` 里配置；拦截器抛出的异常仍会走 `HandlerExceptionResolver`，所以能被 `@RestControllerAdvice` 捕获。
- **分页保护**：`PageParam` 把 pageSize 上限锁在 100，避免前端传大数字拖垮数据库。

## 踩坑记录

1. **Spring Boot 3 必须用 springdoc v2**
   `springfox` / springdoc v1 依赖 `javax.*`，在 Boot 3 上启动直接 `NoClassDefFoundError`。换 `springdoc-openapi-starter-webmvc-ui` 后，`OperationCustomizer`、`SecurityScheme` 的包路径也全变了。

2. **`@ConfigurationProperties` 前缀不能出现大写字母**
   把前缀写成 `hengshuHrm.security` 会启动失败：`Configuration property name 'hengshuHrm.security' is not valid`。前缀必须是 kebab-case：`hengshu-hrm.security`。而 Java 类名不能带横杠，所以「配置前缀」和「自动配置类名」要用两套写法，不能拿 artifactId 一把梭。

3. **`year` / `month` 是 MySQL 关键字**
   MyBatis-Plus 自动生成的 SQL 不会给列名加反引号，列名叫 `year` 会直接语法错误。所以考核表用 `assess_year` / `assess_month`。同理 Wrapper 里排序要写 `` orderByDesc("`year`") ``。

4. **H2 不支持 `ON UPDATE CURRENT_TIMESTAMP`**
   MySQL 脚本可以靠它维护 `update_time`，H2 会直接报语法错误。最终方案是两份 schema：MySQL 用数据库能力，H2 只建表，时间统一由 `MetaObjectHandler` 填，避免两套环境行为不一致。

5. **jjwt 0.12 的 API 和 0.11 不兼容**
   `signWith(key, SignatureAlgorithm.HS256)` 已废弃，改成 `signWith(key)`；解析从 `parserBuilder()` 改成 `Jwts.parser().verifyWith(key).build()`。密钥不足 32 字节时 `Keys.hmacShaKeyFor` 直接抛异常，所以启动时就校验长度。

6. **逻辑删除字段不要 `select = false` 和 `@TableLogic` 写反**
   `@TableField(select = false)` 只是不查该列，`@TableLogic` 才负责拼 `deleted = 0`。两个注解放一起时，`selectById` 查不到 `deleted` 是正常的，但不要因此以为逻辑删除失效。

7. **枚举值不要用字符串存**
   `status`、`type` 统一 tinyint，前端传 `"1"` 也能被 Jackson 转成 Integer；用中文字符串存状态，后期加语言或改文案就是数据迁移。

8. **`spring.sql.init` 默认按平台编码读脚本**
   在中文 Windows 上，`data.sql` 会被按 GBK 解析，H2 里存进去的中文全是乱码，接口返回「闄堥粯」这种字。`spring.sql.init.encoding: UTF-8` 必须显式配置，不能靠默认值。

9. **业务错误码要映射 HTTP 状态**
   如果所有异常都返回 HTTP 200、只在 body 里写 `code`，前端 `axios` 的 401 拦截器、网关的鉴权规则全部失效，`curl` 也看不出失败。现在 `GlobalExceptionHandler` 按错误码返回 401 / 400 / 404 / 500，body 结构保持不变。

## 安全说明

- 仓库内不含任何真实数据库地址、账号、密钥；prod 配置全部走环境变量。
- `HRM_TOKEN_SECRET` 必须覆盖默认值，长度 ≥ 32 字节。
- 初始账号 `admin/admin123` 仅用于本地演示，上线前必须改密码并接入企业统一登录。
- 涉及身份证、银行卡、薪资明细等字段的生产实现，应额外做字段级加密与脱敏，本项目未包含。

## 后续规划

- [ ] 组织架构树接口（后端直接返回嵌套结构，减少前端拼装）
- [ ] 考勤规则引擎（班次、迟到早退、加班）
- [ ] 薪资月度核算（薪资项公式 + 个税累计预扣）
- [ ] 操作日志与数据变更留痕
- [ ] 单元测试覆盖到 Service 层核心分支

## License

MIT