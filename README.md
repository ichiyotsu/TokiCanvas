<p align="center">
  <img src="docs/tokicanvas-header.svg" width="100%" alt="TokiCanvas · Codesign">
</p>

<p align="center">
  <a href="https://github.com/ichiyotsu/TokiCanvas/releases/tag/preview-Test.12"><img src="https://img.shields.io/badge/APK-Test.12-6366f1?labelColor=555555&amp;style=flat" alt="APK: Test.12"></a>
  <a href="https://github.com/ichiyotsu/TokiCanvas/releases/tag/preview-Test.12"><img src="https://img.shields.io/badge/Last%20update-2027--01--01-4cba49?labelColor=555555&amp;style=flat" alt="Last update: 2027-01-01"></a>
</p>

TokiCanvas 是 Toki 系列的非官方 Android pixiv 客户端，以作品内容为中心，采用 [Codesign](https://github.com/ichiyotsu/Codesign) 的独立界面与交互设计。项目处于测试阶段，尚未发布正式版。

## 特性

- 浏览推荐、排行榜与关注动态，按标签和关键词搜索作品。
- 阅读插画、漫画、小说，支持动图及按本人账号权限收藏、下载。
- 统一悬浮主副标题、72dp 纯图标导航胶囊、柔和边缘、四档高斯材质与Test.6 原生渐进模糊，支持长标题滚动和轻微长按拉伸。
- 手机、横屏和平板窗口自适应，优先保证作品阅读和常用操作。

当前 Test.12 包含独立导航架构、搜索范围、排行与作品评论查看、阅读间距设置、本仓库内置更新、镜像高斯封面反射、悬浮排行分类、独立底栏搜索、我的与喜欢分层入口、作者卡与评论组合、作品边缘渐隐和相关推荐标题切换、图标长按标签。详情见 [产品架构](docs/PRODUCT_ARCHITECTURE.md) 与 [Test.12 Release](https://github.com/ichiyotsu/TokiCanvas/releases/tag/preview-Test.12)。

## 兼容性与使用

- Android 12–17（最低 API 31；目标 API 37）。Android 12/12L 的渐进顶栏使用可读的渐变遮罩，悬浮胶囊保留普通高斯模糊。当前预览版：[TokiCanvasTest.12.apk](https://github.com/ichiyotsu/TokiCanvas/releases/download/preview-Test.12/TokiCanvasTest.12.apk)。
- Test.1–11 可使用同签名直接覆盖升级，无需卸载；Test.6 起可尝试应用内检查本仓库 Test 更新。正式版尚未发布。
- Test.12 发布验证包含全量 JVM 单元测试、Debug/Release 构建与 APK 原签名核验，实际结果见 Release。真实设备的画面效果、功耗、帧率、账号登录及安装权限交接仍待实测。
- 各版本变更及安装说明见 [Releases](https://github.com/ichiyotsu/TokiCanvas/releases)。

## 开发与许可

Android 基于 Kotlin / Jetpack Compose；需要 JDK 25 和 Android SDK 37.2，安装 Build Tools 36.0.0/37.0.0。

```bash
./gradlew :app:testDebugUnitTest :app:assembleDebug
```

测试包名为 `com.ichiyotsu.tokicanvas.test`，发布时保持原有签名。开发迁移与已知限制见 [迁移说明](docs/CODESIGN_MIGRATION.md) 及 [变更记录](TOKICANVAS.md)。

TokiCanvas 是源自 [Rinrroy/Pexiov](https://github.com/Rinrroy/Pexiov) 的独立二次开发项目，沿用 [AGPL-3.0](LICENSE)，保留原作者署名、全部源码提交历史和上游许可。渲染器的独立许可见 [renderer/LICENSE](renderer/LICENSE)。完整上游致谢见 [Pexiov README](https://github.com/Rinrroy/Pexiov)。本项目与 pixiv 官方无关，请遵守 pixiv 服务条款并按本人账号权限使用。

感谢 Pexiov、Hikari-Pixiv、NexioUI、SoftGlass、Jetpack Compose、Coil 等开源项目与贡献者。
