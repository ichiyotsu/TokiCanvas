<p align="center">
  <img src="docs/tokicanvas-header.svg" width="100%" alt="TokiCanvas · Codesign">
</p>

<p align="center">
  <a href="https://github.com/ichiyotsu/TokiCanvas/releases/tag/preview-Test.5"><img src="https://img.shields.io/badge/APK-Test.5-6366f1?labelColor=555555&amp;style=flat" alt="APK: Test.5"></a>
  <a href="https://github.com/ichiyotsu/TokiCanvas/releases/tag/preview-Test.5"><img src="https://img.shields.io/badge/Last%20update-2026--12--29-4cba49?labelColor=555555&amp;style=flat" alt="Last update: 2026-12-29"></a>
</p>

TokiCanvas 是 Toki 系列的非官方 Android pixiv 客户端，以作品内容为中心，采用 [Codesign](https://github.com/ichiyotsu/Codesign) 的独立界面与交互设计。项目处于测试阶段，尚未发布正式版。

## 特性

- 浏览推荐、排行榜与关注动态，按标签和关键词搜索作品。
- 阅读插画、漫画、小说，支持动图及按本人账号权限收藏、下载。
- 统一悬浮标题、导航胶囊、四档主栏材质、渐进高斯模糊、筛选与共享操作。
- 手机、横屏和平板窗口自适应，优先保证作品阅读和常用操作。

当前的 Test.5 已同步上游精选性能优化；新版独立导航架构与后续开发说明见 [产品架构](docs/PRODUCT_ARCHITECTURE.md)。尚未发版的候选功能不作为当前 APK 的可用功能承诺。

## 兼容性与使用

- Android 13 及以上。当前预览版：[TokiCanvasTest.5.apk](https://github.com/ichiyotsu/TokiCanvas/releases/download/preview-Test.5/TokiCanvasTest.5.apk)。
- Test.1–4 可使用同签名直接覆盖升级，无需卸载；正式版尚未发布。
- Test.5 已通过 425 项 JVM 单元测试与 APK 签名核验。真实设备的画面效果、功耗、帧率与账号登录仍待验收。
- 各版本变更及安装说明见 [Releases](https://github.com/ichiyotsu/TokiCanvas/releases)。

## 开发与许可

Android 基于 Kotlin / Jetpack Compose；需要 JDK 25 和 Android SDK 37.2，安装 Build Tools 36.0.0/37.0.0。

```bash
./gradlew :app:testDebugUnitTest :app:assembleDebug
```

测试包名为 `com.ichiyotsu.tokicanvas.test`，发布时保持原有签名。开发迁移与已知限制见 [迁移说明](docs/CODESIGN_MIGRATION.md) 及 [变更记录](TOKICANVAS.md)。

TokiCanvas 是源自 [Rinrroy/Pexiov](https://github.com/Rinrroy/Pexiov) 的独立二次开发项目，沿用 [AGPL-3.0](LICENSE)，保留原作者署名、全部源码提交历史和上游许可。渲染器的独立许可见 [renderer/LICENSE](renderer/LICENSE)。完整上游致谢见 [Pexiov README](https://github.com/Rinrroy/Pexiov)。本项目与 pixiv 官方无关，请遵守 pixiv 服务条款并按本人账号权限使用。

感谢 Pexiov、Hikari-Pixiv、NexioUI、SoftGlass、Jetpack Compose、Coil 等开源项目与贡献者。
