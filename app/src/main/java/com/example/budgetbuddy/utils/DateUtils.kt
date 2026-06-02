package com.example.budgetbuddy.utils

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object DateUtils {
    private val locale = Locale("id", "ID")

    fun formatDate(millis: Long): String {
        val sdf = SimpleDateFormat("dd MMM yyyy", locale)
        return sdf.format(Date(millis))
    }

    fun formatDateTime(millis: Long): String {
        val sdf = SimpleDateFormat("dd MMM yyyy, HH:mm", locale)
        return sdf.format(Date(millis))
    }
}
