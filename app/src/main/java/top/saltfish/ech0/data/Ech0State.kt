package top.saltfish.ech0.data

/** 当前登录/配置快照（OkHttp 拦截器同步读取用） */
data class Ech0State(
    val baseUrl: String = "",
    val accessToken: String? = null,
    val tokenExpiresAt: Long = 0,
    val username: String = "",
    val userId: String = "",
    val isAdmin: Boolean = false,
    /** 当前实例服务端版本（/api/hello.version）；空表示未知，按旧版行为兜底 */
    val serverVersion: String = "",
    val likedIds: Set<String> = emptySet(),
    val compressImages: Boolean = true,
    /** 编辑器默认图片质量：30 压缩 / 0 原图 / 其他值自定义百分比 */
    val defaultImageQuality: Int = 30,
    /** 画质模式：compressed / original / custom（避免自定义 30% 被误判为压缩） */
    val defaultImageQualityMode: String = "compressed",
    /** 编辑器默认图片格式：webp / jpeg / png / auto */
    val defaultImageFormat: String = "webp",
    val themeMode: String = "system", // system | light | dark
    val serverName: String = "",
    // 品牌优先：默认关闭动态取色、使用纸张背景；用户仍可在「阅读与外观」里开启动态取色或切换背景
    val dynamicColor: Boolean = false,
    val accentSeed: Long = 0xFF0B57D0,
    val backgroundStyle: String = "paper", // default | paper | mist | dusk | custom
    val backgroundImage: String = "",
    val backgroundBlur: Boolean = false,
    val githubRepo: String = "salt-fishes/Ech0-Mobile",
    val autoCheckAppUpdate: Boolean = true,
    val commentEmail: String = "",
    val avatarUrl: String = "",
    val lowDataMode: Boolean = false,
    val commentNickname: String = "",
    val commentWebsite: String = "",
    val commentUseDefault: Boolean = true,
    /** 关闭编辑器时是否先询问保存；设置页以「自动保存草稿」的相反开关呈现 */
    val promptSaveDraft: Boolean = true,
    /** 全局字体缩放：0.85–1.30 */
    val textScale: Float = 1f,
    // ---------- 网络与流量 ----------
    val slowInstanceMode: Boolean = false,
    val wifiOnlyImages: Boolean = false,
    val wifiOnlyMedia: Boolean = false,
    val wifiOnlyUploads: Boolean = false,
    val preloadNextPage: Boolean = true,
    val feedCacheTtlMinutes: Int = 3,
    val lowDataAvatars: Boolean = true,
    val lowDataImages: Boolean = true,
    val lowDataExtensionCovers: Boolean = true,
    val lowDataExtensionMeta: Boolean = true,
    // ---------- 阅读与外观 ----------
    val lineHeightScale: Float = 1f,
    val linkOpenMode: String = "inApp", // inApp | system
    val feedImageQuality: String = "standard", // standard | high | original
    val codeFont: String = "monospace", // monospace | serif
    val autoPlayGif: Boolean = true,
    val autoPlayVideo: Boolean = false,
    val showRelativeTime: Boolean = true,
    val amoledBlack: Boolean = false,
    val highContrast: Boolean = false,
    val reduceMotion: Boolean = false,
    val statusBarIconMode: String = "auto", // auto | light | dark
    val backgroundDim: Float = 0f,
    // ---------- 编辑 ----------
    val defaultLayout: String = "waterfall",
    val defaultPrivate: Boolean = false,
    val defaultTags: List<String> = emptyList(),
    val uploadConcurrency: Int = 2,
    val stripExif: Boolean = true,
    val uploadRetryCount: Int = 1,
    val publishConfirm: Boolean = false,
    // ---------- 评论 ----------
    val commentSort: String = "oldest", // oldest | newest
    val commentConfirm: Boolean = false,
    // ---------- 高级与存储 ----------
    val updateCheckIntervalHours: Int = 24,
    val customUserAgent: String = "",
    val proxyUrl: String = "",
    /** 图床上传；token 落盘加密，见 ImageBed.kt */
    val imageBed: ImageBedConfig = ImageBedConfig(),
    val imageCacheMaxMb: Int = 150,
    val autoCleanCache: Boolean = true
)

/** 已保存实例：只存地址与显示名，不存 token */
data class SavedInstance(
    val baseUrl: String,
    val name: String = "",
    val lastUsedAt: Long = 0
)

/** 按实例隔离的评论身份 */
data class StoredCommentIdentity(
    val nickname: String,
    val email: String,
    val website: String,
    val useDefault: Boolean = true
)
