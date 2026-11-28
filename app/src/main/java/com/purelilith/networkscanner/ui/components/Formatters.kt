package com.purelilith.networkscanner.ui.components

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private val sameYearFormat by lazy { SimpleDateFormat("d MMMM, HH:mm", Locale("ru")) }
private val otherYearFormat by lazy { SimpleDateFormat("d MMMM yyyy, HH:mm", Locale("ru")) }
private val shortDateFormat by lazy { SimpleDateFormat("d MMM", Locale("ru")) }

fun formatDateTime(timestamp: Long): String {
    val currentYear = Calendar.getInstance().get(Calendar.YEAR)
    val timestampYear = Calendar.getInstance().apply { timeInMillis = timestamp }.get(Calendar.YEAR)
    val format = if (currentYear == timestampYear) sameYearFormat else otherYearFormat
    return format.format(Date(timestamp))
}

fun formatShortDate(timestamp: Long): String = shortDateFormat.format(Date(timestamp))

fun devicesWord(count: Int): String {
    val lastDigit = count % 10
    val lastTwoDigits = count % 100
    return when {
        lastTwoDigits in 11..14 -> "устройств"
        lastDigit == 1 -> "устройство"
        lastDigit in 2..4 -> "устройства"
        else -> "устройств"
    }
}

fun devicesCountText(count: Int): String = "$count ${devicesWord(count)}"