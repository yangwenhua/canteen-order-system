# 食堂订餐系统技术交付文档

## 1. 系统组成

系统由三部分组成：

- 员工端：微信原生小程序，提供登录、首页、订餐、确认订单、预订记录、每日菜谱、意见反馈、调查问卷、我的、消费记录、消息通知等功能。
- 管理后台：Vue 3 单页应用，提供人员管理、预约订单、菜品类别、菜品管理、发布菜谱、消费管理、问卷、意见反馈、通知公告等功能。
- 服务端：Java REST API 服务，负责业务校验、数据存储、库存扣减校验、管理接口、图片上传、报表和外部系统预留接口。

## 2. 技术栈

### 2.1 员工端小程序

- 微信原生小程序
- WXML / WXSS / JavaScript
- 微信开发者工具基础库：`3.16.0`

### 2.2 管理后台

- Vue：`3.5.x`
- Vite：`8.x`
- Element Plus：`2.14.x`
- Vue Router：`4.6.x`
- Axios：`1.16.x`

### 2.3 服务端

- Java：`17`
- Spring Boot：`3.5.3`
- MyBatis Spring Boot Starter：`3.0.4`
- MySQL Connector/J
- Maven

### 2.4 数据库

- MySQL：`8.4`
- 字符集：`utf8mb4`
- 默认排序规则：`utf8mb4_unicode_ci`

## 3. 部署方式

### 3.1 数据库

服务端目录提供 `docker-compose.yml`，可直接启动 MySQL：

```bash
cd server
docker compose up -d mysql
```

默认数据库配置：

- Host：`localhost`
- Port：`3307`
- Database：`canteen_order`
- Username：`canteen`
- Password：`canteen123`
- Root Password：`root123456`

数据库初始化脚本：`server/src/main/resources/schema.sql`。服务端启动时会自动执行初始化脚本，并通过迁移逻辑补齐旧库缺失字段。

### 3.2 服务端

开发运行：

```bash
cd server
mvn spring-boot:run
```

打包运行：

```bash
cd server
mvn clean package
java -jar target/canteen-order-server-0.2.0.jar
```

默认服务地址：

```text
http://localhost:3000/api
```

健康检查：

```bash
curl http://localhost:3000/api/health
```

可通过环境变量覆盖数据库配置：

```bash
DB_URL=jdbc:mysql://localhost:3307/canteen_order \
DB_USERNAME=canteen \
DB_PASSWORD=canteen123 \
java -jar target/canteen-order-server-0.2.0.jar
```

### 3.3 管理后台

开发运行：

```bash
cd admin
npm install
npm run dev
```

生产构建：

```bash
cd admin
npm run build
```

构建产物位于 `admin/dist/`，可部署到 Nginx 或其他静态资源服务器。开发环境通过 Vite 代理访问服务端 API。

### 3.4 微信小程序

使用微信开发者工具导入 `miniprogram/` 目录。接口地址在 `miniprogram/app.js` 中配置：

```js
globalData: {
  apiBase: "http://localhost:3000/api"
}
```

联调时如使用真机预览，需要将服务地址改为可访问的局域网 IP 或正式域名，并按微信小程序要求配置合法域名。

## 4. 账号与鉴权

### 4.1 测试账号

员工端：

- 手机号：`13800000000`
- 验证码：任意非空

管理后台：

- 手机号：`13900000000`
- 验证码：任意非空

### 4.2 管理接口鉴权

管理后台接口需要请求头：

```http
Authorization: Bearer mock-token-admin-1
```

当前为项目交付阶段的轻量鉴权实现，后续可替换为 JWT、Session 或企业统一登录。

## 5. 通用接口规范

服务基础路径：

```text
/api
```

成功返回：

```json
{
  "code": 0,
  "message": "success",
  "data": {}
}
```

失败返回：

```json
{
  "code": 400,
  "message": "库存不足",
  "data": null
}
```

## 6. 员工端接口

### 6.1 健康检查

`GET /health`

### 6.2 登录

`POST /auth/login`

请求：

```json
{
  "phone": "13800000000",
  "code": "123456"
}
```

非内部员工返回“该应用暂不对外部人员开放”。

### 6.3 公告

`GET /notices`

返回已发布公告。

### 6.4 每日菜谱

`GET /menu?date=YYYY-MM-DD`

返回指定日期已发布菜谱。`stock` 为当前剩余库存，`totalStock` 为后台发布时配置的总库存。

```json
{
  "date": "2026-05-27",
  "template": "default",
  "breakfastItems": [],
  "lunchItems": [
    {
      "id": "dish-5",
      "dishId": "dish-5",
      "category": "家常炒菜",
      "name": "家常小炒",
      "description": "时令蔬菜搭配肉片，口味家常",
      "image": "/uploads/example.png",
      "price": 18.00,
      "mealTypes": "lunch",
      "stock": 10,
      "totalStock": 12
    }
  ],
  "generated": false
}
```

### 6.5 菜品

`GET /dishes?category=&mealType=&q=`

返回上架菜品和可展示分类。订餐页优先使用 `/menu` 的已发布菜谱数据；没有发布菜谱时才回退到菜品列表。

### 6.6 提交订单

`POST /orders`

请求：

```json
{
  "userId": "user-1",
  "mealType": "lunch",
  "pickupDate": "2026-05-27",
  "items": [
    { "dishId": "dish-5", "quantity": 2 }
  ]
}
```

服务端规则：

- 必须存在对应日期、餐别的已发布菜谱。
- 价格、名称、图片以服务端菜品数据为准，前端传入金额不作为结算依据。
- 按 `日期 + 餐别 + 菜品` 统计未取消订单占用数量。
- 提交时锁定已发布菜谱并校验剩余库存，防止并发重复提交突破库存。
- 库存不足返回例如：`家常小炒库存不足，剩余0份`。

### 6.7 订单

- `GET /orders?userId=&status=&pickupDate=`：预订记录。
- `GET /orders/{id}`：订单详情。
- `POST /orders/{id}/cancel`：取消待取餐订单。

### 6.8 消费和消息

- `GET /consumptions?userId=`：消费记录。
- `GET /messages?userId=`：消息通知。
- `POST /messages/{id}/read`：标记单条消息已读。
- `POST /messages/read-all`：批量标记已读。

### 6.9 反馈和问卷

- `POST /feedback`：提交意见反馈。
- `GET /surveys/config`：获取问卷配置。
- `POST /surveys`：提交调查问卷。

### 6.10 报表与外部系统预留

- `GET /reports/summary?startDate=YYYY-MM-DD&endDate=YYYY-MM-DD&target=100`：汇总报表。
- `GET /reports/daily?startDate=YYYY-MM-DD&endDate=YYYY-MM-DD`：每日趋势。
- `GET /integrations/status`：外部系统状态。
- `POST /integrations/reserve-push`：外部推送预留接口。

当前外部系统只保留接口边界，不发起真实 KOA 或模型服务请求。

## 7. 管理后台接口

以下接口均需管理员 token。

### 7.1 人员管理

- `GET /admin/users?page=&pageSize=&q=`
- `POST /admin/users`
- `PUT /admin/users/{id}`
- `DELETE /admin/users/{id}`

### 7.2 菜品类别管理

- `GET /admin/categories?page=&pageSize=&q=`
- `POST /admin/categories`
- `PUT /admin/categories/{id}`
- `DELETE /admin/categories/{id}`

类别字段包含：

- `name`：类别名称。
- `creator`：添加人。
- `displayInDaily`：是否展示在每日菜单。
- `sortOrder`：排序。

### 7.3 菜品管理

- `GET /admin/dishes?page=&pageSize=&status=&category=&mealType=&q=`
- `POST /admin/dishes`
- `PUT /admin/dishes/{id}`
- `DELETE /admin/dishes/{id}`

### 7.4 图片上传

`POST /admin/uploads`

表单字段：`file`

返回：

```json
{
  "url": "/uploads/filename.png"
}
```

图片由服务端通过 `/uploads/**` 静态访问。

### 7.5 发布菜谱

获取周菜谱：

`GET /admin/menu-week?weekStart=YYYY-MM-DD`

保存周菜谱：

`POST /admin/menu-week`

```json
{
  "weekStart": "2026-05-25",
  "status": "published",
  "publisher": "admin",
  "days": [
    {
      "menuDate": "2026-05-27",
      "breakfast": [
        { "dishId": "dish-3", "stock": 50 }
      ],
      "lunch": [
        { "dishId": "dish-5", "stock": 12 }
      ]
    }
  ]
}
```

规则：

- 同一天同一餐只维护一份菜谱。
- 再编辑按修改覆盖处理。
- 保存菜品 ID 和库存。
- 早餐或午餐为空时，删除对应日期餐别的发布记录。

兼容接口：

- `GET /admin/menu-publications`
- `POST /admin/menu-publications`
- `PUT /admin/menu-publications/{id}`
- `DELETE /admin/menu-publications/{id}`

### 7.6 预约订单

- `GET /admin/orders?page=&pageSize=&userId=&status=&mealType=&pickupDate=`
- `GET /admin/orders/{id}`
- `POST /admin/orders/{id}/status`

状态支持：

- `pending_pickup`
- `picked_up`
- `completed`
- `cancelled`

### 7.7 内容和消费

- `GET /admin/consumptions`
- `GET /admin/messages`
- `GET /admin/feedback`
- `PUT /admin/feedback/{id}`
- `GET /admin/notices`
- `POST /admin/notices`
- `PUT /admin/notices/{id}`
- `DELETE /admin/notices/{id}`

### 7.8 问卷

- `GET /admin/survey-questions`
- `POST /admin/survey-questions`
- `PUT /admin/survey-questions/{id}`
- `DELETE /admin/survey-questions/{id}`
- `GET /admin/surveys`

## 8. 数据库表设计

### 8.1 `users` 用户表

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `id` | varchar(64) | 主键 |
| `phone` | varchar(20) | 手机号，唯一 |
| `name` | varchar(80) | 姓名 |
| `department` | varchar(120) | 部门/食堂 |
| `role` | varchar(32) | 角色：`employee` / `admin` |
| `status` | varchar(32) | 状态：`active` 等 |
| `created_at` | datetime | 创建时间 |
| `updated_at` | datetime | 更新时间 |

### 8.2 `categories` 菜品类别表

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `id` | bigint | 自增主键 |
| `name` | varchar(80) | 类别名称，唯一 |
| `creator` | varchar(80) | 添加人 |
| `display_in_daily` | tinyint(1) | 是否展示在每日菜单 |
| `sort_order` | int | 排序 |
| `created_at` | datetime | 创建时间 |
| `updated_at` | datetime | 更新时间 |

### 8.3 `dishes` 菜品表

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `id` | varchar(64) | 主键 |
| `category` | varchar(80) | 菜品类别 |
| `name` | varchar(120) | 菜品名称 |
| `description` | varchar(500) | 描述 |
| `image` | varchar(255) | 图片地址 |
| `price` | decimal(10,2) | 单价 |
| `meal_types` | varchar(80) | 支持餐别，逗号分隔 |
| `status` | varchar(32) | `on_sale` / `off_sale` |
| `created_at` | datetime | 创建时间 |
| `updated_at` | datetime | 更新时间 |

### 8.4 `menu_publications` 菜谱发布表

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `id` | varchar(64) | 主键 |
| `menu_date` | date | 菜谱日期 |
| `meal_type` | varchar(32) | 餐别：`breakfast` / `lunch` |
| `dish_ids` | text | 发布菜品 ID 列表 |
| `dish_names` | text | 发布菜品名称快照，兼容旧数据 |
| `stock_json` | text | 菜品库存配置 JSON |
| `status` | varchar(32) | 发布状态 |
| `publisher` | varchar(80) | 发布人 |
| `published_at` | datetime | 发布时间 |
| `updated_at` | datetime | 更新时间 |

约束：`menu_date + meal_type` 唯一。同一天同一餐只维护一份菜谱，再编辑按覆盖修改处理。

### 8.5 `orders` 订单表

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `id` | varchar(64) | 主键 |
| `user_id` | varchar(64) | 用户 ID |
| `meal_type` | varchar(32) | 餐别 |
| `pickup_date` | date | 取餐日期 |
| `pickup_location` | varchar(120) | 取餐地点 |
| `pickup_code` | varchar(80) | 取餐码 |
| `status` | varchar(32) | 订单状态 |
| `total_amount` | decimal(10,2) | 总金额 |
| `created_at` | datetime | 创建时间 |
| `cancelled_at` | datetime | 取消时间 |
| `updated_at` | datetime | 更新时间 |

### 8.6 `order_items` 订单明细表

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `id` | bigint | 自增主键 |
| `order_id` | varchar(64) | 订单 ID |
| `dish_id` | varchar(64) | 菜品 ID |
| `name` | varchar(120) | 菜品名称快照 |
| `category` | varchar(80) | 类别快照 |
| `image` | varchar(255) | 图片快照 |
| `price` | decimal(10,2) | 单价快照 |
| `quantity` | int | 数量 |
| `subtotal` | decimal(10,2) | 小计 |

### 8.7 其他业务表

| 表名 | 说明 |
| --- | --- |
| `consumptions` | 消费记录 |
| `messages` | 用户消息通知 |
| `feedback` | 意见反馈 |
| `surveys` | 问卷提交记录 |
| `survey_questions` | 问卷题目配置 |
| `notices` | 通知公告 |
| `operation_logs` | 操作日志 |
| `external_push_logs` | 外部系统预留推送日志 |

## 9. 核心业务规则

### 9.1 菜谱发布

- 菜谱按周维护，后台可切换上周、本周、下周。
- 默认显示当前自然周。
- 支持选用上周方案，复制上周 7 天早餐和午餐。
- 同一天同一餐只保留一份发布记录。
- 再次编辑同一天同一餐时，按修改覆盖处理。
- 早餐或午餐为空时，删除对应日期餐别的发布记录。
- 菜谱保存菜品 ID 和每个菜品的库存。

### 9.2 库存校验

- 后台发布菜谱时设置菜品总库存。
- 小程序 `/menu` 返回剩余库存：`剩余库存 = 发布总库存 - 未取消订单占用数量`。
- 小程序端加购时做库存预校验，库存为 0 时显示售罄。
- 进入确认订单和提交订单前再次刷新库存。
- 服务端提交订单时使用数据库事务和行锁锁定对应菜谱，再按 `日期 + 餐别 + 菜品` 统计未取消订单占用数量，防止并发超卖。
- 取消订单后，该订单占用数量不再计入库存占用。

### 9.3 订单状态

| 状态 | 说明 |
| --- | --- |
| `pending_pickup` | 待取餐 |
| `picked_up` | 已取餐 |
| `completed` | 已完成 |
| `cancelled` | 已取消 |

## 10. 静态资源与上传

- 小程序内置图片资源位于 `miniprogram/assets/`。
- 管理后台上传图片通过 `POST /api/admin/uploads`。
- 服务端上传目录为运行目录下的 `uploads/`。
- 上传后的文件通过 `/uploads/**` 访问。

## 11. 环境变量

| 变量 | 默认值 | 说明 |
| --- | --- | --- |
| `DB_URL` | `jdbc:mysql://localhost:3307/canteen_order?...` | MySQL 连接地址 |
| `DB_USERNAME` | `canteen` | 数据库用户名 |
| `DB_PASSWORD` | `canteen123` | 数据库密码 |

## 12. 构建与检查

服务端：

```bash
cd server
mvn test
```

管理后台：

```bash
cd admin
npm run build
```

小程序：

- 使用微信开发者工具编译、预览、上传。
- 开发环境可关闭 URL 校验；生产环境需配置合法请求域名。
