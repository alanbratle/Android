package com.example.test_android.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object DateUtils {

    private val fullFormat = SimpleDateFormat("dd MMMM yyyy, HH:mm", Locale("ru"))
    private val shortFormat = SimpleDateFormat("dd.MM.yy HH:mm", Locale("ru"))
    private val timeFormat = SimpleDateFormat("HH:mm", Locale("ru"))
    private val dateOnlyFormat = SimpleDateFormat("dd MMMM", Locale("ru"))

    fun formatFull(date: Date): String = fullFormat.format(date)
    fun formatShort(date: Date): String = shortFormat.format(date)
    fun formatTime(date: Date): String = timeFormat.format(date)
    fun formatDateOnly(date: Date): String = dateOnlyFormat.format(date)

    fun getRelativeTime(date: Date): String {
        val now = System.currentTimeMillis()
        val diff = now - date.time

        return when {
            diff < 60_000 -> "Только что"
            diff < 3_600_000 -> "${diff / 60_000} мин. назад"
            diff < 86_400_000 -> "${diff / 3_600_000} ч. назад"
            diff < 604_800_000 -> "${diff / 86_400_000} дн. назад"
            else -> formatShort(date)
        }
    }
}
