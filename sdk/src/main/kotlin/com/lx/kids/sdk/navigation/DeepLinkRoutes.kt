package com.lx.kids.sdk.navigation

import android.content.Context
import android.content.Intent
import android.net.Uri

/**
 * 所有 App 的 DeepLink 路由表
 * 统一在 kids-common-sdk 中定义，各 App 引用，不互相依赖
 *
 * Scheme 格式：kids://{host}/{path}
 */
object KidsDeepLink {

    const val SCHEME = "kids"

    /** 习惯养成 App */
    object Habit {
        const val HOST = "habit"
        const val HOME = "kids://habit/home"
        const val TASK_LIST = "kids://habit/tasks"
        const val REWARDS = "kids://habit/rewards"
        const val CHECK_IN = "kids://habit/checkin"
        fun profile(childId: Long) = "kids://habit/profile/$childId"
    }

    /** 知识学习 App */
    object Study {
        const val HOST = "study"
        const val HOME = "kids://study/home"
        const val MATH = "kids://study/math"
        const val MATH_DRILL = "kids://study/math/drill"     // 口算闯关
        const val CHINESE = "kids://study/chinese"
        const val ENGLISH = "kids://study/english"
        const val WRONG_BOOK = "kids://study/wrongbook"
    }

    /** 故事绘本 App */
    object Story {
        const val HOST = "story"
        const val HOME = "kids://story/home"
        fun detail(storyId: Long) = "kids://story/detail/$storyId"
    }

    /** 家长控制台 App */
    object Parent {
        const val HOST = "parent"
        const val DASHBOARD = "kids://parent/dashboard"
        const val REPORT = "kids://parent/report"
        const val SETTINGS = "kids://parent/settings"
        const val REWARD_APPROVAL = "kids://parent/reward/approval"
    }
}

/**
 * DeepLink 跳转扩展函数
 * 使用：context.navigateToKidsApp(KidsDeepLink.Study.MATH)
 */
fun Context.navigateToKidsApp(deepLink: String) {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(deepLink)).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    if (intent.resolveActivity(packageManager) != null) {
        startActivity(intent)
    } else {
        android.util.Log.w("KidsNav", "目标 App 未安装，无法跳转：$deepLink")
    }
}

