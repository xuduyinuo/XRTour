# 智能旅游路线推荐功能设计

## 背景

仙人洞镇文旅资源兼具自然观光、满族文化体验、民族团结故事、非遗体验和乡村休闲等属性。当前系统已经具备文旅资源管理、旅游路线管理、路线资源关联、知识库和 AI 问答能力，但游客仍需要一个面向出行意图的入口，帮助他们快速回答“看什么、怎么走、为什么适合我”。

第一版智能推荐采用“规则打分 + AI 润色解释”的混合模式：后端先用确定性规则推荐已有路线，匹配不足时动态组合资源生成定制路线；AI 只负责把推荐理由表达得更自然，不改变路线、资源、顺序和分数。

## 目标

- 游客可按兴趣方向、游览时长、同行人群、出行季节和交通方式获取路线推荐。
- 系统优先推荐后台维护的正式路线，并说明推荐原因。
- 当已有路线匹配不足时，系统可从启用文旅资源中组合一条定制路线。
- 推荐结果展示路线节点、距离提示、适合人群和文化主题解释。
- AI 不可用时，推荐功能仍可返回规则生成的可用结果。

## 非目标

- 第一版不接入高德、腾讯地图等真实导航 API。
- 第一版不生成营业时间、票价、公交班次、实时路况等系统没有的数据。
- 第一版不把临时定制路线写入 `xrt_tour_route`，避免污染后台正式路线库。
- 第一版不做“保存我的路线”，但接口设计保留登录用户记录推荐日志的空间。

## 架构

新增一个独立的路线推荐模块，建议包路径为 `com.xrtour.recommendation` 或在现有结构下新增对应 DTO、VO、Service 和 Controller。

推荐流程：

1. 接收游客偏好请求。
2. 读取启用状态的 `TourRoute`。
3. 读取每条路线关联的 `TourResource`。
4. 使用规则打分得到已有路线 Top 3。
5. 如果 Top 1 分数低于 60，或没有可用路线，则从启用资源中动态组合一条定制路线。
6. 基于资源经纬度计算相邻节点直线距离，生成“较近/适中/较远”提示。
7. 如果 AI 配置可用，调用现有 Spring AI/百炼能力润色推荐说明。
8. 返回结构化推荐结果。

推荐接口与现有路线列表接口并行存在。现有 `/api/public/routes` 继续提供路线列表和详情，新接口用于“帮我规划”场景。

## 请求模型

新增 `RouteRecommendRequest`：

```text
interests: string[]   // 自然风光、满族文化、民族团结、亲子乡村、非遗体验、研学教育等
duration: string      // 半天、1天、2天1晚
crowd: string         // 亲子家庭、学生团队、自驾游客、文化游客等
season: string        // 春季、夏季、秋季、冬季、全年
transport: string     // 自驾、公交/客运、步行慢游、团队大巴
```

校验规则：

- `interests` 至少包含 1 项。
- `duration`、`crowd`、`season`、`transport` 不能为空。
- 字段值优先使用前端固定选项；后端仍以字符串兼容，便于后续后台扩展选项。

## 响应模型

新增 `RouteRecommendResponse`：

```text
requestSummary: string
items: RecommendedRouteVO[]
fallbackUsed: boolean
aiEnhanced: boolean
message?: string
```

每条推荐 `RecommendedRouteVO`：

```text
routeId?: number
name: string
theme?: string
summary?: string
duration?: string
suitableCrowd?: string
recommendSeason?: string
matchScore: number
matchReasons: string[]
resourceStops: RecommendedStopVO[]
distanceTips: DistanceTipVO[]
recommendationText: string
isGenerated: boolean
```

路线节点 `RecommendedStopVO`：

```text
resourceId: number
name: string
summary?: string
coverImage?: string
address?: string
culturalTags?: string
longitude?: string
latitude?: string
sort: number
```

距离提示 `DistanceTipVO`：

```text
fromResourceId: number
toResourceId: number
distanceKm?: number
level: string       // 较近、适中、较远、未知
tip: string
```

## 推荐算法

### 已有路线打分

总分 100：

- 兴趣匹配最高 45 分：匹配路线 `theme`、`summary`、`detail`，以及关联资源 `resourceType`、`category`、`culturalTags`、`summary`、`detail`。
- 游览时长最高 20 分：匹配 `duration`。
- 同行人群最高 15 分：匹配路线和资源的 `suitableCrowd`。
- 出行季节最高 10 分：匹配路线和资源的 `recommendSeason`，`全年` 视为弱匹配。
- 交通方式最高 10 分：自驾和团队大巴可接受较分散点位；步行慢游优先点位相近；公交/客运对距离较远路线适度降权。

返回分数最高的 1-3 条路线。每条路线携带命中原因，例如：

- “命中兴趣：满族文化、非遗体验”
- “适合人群：亲子家庭”
- “季节匹配：夏季”
- “交通方式提示：该路线点位适中，建议自驾或团队交通”

### 动态组合路线

当 Top 1 分数低于 60，或没有可用正式路线时，启动动态组合：

- 从启用资源中按兴趣、人群、季节筛选和打分。
- 半天选择 2-3 个资源。
- 1 天选择 3-4 个资源。
- 2 天 1 晚选择 4-5 个资源，并优先包含 `RURAL_SERVICE` 或适合住宿休闲的资源。
- 排序时优先把经纬度相近的资源放在一起，减少折返。
- 组合路线名称可使用“为你定制的仙人洞镇{主题}路线”。

动态组合路线不写入 `xrt_tour_route`，返回时 `isGenerated=true` 且 `routeId` 为空。

### 距离提示

使用 Haversine 公式计算相邻点位直线距离：

- 0-3km：较近，适合连续游览。
- 3-10km：适中，建议预留交通时间。
- 10km 以上：较远，建议自驾或团队交通。
- 经纬度缺失或格式非法：未知，提示“距离信息暂不可用”。

距离提示只作为规划参考，不等同于真实道路导航距离。

## AI 增强

AI 增强在规则推荐完成后执行。可用条件：

- `BAILIAN_API_KEY` 已配置。
- `ChatModel` 可用。

AI 输入包含：

- 游客偏好摘要。
- 推荐路线的结构化信息。
- 资源节点摘要、标签、适合人群和季节。
- 可选知识库摘要。

AI 只输出面向游客的 `recommendationText`。系统必须保留规则产出的路线 ID、资源 ID、节点顺序、分数和距离提示。

提示词约束：

- 只能基于传入信息说明，不编造系统没有的数据。
- 用简洁中文回答。
- 说明路线适合谁、看什么、怎么组合、文化主题是什么。
- 不生成票价、营业时间、交通班次、实时路况。

AI 调用失败时忽略异常，返回规则解释，并设置 `aiEnhanced=false`。

## 接口设计

新增游客端接口：

```text
POST /api/public/route-recommendations
```

接口不要求登录。若用户已登录，可在后续推荐日志中记录 `userId`。

示例请求：

```json
{
  "interests": ["自然风光", "亲子乡村"],
  "duration": "1天",
  "crowd": "亲子家庭",
  "season": "夏季",
  "transport": "自驾"
}
```

## 前端设计

新增公共页面：

```text
/recommend
```

入口：

- 公共导航栏增加“智能推荐”。
- 路线列表页顶部增加“帮我推荐路线”按钮。

页面结构：

1. 偏好表单：兴趣方向使用多选标签，时长、人群、季节、交通方式使用单选或下拉。
2. 推荐结果：展示 1-3 条路线卡片。已有路线可跳转 `/routes/:id`；动态路线展示“定制推荐”标识。
3. 路线节点：展示资源顺序、资源名称、简介、文化标签、距离提示和推荐理由。

交互：

- 提交时显示加载状态。
- 无结果时提示用户放宽条件。
- AI 不可用时不影响推荐结果展示。
- 提供“重新推荐”按钮，允许修改条件后再次提交。

## 错误处理

- 请求缺少兴趣：返回“请选择至少一个兴趣方向”。
- 必填字段为空：返回对应字段提示。
- 没有启用路线但有启用资源：返回动态组合路线。
- 没有足够资源：返回友好提示，建议后台补充资源标签、适合人群和经纬度。
- 经纬度缺失：跳过距离计算，返回“未知”距离提示。
- AI 失败：保留规则结果。

## 测试计划

后端：

- 推荐接口契约测试：合法请求返回 `items`、`matchScore`、`matchReasons` 和 `resourceStops`。
- 打分测试：兴趣、时长、人群、季节、交通方式均能影响排序。
- fallback 测试：没有高分路线时返回动态组合路线。
- 距离测试：覆盖较近、适中、较远、未知。
- AI 不可用测试：未配置 API Key 时仍返回规则推荐结果。

前端：

- API 类型补充。
- 推荐页面基础渲染测试。
- 表单提交后能展示推荐结果。
- 空结果和加载状态能正常显示。

## 验收标准

- 游客可以在 `/recommend` 提交 5 类偏好并获得推荐结果。
- 推荐结果优先包含已有正式路线，并能跳转到路线详情。
- 当正式路线匹配不足时，系统返回至少一条定制推荐路线。
- 每条结果包含推荐理由、路线节点和距离提示。
- AI 未配置或调用失败时，功能仍可用。
- 后端核心推荐逻辑有测试覆盖。
