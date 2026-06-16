# XRTour 文旅资源管理系统

## 1. 项目整体目录结构

```text
XRTour
├── backend
│   ├── pom.xml
│   └── src/main
│       ├── java/com/xrtour
│       │   ├── common
│       │   ├── config
│       │   ├── controller
│       │   │   ├── admin
│       │   │   └── publicapi
│       │   ├── dto
│       │   ├── entity
│       │   ├── enums
│       │   ├── exception
│       │   ├── mapper
│       │   ├── security
│       │   ├── service
│       │   └── vo
│       └── resources/application.yml
├── frontend
│   ├── package.json
│   ├── vite.config.ts
│   └── src
│       ├── api
│       ├── components
│       ├── layout
│       ├── router
│       ├── store
│       ├── styles
│       ├── types
│       ├── utils
│       └── views
│           ├── admin
│           ├── auth
│           ├── error
│           └── public
└── docs/sql/schema.sql
```

## 2. 数据库表设计 SQL

SQL 文件在 `docs/sql/schema.sql`，包含：

- `xrt_user`
- `xrt_category`
- `xrt_tour_resource`
- `xrt_scenic_spot`
- `xrt_cultural_story`
- `xrt_tour_route`
- `xrt_route_resource`

所有业务表都包含 `id`、`create_time`、`update_time`、`deleted`，删除接口均通过 MyBatis-Plus 逻辑删除实现。

## 3. 后端核心代码

后端位于 `backend`，核心能力包括：

- `Result`、`PageResult` 统一响应和分页结构
- `GlobalExceptionHandler` 统一异常处理
- Spring Security + JWT 登录状态校验
- `USER` / `ADMIN` 角色权限控制
- MyBatis-Plus 逻辑删除、分页、自动填充创建/更新时间
- 文旅资源、旅游路线、分类、用户后台管理
- 腾讯云 COS 图片上传，支持 `jpg`、`jpeg`、`png`、`webp`，默认最大 5MB

腾讯云 COS 密钥通过环境变量配置，不写死在代码中：

```bash
export TENCENT_COS_SECRET_ID="你的 secret id"
export TENCENT_COS_SECRET_KEY="你的 secret key"
export TENCENT_COS_BUCKET="xrtour-1327423861"
export TENCENT_COS_REGION="ap-beijing"
export TENCENT_COS_DOMAIN="https://xrtour.xuduyinuo.cn"
```

## 4. 前端核心代码

前端位于 `frontend`，核心能力包括：

- Vue 3 + TypeScript + Pinia + Vue Router
- Axios 请求/响应拦截器
- 登录、注册、退出登录、token 持久化
- 路由守卫、未登录跳转、普通用户访问后台跳转 403
- 普通用户端：首页、资源列表/详情、路线列表/详情、个人中心
- 管理员后台：Dashboard、用户管理、分类管理、文旅资源管理、旅游路线管理、图片上传、个人信息

## 5. 前后端接口说明

认证接口：

- `POST /api/auth/login`
- `POST /api/auth/register`
- `GET /api/auth/current`
- `POST /api/auth/logout`

普通用户端接口：

- `GET /api/public/resources`
- `GET /api/public/resources/{id}`
- `GET /api/public/routes`
- `GET /api/public/routes/{id}`
- `GET /api/public/routes/{id}/resources`

管理员后台接口：

- `GET /api/admin/users`
- `POST /api/admin/users`
- `PUT /api/admin/users/{id}`
- `DELETE /api/admin/users/{id}`
- `GET /api/admin/categories`
- `POST /api/admin/categories`
- `PUT /api/admin/categories/{id}`
- `DELETE /api/admin/categories/{id}`
- `GET /api/admin/resources`
- `POST /api/admin/resources`
- `PUT /api/admin/resources/{id}`
- `PUT /api/admin/resources/{id}/status`
- `DELETE /api/admin/resources/{id}`
- `GET /api/admin/routes`
- `POST /api/admin/routes`
- `PUT /api/admin/routes/{id}`
- `PUT /api/admin/routes/{id}/status`
- `GET /api/admin/routes/{id}/resources`
- `DELETE /api/admin/routes/{id}`
- `POST /api/admin/upload/image`

## 6. 项目启动步骤

1. 创建数据库并导入脚本：

```bash
mysql -uroot -p < docs/sql/schema.sql
```

2. 启动后端：

```bash
cd backend
export MYSQL_URL="jdbc:mysql://localhost:3306/xrtour?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai&useSSL=false&allowPublicKeyRetrieval=true"
export MYSQL_USERNAME="root"
export MYSQL_PASSWORD="root"
mvn spring-boot:run
```

3. 启动前端：

```bash
cd frontend
npm install
npm run dev
```

默认访问：

- 前端：`http://localhost:5173`
- 后端：`http://localhost:8080`

初始化账号：

- 管理员：`admin / admin123`
- 普通用户：`user / admin123`

## 7. 后续可扩展 AI 模块的位置说明

后续 AI 问答、RAG、知识图谱和智能推荐模块可新增：

- 后端：`com.xrtour.ai`、`com.xrtour.rag`、`com.xrtour.recommendation`
- 前端：`src/views/ai`、`src/api/ai.ts`
- 数据库：新增知识库、向量文档、问答日志、推荐结果表

当前第一阶段没有接入任何 AI、大模型、RAG、知识图谱或推荐算法。
