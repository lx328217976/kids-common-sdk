# kids-common-sdk

各 App 共享的基础 SDK，包含：设计系统、网络层、通用数据模型、导航路由、工具类。

## 模块结构

```
sdk/src/main/kotlin/com/lx/kids/sdk/
├── design/          # 主题、颜色、字体、通用 Compose 组件
├── data/            # 通用数据模型（ChildProfile、UiState 等）
├── network/         # OkHttp + Retrofit 封装（HttpClientProvider、ApiResult）
├── navigation/      # DeepLink 路由表（KidsDeepLink）
└── utils/           # 工具类（DateUtils、TtsManager、UsageGuardManager）
```

## 引用方式

1. 发布到本地 Maven：
```bash
./gradlew :sdk:publishToMavenLocal
```

2. 在各 App 的 `build.gradle.kts` 中引入：
```kotlin
repositories { mavenLocal() }
dependencies {
    implementation("com.lx.kids:common-sdk:1.0.0")
}
```

## 使用示例

```kotlin
// 网络请求
HttpClientProvider.init { tokenStorage.getToken() }
val retrofit = HttpClientProvider.createRetrofit("https://api.example.com/")

// 跨 App 跳转
context.navigateToKidsApp(KidsDeepLink.Study.MATH)

// TTS 朗读
TtsManager.init(context)
TtsManager.speak("你好，小朋友！")

// 防沉迷
UsageGuardManager.startSession(context, childId = 1L)
val status = UsageGuardManager.checkStatus(context, childId = 1L, limitMinutes = 60)
```

