# Smartisan Weather Revived

基于锤子天气 8.1.3 逆向对照，使用现代 Android 技术栈重写。目标是尽可能 1:1 还原原版界面、动画和触摸反馈，同时更换天气数据源并使用当前 Android 工具链。

## 开发约束

- 源码全部使用 Kotlin，主包为 `com.smartisan.weather`，目录固定为 `app/src/main/kotlin/com/smartisan/weather/`。
- UI 全面使用 Jetpack Compose Foundation + 自定义 Compose 组件与 Canvas；页面由 Activity.setContent 承载。不要重新引入 XML Layout、RecyclerView 或用 AndroidView 包装旧页面，也不要用 Material 默认组件替换原版外观。
- 使用多 Activity：主天气、城市搜索、城市管理和天气预警分别由独立 Activity 承载。
- 这是无历史包袱的新项目，不需要兼容旧包路径、旧数据库、旧 SharedPreferences 或旧版应用升级流程。不要添加 `com.smartisanos.*`、Java 源码或仅用于迁移旧数据的分支。
- 原版 APK/XML/资源/反编译代码用于确认尺寸、层级、状态机和动画细节；现代化应集中在生命周期、状态管理、数据层和系统 Insets，不应无依据地改写视觉行为。
- 新增或升级依赖前先查阅 Android/Kotlin 官方文档。普通运行时依赖优先使用最新稳定版；Android 构建、编译、压缩和分析工具链可直接跟进官方仓库的最新预览版，以获得最新优化与诊断能力，但升级后必须通过完整构建、测试、Lint 和 Release 产物验证。不要使用过时兼容库。依赖与插件版本以 `gradle/libs.versions.toml` 为准，Gradle 运行版本以 `gradle/wrapper/gradle-wrapper.properties` 为准。

## 项目结构

```text
app/src/main/kotlin/com/smartisan/weather/
├── MainActivity.kt                      # 授权、定位、导航与生命周期
├── SmartisanWeatherApplication.kt
├── custom/                              # 纯 Drawable / 原温度图集资源，无自定义 View
├── bean/SmartisanLocation.kt             # Activity 搜索位置 Parcelable
├── data/                                # Room、DataStore、定位、网络、领域模型
├── appwidget/                           # Glance 小组件与 Compose 配置页
├── ui/
│   ├── components/                       # 原资源 Painter、按压反馈、文字、标题栏
│   ├── main/                             # WeatherScreen、温度/预报、ViewModel
│   ├── search/                           # 搜索、热门城市、嵌套滚动回弹
│   ├── citylist/                         # 城市列表、拖拽排序、预览状态
│   ├── alert/                            # 天气预警
│   ├── startup/                          # Compose 首次说明及定位提示
│   └── navigation/                       # 多 Activity 转场与导航数据
└── util/                                 # 天气资源映射、主题、日志和格式化

app/src/main/res/
├── layout/weather_widget_compact.xml      # 系统桌面小组件选择器的 RemoteViews 预览
├── drawable*/                            # 原版 selector、shape、PNG 与 NinePatch
├── values*/                              # 尺寸、文字、浅色/深色语义颜色
└── anim/                                 # Activity/Dialog 窗口转场资源
```

## 当前架构

- **UI**：纯 Kotlin + Compose Foundation，多 Activity；使用 Canvas 绘制原温度 PNG，原 Drawable/NinePatch 通过 Painter 绘制。无 AndroidView、ComposeView 嵌套或旧页面兼容层。
- **工具链**：Gradle 9.9.3、AGP 9.5.3、Kotlin 2.4.21（AGP 9 内置 Kotlin，由根构建脚本覆盖编译器版本）、KSP 2.3.14、JDK 25（Gradle Daemon）与 Java 17 字节码。
- **核心库**：Room 3.0.3 + SQLite 2.7.1、Activity 1.13.0、Lifecycle 2.11.1、DataStore 1.3.0、Compose BOM 2026.11.01、WorkManager 2.12.0、Glance 1.2.0、Coroutines 1.11.0。
- **状态**：AndroidX ViewModel + Kotlin Coroutines + `StateFlow`，Compose 使用 collectAsStateWithLifecycle，事件使用 repeatOnLifecycle；首次隐私同意前不实例化天气 ViewModel、不发天气请求。
- **数据**：Room 3 + bundled SQLite 保存城市；DataStore Preferences 是温度单位等设置的唯一数据源。
- **网络**：`HttpURLConnection` + `org.json`，统一接入小米天气 `wtr-v3`；中国城市使用混合数据，全球城市使用其 AccuWeather 链路，不使用 Retrofit/Moshi。
- **依赖注入**：Application/Repository 手动单例，不引入 DI 框架。
- **系统 UI**：compileSdk 37.2 / targetSdk 37，页面使用 Compose WindowInsets 分别消费系统栏、刘海和 IME Insets，内容画布仍限制 480dp 居中。
- **定位**：系统 `LocationManager` + AndroidX `LocationManagerCompat` 获取坐标，精确/粗略权限联合申请；ViewModel 管理并发单次定位、取消、城市反查和天气刷新。手动同城刷新强制更新天气，前台自动定位按 5 分钟节流；不引入第三方定位 SDK 或后台定位。策略与官方依据见 `docs/location-refresh.md`。
- **资源**：当前仍使用的原版 PNG、selector、动画和 NinePatch 已从 APK 资源表恢复并由 aapt2 正常编译；未使用的旧资源已按引用清理；不要再用 Compose 渐变替换这些资源。

当前 namespace 为 `com.smartisan.weather`，applicationId 为 `app.smartisanweather.revived`。原版包名 `com.smartisanos.weather` 仅用于逆向对照，不得作为新源码包。

## 构建与验证

```bash
./gradlew testDebugUnitTest  # JVM 单元测试
./gradlew assembleDebug      # Debug APK
./gradlew lintDebug          # Android Lint
./gradlew assembleRelease    # Release APK，包含 R8 与资源压缩
./gradlew connectedDebugAndroidTest  # Compose 交互、绘制和 Room 设备测试
```

提交页面或动画改动前，至少运行：

```bash
./gradlew testDebugUnitTest assembleDebug lintDebug
```

涉及组件尺寸、Insets、触摸或动画的改动还必须安装到模拟器/真机，通过截图、录屏和交互实际验证，不能只以编译通过作为完成标准。

## 天气 API

截至 2026-07-16，应用只使用小米天气 `wtr-v3` 协议链路；中国 `weathercn:` 城市使用小米混合数据，全球 `accu:` 城市由同一接口转接 AccuWeather。没有 Open-Meteo 或其他备用 API。网络失败仍是正常运行时状态，天气仓库会回退到同一城市、同一 provider 的本地缓存。

- 小米天气协议说明：`https://zhuti.designer.xiaomi.com/docs/blog/weatherApi.html#小米天气新接口`
- 天气：`https://weatherapi.market.xiaomi.com/wtr-v3/weather/all`
- 城市搜索：`https://weatherapi.market.xiaomi.com/wtr-v3/location/city/search`
- 坐标反查：`https://weatherapi.market.xiaomi.com/wtr-v3/location/city/geo`
- 中国城市请求 key 为 `weathercn:{9位城市码}`，本地仍可保存九位码；全球城市必须保留服务端返回的完整 `accu:{providerId}`。搜索和坐标反查只接受 `status == 0` 且能通过这两类协议校验的结果，其他前缀必须丢弃。
- 天气请求固定 `days=15`、`appKey=weather20151024`、`sign=zUFJoAR2ZVrDy1vF3D07`、`locale=zh_cn`；`isGlobal` 必须由 key 类型推导，中国为 `false`、全球为 `true`。这些是公开客户端协议中的固定标识，不是用户凭证，不得输出完整请求 URL 到日志。
- `weather/all` 当前会按 `locationKey` 自行规范化实际城市；中国和全球请求传 `latitude=0&longitude=0` 均与城市标准坐标返回一致。此结论不适用于未接入的 minutely API；在增加分钟降水功能前不要为坐标修改 Room schema。
- 城市搜索没有分页，一次最多返回 20 条；UI 不得按结果数量重复请求“下一页”。
- 小米返回给中国和全球城市的天气码使用统一语义，`0..9` 通常只需补成 `00..09`，但必须按文字语义映射到原 View：小米 `20=沙尘暴` 应转换为原 View 的 `31`；不能套用主题 ContentProvider 页面中的另一套紧凑码表。未能语义等价的扩展码必须映射为 `99`。
- 每日核心行数取 `forecastDaily.weather.value` 与 `temperature.value` 的可用交集；逐小时同理。AQI、风、日出日落等可选数组长度不保证一致，缺失时不能补造 `0℃`。
- ISO 8601 时间必须按响应 offset 解析，并把城市 offset 写入天气缓存，供主页面更新时间、城市列表和桌面小组件判断当地昼夜。日出日落在进入原 View 前规范化成 `HH:mm|HH:mm`，避免把 offset 误识别成日落。
- 小米没有原 Smartisan 的过敏指数和“较昨日同期温差”；只映射真实的 `uvIndex`，过敏与温差保持缺失，不能用昨日最高/最低温推算。
- 全球城市当前通常只返回约 5 天逐日预报，AQI 为不可用，预警也可能为空；UI 必须按字段是否真实存在展示，不得根据国家字段补造污染物、紫外线或预警内容。
- 来源归因必须跟随响应：全球城市显示并链接 AccuWeather 归因页，中国城市保持小米混合数据来源说明。
- 缓存 JSON 使用 `provider=xiaomi-v1` 标记；无标记的旧 Smartisan 缓存必须拒绝读取，避免旧数据配上新的来源归因。

## 原版基准

- 应用：Smartisan Weather 8.1.3
- 原版 versionCode：104
- 原版包名：`com.smartisanos.weather`
- 逆向 APK：`Weather_8.1.3.apk`

## 需持续守住的原版关键交互

- 城市管理页支持按柄拖拽、原行隐藏、上下阴影浮层、换位/落位动画、边缘滚动、取消恢复；返回丢弃预览顺序，完成后才用 Room 单事务提交。
- 主页面已恢复城市分页阈值、边界阻尼及五次 ease-out 收拢；天气内容切换、温度刷新滚动、未变化温度抖动、C/F 滑动和背景过渡均按反编译参数恢复。关键参数包括内容 200/50ms、数值滚动 1400ms、抖动 125/250/250ms 加 70ms 延迟、C/F 小温度项 300ms、背景 100ms 延迟加 400ms 过渡。
- 城市拖拽换位与落位分别为 200ms、150ms；搜索结果使用 Compose nestedScroll 弹性滚动，恢复原版无限拖动换算、0.5 拖动倍率、2.5 最大拖动率、黏性流体曲线和 250ms 回弹；不依赖 SmartRefresh 或 DynamicAnimation。
- 首次启动使用说明、系统定位权限与定位城市写入均已贯通；说明使用纯文本展示，不再内置或跳转原版许可/隐私 HTML。
- API 37 大屏强制可调整窗口下，页面背景铺满窗口，原版手机内容画布限制为 480dp 并居中；四边系统栏、刘海和 IME Insets 已在主页面及全部次级页面验证。

## 尚未完成的 1:1 项目

- 仍需在更多密度、字库和厂商设备上建立确定性数据的截图/录屏基线，继续校准少量像素级字体基线、阴影和渲染差异。
- 需要增加超过一屏城市/搜索结果的真机手感回归，校准拖拽边缘滚动、搜索惯性越界回弹与不同刷新率下的节奏。
- 480dp 居中方案仍需在真实平板、折叠/展开、多窗口和侧边挖孔设备补测；这是设备矩阵验证，不是重新设计页面。Compose 迁移后的验证范围与差异见 docs/compose-migration.md。
- 如需正式发布，应另行提供符合项目实际情况的隐私说明；不要恢复或复用原版 Smartisan 协议正文。

不要把“页面能打开”或“静态截图接近”视为 1:1 完成；每项交互都需要在设备上验证按下、拖拽、取消、切页、刷新和生命周期恢复状态。
