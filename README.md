<p align="center"><img src="docs/tokicanvas-header.svg" width="100%" alt="TokiCanvas · Codesign"></p>

# TokiCanvas

Toki 系列的非官方 Android pixiv 客户端。基于 [Rinrroy/Pexiov](https://github.com/Rinrroy/Pexiov) 的 AGPL-3.0 二次开发，以内容为中心重新实现 Codesign 界面。

> 当前：**Test.5** 测试预览，[下载 TokiCanvasTest.5.apk](https://github.com/ichiyotsu/TokiCanvas/releases/download/preview-Test.5/TokiCanvasTest.5.apk)。425 项 JVM 单元测试与签名核验通过；Test.1–4 可直接覆盖安装。真机界面、帧率、功耗和账号登录仍待验收。本项目与 pixiv 官方无关。

## 功能方向

- 浏览推荐、排行榜、关注动态，按标签与关键词搜索作品。
- 插画、漫画、小说阅读及动图；本地星标、本人账号收藏及原有下载流程。
- Codesign 浮动标题、导航胶囊、四档主栏材质，以及共享按钮、筛选、设置、弹窗和统一动效；保留顶栏渐进模糊。

Test.5 在 Codesign 几何基础上统一高斯材质与渐进高斯顶栏，类别栏悬浮，详情底部合并操作胶囊，并同步 Pexiov v1.7.0 / v1.7.0.1 的精选性能优化。功能仍在逐项验证，详细迁移范围与已知限制见 [Test.2 迁移说明](docs/CODESIGN_MIGRATION.md)，初版记录见 [Test.1 候选说明](TOKICANVAS.md)。

候选源码开始将产品导航、窗口适配与 Codesign 展示从上游页面组织中独立出来，Pixiv 业务和渲染核心仍复用上游。见 [产品架构与后续开发原则](docs/PRODUCT_ARCHITECTURE.md)。

## 构建

Android 13+。Kotlin / Jetpack Compose，Gradle 构建 JDK 25，Android SDK 37.2；安装 Build Tools 36.0.0/37.0.0。

```bash
./gradlew :app:testDebugUnitTest :app:assembleDebug
```

测试包身份：`com.ichiyotsu.tokicanvas.test`。不要用其他项目签名覆盖安装。

## 开源

本项目沿用 [AGPL-3.0](LICENSE)，保留 Pexiov 原作者及所有上游许可。原始业务架构来自 Rinrroy/Pexiov；NexioUI 与 SoftGlass 各自许可保留（[renderer/LICENSE](renderer/LICENSE)）。完整上游致谢和功能说明见 [Pexiov README](https://github.com/Rinrroy/Pexiov)。遵守 pixiv 服务条款，按本人账号权限使用。

感谢 Pexiov、Hikari-Pixiv、NexioUI、SoftGlass、Jetpack Compose、Coil 等开源项目与贡献者。
