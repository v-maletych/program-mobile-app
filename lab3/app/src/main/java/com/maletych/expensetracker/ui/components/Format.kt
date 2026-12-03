package com.maletych.expensetracker.ui.components

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val ukLocale = Locale.forLanguageTag("uk-UA")

/** 1299.5 -> "1 299,50 ₴" */
fun formatMoney(amount: Double, symbol: String = "₴"): String {
    val nf = NumberFormat.getNumberInstance(ukLocale).apply {
        minimumFractionDigits = 2
        maximumFractionDigits = 2
    }
    return "${nf.format(amount)} $symbol"
}

fun formatDateTime(timestamp: Long): String =
    SimpleDateFormat("dd.MM.yyyy, HH:mm", ukLocale).format(Date(timestamp))
