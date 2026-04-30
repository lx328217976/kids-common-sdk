package com.lx.kids.sdk.utils

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * 日期工具类
 */
object DateUtils {

    private const val DATE_FORMAT = "yyyy-MM-dd"
    private const val DATETIME_FORMAT = "yyyy-MM-dd HH:mm:ss"

    fun today(): String = formatDate(Date())

    fun formatDate(date: Date): String =
        SimpleDateFormat(DATE_FORMAT, Locale.CHINA).format(date)

    fun formatDateTime(date: Date): String =
        SimpleDateFormat(DATETIME_FORMAT, Locale.CHINA).format(date)

    fun isToday(dateStr: String): Boolean = dateStr == today()

    fun isYesterday(dateStr: String): Boolean {
        val yesterday = Date(System.currentTimeMillis() - 24 * 60 * 60 * 1000)
        return dateStr == formatDate(yesterday)
    }

    /** 计算连续打卡天数：今天或昨天打卡则连续，否则断签 */
    fun calcConsecutiveDays(lastCheckInDate: String, currentConsecutive: Int): Int {
        return when {
            isToday(lastCheckInDate) -> currentConsecutive          // 今天已打卡，不变
            isYesterday(lastCheckInDate) -> currentConsecutive + 1  // 昨天打卡，+1
            else -> 1                                                // 断签，重置为1
        }
    }
}

