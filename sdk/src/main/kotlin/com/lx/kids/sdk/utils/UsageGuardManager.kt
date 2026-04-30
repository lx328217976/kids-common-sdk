package com.lx.kids.sdk.utils

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit

/**
 * 防沉迷管理器
 * 记录今日使用时长，超出家长设定限制时触发回调
 *
 * 用法：
 *   UsageGuardManager.startSession(context, childId = 1L)
 *   UsageGuardManager.endSession(context, childId = 1L)
 *   val status = UsageGuardManager.checkStatus(context, childId = 1L, limitMinutes = 60)
 */
object UsageGuardManager {

    private const val PREFS_NAME = "kids_usage_guard"

    private fun prefs(context: Context): SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private fun todayKey(childId: Long) = "usage_${childId}_${DateUtils.today()}"
    private fun sessionStartKey(childId: Long) = "session_start_$childId"

    /** 开始一次使用会话，记录开始时间 */
    fun startSession(context: Context, childId: Long) {
        prefs(context).edit {
            putLong(sessionStartKey(childId), System.currentTimeMillis())
        }
    }

    /** 结束会话，累计今日使用时长（分钟） */
    fun endSession(context: Context, childId: Long) {
        val startTime = prefs(context).getLong(sessionStartKey(childId), 0L)
        if (startTime == 0L) return

        val durationMinutes = ((System.currentTimeMillis() - startTime) / 1000 / 60).toInt()
        val key = todayKey(childId)
        val current = prefs(context).getInt(key, 0)
        prefs(context).edit {
            putInt(key, current + durationMinutes)
            remove(sessionStartKey(childId))
        }
    }

    /** 获取今日已使用分钟数 */
    fun getTodayUsageMinutes(context: Context, childId: Long): Int =
        prefs(context).getInt(todayKey(childId), 0)

    /** 检查使用状态 */
    fun checkStatus(
        context: Context,
        childId: Long,
        limitMinutes: Int,
        warningThresholdMinutes: Int = 10
    ): UsageStatus {
        val used = getTodayUsageMinutes(context, childId)
        val remaining = limitMinutes - used
        return when {
            remaining <= 0 -> UsageStatus.LimitReached
            remaining <= warningThresholdMinutes -> UsageStatus.Warning(remaining)
            else -> UsageStatus.Normal
        }
    }
}

sealed class UsageStatus {
    object Normal : UsageStatus()
    data class Warning(val remainingMinutes: Int) : UsageStatus()
    object LimitReached : UsageStatus()
}

