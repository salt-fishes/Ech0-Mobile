# Ech0 Mobile 架构说明

本文档描述当前代码分层、目录职责与扩展约定。目标是在单模块内保持清晰边界：页面只关心展示与交互，业务规则落在 repo / data 层，网络细节集中在 `data/net` 与 `data/api`。

## 分层

```
ui (页面 / 通用组件 / 一次性事件)
  ↓ 只调用 repo 与 data 门面
data/repo (PostStore / SiteStore / EchoDetailRepository / CommentSubmitter / ContentBus)
  ↓
data/api (ApiCore + 各领域 API 实现) → data/net (HttpClients / UrlUtils / 网络策略与诊断)
data (Models / Ech0State / Ech0Store / DiskCache / ImageBed / Likes)
publish (草稿 / 队列 / 后台上传) ↔ work (PublishWorker)
```

依赖方向保持单向：

- `ui` 可以依赖 `data`、`publish`、`ui/common`、`ui/events`；页面之间不直接互相引用内部状态。
- `data` 不依赖 `ui`（`ContentBus` / `PublishBus` 用 Compose runtime 的状态计数器做失效通知，属于约定的轻量例外）。
- 通用 UI 组件不依赖具体页面；页面专属组件留在各自功能包内。

## 目录地图

| 路径 | 职责 |
| --- | --- |
| `data/Models.kt` | 接口与业务模型（Echo、Comment、ConnectInfo 等） |
| `data/Ech0State.kt` | 本地状态快照与设置数据类（`Ech0State`、`SavedInstance`、`StoredCommentIdentity`） |
| `data/Ech0Store.kt` | DataStore 读写、登录态、偏好设置、草稿/队列存储、CookieJar、令牌加密 |
| `data/ServerCompat.kt` | 服务端版本解析与能力矩阵（reactions / 成员发布 / Meting 配置）、发布与作者权限、远端版本缓存 |
| `data/Api.kt` | **唯一对外 API 门面 `Ech0Api`**，全部方法委托给 `data/api/*` |
| `data/api/ApiCore.kt` | OkHttp 客户端、鉴权/刷新拦截器、信封解析、错误与诊断、验证码 PoW |
| `data/api/SiteApi.kt` | 实例探测、初始化、登录/登出、当前用户、Connect 配置 |
| `data/api/EchoApi.kt` | 时间线、说说增删改、点赞 / reactions、标签、热力图 |
| `data/api/CommentApi.kt` | 评论表单、评论列表、发表评论、本站验证码 |
| `data/api/MediaApi.kt` | 文件上传、外链图片登记、删除文件 |
| `data/api/ExtensionApi.kt` | GitHub / B 站 / X 推文等扩展元数据 |
| `data/api/MusicApi.kt` | 音乐直链解析、meting API 与缓存 |
| `data/api/RemoteApi.kt` | 友链远端实例的说说、评论、点赞 / reactions、验证码 |
| `data/net/HttpClients.kt` | 共享 OkHttpClient 与 UA |
| `data/net/UrlUtils.kt` | `canonicalBaseUrl`、`resolveUrlWithBase`、`hostOf`、`displayUrl` |
| `data/repo/PostStore.kt` | 信息流查询/实体缓存与失效 |
| `data/repo/SiteStore.kt` | 站点设置、当前用户、标签、Connect 等轻量缓存 |
| `data/repo/ContentBus.kt` | 发布/编辑/删除/点赞/评论后的跨页失效通知 |
| `data/repo/EchoDetailRepository.kt` | 详情数据目标 `EchoDetailTarget`、详情缓存与并行加载、`CommentSubmitter` |
| `data/Likes.kt` | 点赞会话计数、乐观更新、reactions 切换与远端 key 规则 `LikeController` |
| `publish/` + `work/` | 草稿、发送队列、后台上传、待删文件清理 |
| `ui/AppRoot.kt` | 根组件：主题、背景、标签页、Overlay 路由、全局提示 |
| `ui/AppNav.kt` | `Overlay`、`AppNav`、`Branding` |
| `ui/FloatingDock.kt` / `LaunchSplash.kt` / `PublishProgressBanner.kt` / `SystemBarsEffect.kt` | 根布局独立组件 |
| `ui/setup/SetupScreen.kt` | 首次连接设置 |
| `ui/events/AppEvents.kt` | 一次性 UI 事件：`TimelineTagBus`、`CommentFocusBus`、`ImageViewerBus`、`ExportImageBus`、`ComposerBus` |
| `ui/common/` | 设计体系与通用组件：`Design`、`FeedUi`、`EchoContent`、`EchoLikeState`、`MarkdownText`、`MediaGrid`、`ImageViewer`、`ExportImage`、`CommentComposer`、扩展卡片等 |
| `ui/timeline/` | 首页时间线（`TimelineScreen` 状态与列表，`EchoCard` 卡片） |
| `ui/hub/` | 友链（`HubScreen` 聚合与筛选，`HubComponents` 展示组件） |
| `ui/detail/` | 详情页：`EchoDetailScreen` 为本站/友链共用实现，`DetailScreen` / `RemoteDetailScreen` 为薄入口 |
| `ui/discover/` | 发现页与 Zen 卡片 |
| `ui/composer/` | 发布编辑器（主表单 / 图片网格 / 扩展编辑 / 弹窗 / 图片编辑） |
| `ui/me/` | 我的、登录、设置、草稿与队列、关于、外观裁切、更新弹窗 |

## 关键数据流

### 信息流（首页 / 友链）

1. 页面 `load()` 调用 `PostStore.query`（本站）或 `Ech0Api.remoteEchoPage`（友链），并在 IO 线程读写 `DiskCache`。
2. 发布 / 编辑 / 删除后 `ContentBus.notifyXxx()` 自增 revision；首页与友链监听后刷新，`PostStore` 负责实体 patch 与查询失效。
3. 友链按来源分页，跨来源以 `hubKey(sourceUrl, echoId)` 去重与作为 LazyColumn key；来源筛选只作用于已加载列表。
4. 刷新失败保留旧列表，只展示可重试的错误卡片。

### 说说详情（本站 / 友链共用）

1. 入口：`DetailScreen(echoId)` / `RemoteDetailScreen(sourceUrl, echoId)` 构造 `EchoDetailTarget.Local` / `Remote`，交给 `EchoDetailScreen`。
2. `EchoDetailRepository.loadCache` 先显示缓存；`fetch` 并行请求正文、评论（友链额外请求实例信息），失败降级规则不变；`saveCache` 写回磁盘。
3. 点赞统一走 `rememberEchoLike`：按 `ServerCompat` 判断当前实例版本，旧版使用 `fav_count` + 单向 like，5.9.5+ 使用 `reactions[key = "like"]` 与 `PUT/DELETE /api/echo/{id}/reactions/like`（可取消）；计数来自 `LikeController`，已赞状态本地持久化并以服务端 `reacted` 校准，失败回滚并提示。
4. 评论提交统一走 `CommentSubmitter.submit`：表单 → 关闭检查 → 验证码 → 蜜罐等待 → 提交，token 过期自动重试一次；UI 只负责 `sending` 与提示文案。
5. 跨页请求：首页/友链评论入口通过 `CommentFocusBus.request(focusKey)` 请求详情自动聚焦输入框。

### 说说内容渲染

`EchoContent` 负责正文 Markdown、媒体网格、扩展卡片、标签的统一渲染与间距；卡片头部、操作行、过渡 key 由调用方提供。点赞/评论/分享操作行由 `EchoActionsRow` 统一。

## 服务端版本适配（ServerCompat）

Ech0 服务端不同版本存在协议与权限差异，客户端不按版本号写死，而是读取实例版本后自动切换能力：

| 服务端版本 | 点赞 | 发布 / 改删 | Meting 音乐 |
| --- | --- | --- | --- |
| `< 5.9.5`（或版本未知） | 旧 `PUT /api/echo/like/{id}` + `fav_count`，单向不可取消 | 仅管理员 | 未配置时回退默认公共源 |
| `5.9.5 – 5.x` | `reactions[key="like"]` + `PUT/DELETE /api/echo/{id}/reactions/like`，可取消 | 仅管理员 | 同上 |
| `>= 6.0.0` | 同上 | 任意已登录成员可发布；作者本人或管理员可编辑/删除 | 只使用站点/来源实例配置的 `meting_api`，未配置显示「未配置音乐源」 |

- **版本来源**：本站取 `/api/hello.version`（`SiteStore.self` 的 `/api/connect.version` 兜底）；友链取 `/api/connects/info[].version`、`/api/connect.version`，写入 `ServerCompat` 的远端版本表。版本与 `userId` 持久化在 `Ech0Store.serverVersion` / `userId`（DataStore key 为新增，旧数据按空字符串加载）。
- **刷新时机**：App 启动后台同步、`SiteStore.hello()` 成功（安装引导 / 设置页）、登录成功后、`AppRoot` 检测到实例地址变化、设置页保存地址或测试连接成功；切换实例时清空版本与远端版本表。
- **权限判断**：`canPublishEcho(state)` 与 `canManageEcho(state, echo)` 只依赖 `Ech0State.serverVersion`、`isAdmin`、`userId`、`echo.user_id`；AppRoot / AppNav / ComposerSheet / TimelineScreen / EchoCard / EchoDetailScreen 统一使用，不再直接判断 `isAdmin`。
- **登录逻辑**：任何账号都可登录；登录成功后 `SiteApi.login` 同步 `/api/user`（含 `id`）并刷新 `/api/hello`。未登录或旧版非管理员点发布时弹登录/权限提示，从发布入口触发登录成功后自动打开发布页；旧版已登录非管理员提示切换管理员账号。`ACCOUNT_DISABLED` 映射为账号停用提示。
- **未知版本**：`serverCapsForVersion(null / 无法解析)` 返回 `ServerCaps.Legacy`，完全按旧版行为兜底，拿到版本后自动升级到新协议。

本地 mock 支持切换模式验证两类服务端（均默认旧版 `5.8.2`）：

```bash
MOCK_SERVER_VERSION=6.0.1 node mock/server.mjs            # v6 管理员
MOCK_SERVER_VERSION=6.0.1 MOCK_ROLE=member node mock/server.mjs   # v6 普通成员
MOCK_SERVER_VERSION=6.0.1 MOCK_METING_EMPTY=1 node mock/server.mjs # 未配置音乐源
```

## 事件与通信约定

- **数据失效**：`data/repo/ContentBus`（feed/detail 失效）与 `publish/PublishBus`。
- **一次性 UI 事件**：`ui/events/AppEvents.kt`。新增类似「请求另一个页面执行动作」时放这里，避免在页面文件顶层定义全局 object。
- **轻提示**：`ui/common/FeedUi.kt` 的 `AppMessages.show(...)`，由 `AppRoot` 挂载。
- **返回栈**：`ui/AppNav.kt` 的 `Overlay` 表示覆盖层，`AppNav` 提供页面跳转回调；不要在页面里直接操纵根状态。

## 设计系统与动效（M3E）

- **主题**：`ui/common/Design.kt` 的 `Ech0Theme` 使用 `MaterialExpressiveTheme` + `MotionScheme.expressive()`，保留纸面背景与自定义强调色；标题/按钮/计数统一使用 `*Emphasized` 字体变体。
- **形状**：图标徽章、空态图标、选中态、Dialog 图标用 `MaterialShapes`（`Ech0ShapeBadge` / `rememberMorphShape`），不再普遍使用纯圆底。
- **对话框**：统一用 `Ech0Dialog` / `ConfirmDialog`（extraLarge 圆角 + tonal 面板 + 形状徽章 + 弹簧入场），不要再直接新增 `AlertDialog`。
- **加载**：统一用 `Ech0Loading`（`LoadingIndicator` / `ContainedLoadingIndicator`）与 `Ech0LinearWavyProgress`，不要新增 `CircularProgressIndicator`。
- **动效基元**（`ui/common/Motion.kt`）：`ech0PressScale`（按压缩放）、`ech0Enter`（一次性入场，`rememberSaveable` 防止滚动回放）、`Ech0AnimatedText`（数字/状态切换）。所有动效必须走 `LocalReduceMotion`，开启「减少动效」时直接到位。
- **标签**：统一用 `Ech0Chip`（tonal pill + 按压缩放）或 `TagChip`，不再直接使用 `AssistChip` / `InputChip` / `SuggestionChip`。

## 测试

单元测试位于 `app/src/test/java/top/saltfish/ech0`：

- `data/`：URL 规范化、图片床、音乐链接解析、更新检查、网络调用封装、`ServerCompat`（版本能力/权限/点赞映射/错误文案）
- `data/net/`：UrlUtils、CallAwait
- `data/repo/`：`EchoDetailTarget` key 规则、评论重试判定
- `ui/common/`、`ui/hub/`：分享文案、Hub 去重 key

纯逻辑优先抽成无 Android 依赖的函数/对象，便于直接单测。

## 新增功能指引

1. 新接口：在 `data/api/` 对应领域对象中实现，再在 `Ech0Api` 门面加一行委托；不要在 UI 中直接拼 `Request`。
2. 新页面：放 `ui/<feature>/`；若为覆盖层，在 `Overlay` 增加 case 并在 `AppRoot` 的 `when` 中挂载。
3. 重复展示逻辑：先检查 `ui/common/` 是否已有通用组件（内容区、操作行、顶栏底衬、空态、错误卡片、弹出面板），能在现有组件上加参数就不要复制。
4. 跨页刷新：使用 `ContentBus` 通知；跨页动作使用 `ui/events`。
5. 改完至少运行 `:app:compileDebugKotlin :app:testDebugUnitTest`，涉及 UI 时在 `sdk37` 模拟器走一遍主路径。
