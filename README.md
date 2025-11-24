# 轻旅行综合预订平台（个人版）

一个支持机票、酒店、景点门票、用车服务的简版 OTA 平台。后端基于 Spring Boot 3 构建，前端计划使用 Vue3 + Element Plus（尚未入库）。当前仓库包含后端最小闭环：注册、登录（JWT），用户信息查询与编辑。

## 功能与角色
- 用户：查询 → 预订 → 支付（模拟） → 查看订单
- 商家：发布产品 → 管理库存 → 查看订单
- 管理员：管理用户、商家、订单与内容

## 技术栈
- 后端：`Spring Boot 3`、`MyBatis Plus`、`MySQL 8`、`Redis`、`Spring Security`、`JWT`
- 前端（规划）：`Vue3 + Vite`、`Element Plus`、`Axios`、`Pinia`
- 部署：`Nginx` 前端静态资源与 `/api/*` 反向代理到后端 Jar

## 项目结构
- `src/main/java/com/travel/TravelApplication.java` 应用入口（e:\flight_system\src\main\java\com\travel\TravelApplication.java:6）
- `src/main/java/com/travel/utils/Result.java` 统一返回结构
- `src/main/java/com/travel/config/GlobalExceptionHandler.java` 全局异常处理
- `src/main/java/com/travel/config/MyBatisPlusConfig.java` Mapper 扫描
- `src/main/java/com/travel/security/SecurityConfig.java` 安全配置（放行 `/api/auth/**`，e:\flight_system\src\main\java\com\travel\security\SecurityConfig.java:39）
- `src/main/java/com/travel/security/{JwtUtil,JwtAuthenticationFilter}.java` JWT 生成与认证过滤
- `src/main/java/com/travel/entity/User.java` 用户实体，`src/main/java/com/travel/mapper/UserMapper.java`
- `src/main/java/com/travel/service/{UserService,impl/UserServiceImpl}.java`
- `src/main/java/com/travel/controller/AuthController.java` 注册/登录（注册 e:\flight_system\src\main\java\com\travel\controller\AuthController.java:28，登录 e:\flight_system\src\main\java\com\travel\controller\AuthController.java:35）
- `src/main/java/com/travel/controller/UserController.java` 用户信息（查询 e:\flight_system\src\main\java\com\travel\controller\UserController.java:26，编辑 e:\flight_system\src\main\java\com\travel\controller\UserController.java:38）
- `src/main/resources/application.yml` 应用配置（数据源与 Redis/JWT，e:\flight_system\src\main\resources\application.yml:7）
- `src/main/resources/sql/schema.sql` 建库建表脚本（与系统设计文档一致）

## 快速开始（后端）
- 准备环境
  - 安装 `JDK 17+`、`Maven 3.8+`、`MySQL 8`、`Redis`
  - 在 MySQL 中运行 `src/main/resources/sql/schema.sql`
  - 修改 `src/main/resources/application.yml` 的数据库账号密码
- 本地运行
  - 开发模式：`mvn spring-boot:run`
  - 打包运行：
    - `mvn clean package`
    - `java -jar target/travel-system-0.1.0-SNAPSHOT.jar`
- 基本配置
  - 数据库：在 `application.yml` 中更新 `spring.datasource.url/username/password`
  - Redis：`spring.data.redis.host/port`
  - JWT：`jwt.secret`（Base64）与 `jwt.expireSeconds`

## 已实现 API（后端）
- 用户注册：`POST /api/auth/register`
- 用户登录：`POST /api/auth/login`
- 获取个人信息：`GET /api/user/info`（需 `Authorization`）
- 编辑个人资料：`PUT /api/user/profile`（需 `Authorization`）

### 示例
- 注册
```json
{
  "username": "demo",
  "password": "123456",
  "phone": "13800000000",
  "email": "demo@test.com"
}
```
- 登录
```json
{
  "username": "demo",
  "password": "123456"
}
```
- 请求头
```
Authorization: Bearer <登录返回的token>
```

## 安全
- 路由保护：`/api/auth/**` 放行，其它均需登录（e:\flight_system\src\main\java\com\travel\security\SecurityConfig.java:39）
- 认证：`Authorization: Bearer <token>`，JWT 解析填充 `ROLE_<role>`
- 密码加密：`BCrypt`

## 部署（示例）
- 前端打包：`npm run build`，将 `dist/` 交由 Nginx 托管
- Nginx 反代：
```
location / {
  root /var/www/travel;
}
location /api/ {
  proxy_pass http://127.0.0.1:8080/;
}
```
- 后端：`java -jar travel-system-0.1.0-SNAPSHOT.jar`
- 数据库与缓存：单独运行 MySQL 与 Redis

## 常见问题
- `mvn` 未找到：请安装 Maven 或使用 IDE 的 Maven Wrapper
- 数据库连接失败：检查 `application.yml` 的地址、账号、密码与库是否存在
- 401 未授权：确认请求头携带正确的 `Authorization` token

## 里程碑
- M1：用户系统与鉴权（已完成）
- M2：航班模块（查询/详情/下单/支付模拟）（本文档内附实现方案）
- M3：酒店模块与房型预订；景区与票务；用车预约
- M4：统一订单模块与状态流转；库存与幂等
- M5：商家与管理员后台（发布、审核、管理）
- M6：缓存与性能优化；部署与演示数据；联调测试

---

如需查看航班模块的详细实现方案，请参阅 `docs/M2-航班模块实现方案.md`。