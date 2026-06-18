# XRTour 文旅智能推荐平台

XRTour 是面向仙人洞镇文旅场景建设的前后端分离平台，围绕文旅资源展示、旅游路线推荐、AI 知识问答、知识库管理和后台运营管理提供一体化能力。平台既面向游客提供首页浏览、全站搜索、资源详情、路线详情和智能路线推荐，也面向管理员提供资源、路线、分类、轮播图、通知、知识库、AI 问答日志等内容维护能力。

## 项目预览

### 用户端

![首页](assets/首页.png)

![文旅资源](assets/文旅资源.png)

![旅游路线](assets/旅游路线.png)

![智能推荐](assets/智能推荐.png)

![AI 问答](assets/AI问答.png)

![知识库](assets/知识库.png)

![全站搜索](assets/全站搜索.png)

![登录](assets/登录.png)

### 管理端

![后台管理](assets/后台管理.png)

![文旅资源管理](assets/文旅资源管理.png)

## 核心功能

### 游客端功能

- 首页内容聚合：轮播图、通知公告、热门文旅资源、精品旅游路线。
- 文旅资源浏览：支持资源列表、详情展示、图集、文化标签、推荐季节、适合人群、地理信息等内容。
- 旅游路线浏览：展示路线主题、时长、推荐季节、适合人群、路线详情及关联资源。
- 智能路线推荐：根据兴趣方向、游览时间、同行人群等条件，生成自然风光、满族文化、民族团结、亲子乡村等主题路线推荐，并给出匹配理由。
- AI 问答：基于知识库内容进行文旅问答，支持流式输出、来源引用、历史记录和会话导出。
- 知识库浏览：展示地方文化、资源说明、旅游价值、知识关系等内容。
- 全站搜索：统一检索文旅资源、旅游路线、知识库内容。
- 账号能力：登录、注册、个人信息维护、头像上传。

### 管理端功能

- Dashboard：使用 ECharts 展示系统信息、发布状态、运营状态等可视化数据。
- 用户管理：维护平台用户、角色、状态等信息。
- 分类与类型管理：维护文旅资源分类和资源类型字典。
- 轮播图管理：配置首页轮播内容，支持关联资源、路线或外部链接。
- 通知管理：维护首页公告和运营通知。
- 文旅资源管理：维护资源基础信息、详情内容、图片、经纬度、标签、发布状态。
- 旅游路线管理：维护路线基础信息、详情、关联资源、发布状态。
- 知识库管理：维护知识条目、文化意义、旅游价值、来源信息。
- 知识关系管理：维护知识条目之间的关联关系。
- AI 问答日志：查看、筛选、导出 AI 问答记录。

## 技术栈

### 前端

- Vue 3
- TypeScript
- Vite
- Vue Router
- Pinia
- Element Plus
- Axios
- ECharts
- Leaflet

### 后端

- Java 17
- Spring Boot 3.3
- Spring Security
- JWT
- MyBatis-Plus
- MySQL
- Spring AI Alibaba DashScope
- 腾讯云 COS

## 项目结构

```text
XRTour
├── assets                         # README 页面截图
├── backend                        # Spring Boot 后端
│   ├── pom.xml
│   └── src
│       ├── main
│       │   ├── java/com/xrtour
│       │   │   ├── common         # 统一响应、分页结构等
│       │   │   ├── config         # 安全、文件、AI 等配置
│       │   │   ├── controller     # 认证、用户端、管理端接口
│       │   │   ├── dto            # 请求 DTO
│       │   │   ├── entity         # 数据库实体
│       │   │   ├── mapper         # MyBatis-Plus Mapper
│       │   │   ├── rag            # 知识检索与关键词匹配
│       │   │   ├── security       # JWT 与权限处理
│       │   │   ├── service        # 业务接口与实现
│       │   │   └── vo             # 响应视图对象
│       │   └── resources
│       │       └── application.yml
│       └── test
├── docs
│   └── sql
│       └── schema.sql             # 数据库建表和初始化数据
├── frontend                       # Vue 前端
│   ├── package.json
│   ├── vite.config.ts
│   └── src
│       ├── api                    # 前后端接口封装
│       ├── components             # 通用组件
│       ├── layout                 # 公共端、管理端布局
│       ├── router                 # 路由配置与守卫
│       ├── store                  # Pinia 状态
│       ├── styles                 # 全局样式
│       ├── types                  # TypeScript 类型
│       ├── utils                  # 请求、SSE 等工具
│       └── views                  # 页面视图
│           ├── admin
│           ├── auth
│           ├── error
│           └── public
└── README.md
```

## 数据库说明

数据库脚本位于 `docs/sql/schema.sql`，包含建表语句和初始化数据。主要数据表包括：

- `xrt_user`：用户账号
- `xrt_category`：资源分类
- `xrt_resource_type`：资源类型字典
- `xrt_tour_resource`：文旅资源
- `xrt_scenic_spot`：景点扩展信息
- `xrt_cultural_story`：文化故事扩展信息
- `xrt_tour_route`：旅游路线
- `xrt_route_resource`：路线资源关联
- `xrt_carousel`：轮播图
- `xrt_notice`：通知公告
- `xrt_upload_file`：上传文件记录
- `xrt_knowledge_item`：知识库条目
- `xrt_knowledge_relation`：知识关系
- `xrt_knowledge_embedding`：知识向量
- `xrt_ai_chat_log`：AI 问答日志

## 环境要求

- JDK 17+
- Maven 3.8+
- Node.js 18+
- MySQL 8+

## 启动步骤

### 1. 初始化数据库

```bash
mysql -uroot -p < docs/sql/schema.sql
```

### 2. 启动后端

```bash
cd backend
mvn spring-boot:run
```

后端默认运行在：

```text
http://localhost:8080
```

### 3. 启动前端

```bash
cd frontend
npm install
npm run dev
```

前端默认运行在：

```text
http://localhost:5173
```

## 腾讯云与AI配置

相关配置已在application.yml文件中有示例。



## 默认账号

```text
管理员：admin / admin123
普通用户：user / admin123
```

## 业务亮点

- 以仙人洞镇文旅资源为核心，覆盖自然观光、满族文化体验、民族团结主题、乡村休闲等多类场景。
- 智能路线推荐会结合游客兴趣、停留时间和同行人群，输出匹配路线、推荐理由、资源组合和游览提示。
- AI 问答结合知识库条目和来源引用，帮助游客理解地方文化背景，而不是只展示孤立景点信息。
- 后台采用统一权限控制和内容发布机制，便于持续维护文旅资源、路线与知识内容。
- 管理端仪表盘使用图表展示系统状态，让运营数据更直观。

