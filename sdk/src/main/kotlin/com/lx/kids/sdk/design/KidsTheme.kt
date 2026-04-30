package com.lx.kids.sdk.design

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// ========== 颜色系统 ==========

/** 通用主色 */
val KidsPrimary = Color(0xFF4FC3F7)       // 天蓝
val KidsSecondary = Color(0xFFFFB74D)     // 温暖橙
val KidsSuccess = Color(0xFF66BB6A)       // 成功绿
val KidsError = Color(0xFFEF5350)         // 错误红
val KidsBackground = Color(0xFFF8F9FA)   // 背景灰白

/** 女儿主题（5岁）粉色系 */
val KidsGirlPrimary = Color(0xFFF48FB1)
val KidsGirlSecondary = Color(0xFFCE93D8)
val KidsGirlBackground = Color(0xFFFFF0F5)

/** 儿子主题（9岁）蓝绿系 */
val KidsBoyPrimary = Color(0xFF29B6F6)
val KidsBoySecondary = Color(0xFF26C6DA)
val KidsBoyBackground = Color(0xFFF0F8FF)

/** 家长主题 深蓝系 */
val KidsParentPrimary = Color(0xFF1565C0)
val KidsParentSecondary = Color(0xFF0288D1)
val KidsParentBackground = Color(0xFFFFFFFF)

// ========== 主题 ==========

private val DefaultColorScheme = lightColorScheme(
    primary = KidsPrimary,
    secondary = KidsSecondary,
    background = KidsBackground,
    error = KidsError,
)

@Composable
fun KidsTheme(
    colorScheme: androidx.compose.material3.ColorScheme = DefaultColorScheme,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = colorScheme,
        typography = KidsTypography,
        content = content
    )
}

/** 根据孩子年龄获取对应主题颜色 */
fun getChildColorScheme(age: Int) = when {
    age <= 6 -> lightColorScheme(
        primary = KidsGirlPrimary,
        secondary = KidsGirlSecondary,
        background = KidsGirlBackground,
    )
    else -> lightColorScheme(
        primary = KidsBoyPrimary,
        secondary = KidsBoySecondary,
        background = KidsBoyBackground,
    )
}

