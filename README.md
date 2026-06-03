# 食堂订餐管理系统

一个面向企业、园区、学校等食堂场景的订餐管理系统，包含员工端微信小程序、管理后台和 Java 服务端。系统支持菜品管理、菜谱发布、库存校验、员工预订、订单管理、消费记录、公告通知、意见反馈和问卷等功能。

## 功能概览

- 员工端小程序：登录、首页菜谱总览、订餐、确认订单、预订记录、订单详情、每日菜谱、消费记录、消息通知、意见反馈、调查问卷。
- 管理后台：人员管理、菜品类别、菜品管理、菜谱发布、预约订单、消费管理、通知公告、问卷配置、问卷查看、意见反馈。
- 服务端 API：登录鉴权、业务校验、库存扣减、防超卖、订单状态流转、图片上传、报表统计、外部系统预留接口。

## 技术栈

- 小程序：微信原生小程序、WXML、WXSS、JavaScript
- 管理后台：Vue 3、Vite、Element Plus、Vue Router、Axios
- 服务端：Java 17、Spring Boot、MyBatis、MySQL
- 数据库：MySQL 8.x

## 目录结构

```text
.
├── admin/         # Vue 管理后台
├── docs/          # 技术文档
├── miniprogram/   # 微信小程序
└── server/        # Spring Boot 服务端
```

## 界面预览

| 小程序登录 | 小程序首页 |
| --- | --- |
| ![小程序登录](docs/screenshots/miniprogram-login.png) | ![小程序首页](docs/screenshots/miniprogram-home.png) |

| 订餐页 | 订单页 |
| --- | --- |
| ![订餐页](docs/screenshots/miniprogram-order.png) | ![订单页](docs/screenshots/miniprogram-records.png) |

| 管理后台首页 |
| --- |
| ![管理后台首页](docs/screenshots/admin-dashboard.png) |

## 快速启动

启动 MySQL：

```bash
cd server
docker compose up -d mysql
```

启动服务端：

```bash
cd server
mvn spring-boot:run
```

默认接口地址：

```text
http://localhost:3000/api
```

启动管理后台：

```bash
cd admin
npm install
npm run dev
```

默认访问地址：

```text
http://localhost:5173
```

微信小程序使用微信开发者工具导入 `miniprogram/` 目录。公开仓库中 `appid` 使用 `touristappid` 占位，实际运行时可替换为自己的小程序 AppID。

## 测试账号

- 员工端手机号：`13800000000`
- 管理员手机号：`13900000000`
- 验证码：任意非空验证码，示例 `123456`

## 构建检查

管理后台：

```bash
cd admin
npm run build
```

服务端：

```bash
cd server
mvn -DskipTests package
```

## 文档

接口设计、表结构、部署配置和业务规则见 [docs/api.md](docs/api.md)。
