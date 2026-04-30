# SESSION.md — kids-common-sdk 开发记录

## 2026-04-30
**目标**：搭建 kids-common-sdk 基础结构
**完成**：
- 创建 Android Library 工程结构
- design/：KidsTheme、KidsTypography、CommonComponents（通用Compose组件）
- data/：ChildProfile、ChildTheme、Subject、UiState
- network/：HttpClientProvider（OkHttp单例+HeaderInterceptor+日志）、ApiResult（safeApiCall）
- navigation/：KidsDeepLink（所有App路由表）、navigateToKidsApp扩展函数
- utils/：DateUtils、TtsManager、UsageGuardManager（防沉迷）
- 配置本地 Maven 发布（publishToMavenLocal）
- 推送到 GitHub

**遗留/待完善**：
- [ ] gradle wrapper 文件需用 Android Studio 打开项目后自动生成
- [ ] 等第一个 App 开发时按需补充 SDK 内容
- [ ] 积分系统 PointSystem 待实现

**下次继续**：创建 kids-habit-app 第一个App，引入此 SDK

