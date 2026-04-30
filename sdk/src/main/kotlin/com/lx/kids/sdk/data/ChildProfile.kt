package com.lx.kids.sdk.data

/**
 * 孩子档案 —— 所有 App 通用的核心数据模型
 */
data class ChildProfile(
    val id: Long = 0,
    val name: String,
    val age: Int,
    val grade: String,           // "幼儿园小班" / "小学一年级" 等
    val avatarEmoji: String = "🧒",
    val totalPoints: Int = 0,
    val consecutiveDays: Int = 0,
    val lastCheckInDate: String = "",
    val themeType: ChildTheme = ChildTheme.fromAge(age)
)

/**
 * 孩子主题类型（根据年龄自动确定）
 */
enum class ChildTheme {
    GIRL_PINK,   // 5岁以下，粉色系
    BOY_BLUE,    // 6岁以上，蓝色系
    NEUTRAL;     // 通用

    companion object {
        fun fromAge(age: Int): ChildTheme = when {
            age <= 6 -> GIRL_PINK
            else -> BOY_BLUE
        }
    }
}

/**
 * 积分变更事件
 */
data class PointEvent(
    val childId: Long,
    val delta: Int,              // 正数：获得；负数：消费
    val reason: String,
    val timestamp: Long = System.currentTimeMillis()
)

/**
 * 学习科目
 */
enum class Subject(val displayName: String, val emoji: String) {
    CHINESE("语文", "📖"),
    MATH("数学", "🔢"),
    ENGLISH("英语", "🔤"),
    KINDERGARTEN("幼儿启蒙", "🌈"),
    HABIT("习惯养成", "✅")
}

/**
 * 通用 UI 状态封装
 */
sealed class UiState<out T> {
    object Loading : UiState<Nothing>()
    data class Success<T>(val data: T) : UiState<T>()
    data class Error(val message: String, val throwable: Throwable? = null) : UiState<Nothing>()
}

