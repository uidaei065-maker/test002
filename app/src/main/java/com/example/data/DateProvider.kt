package com.example.data

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

interface DateProvider {
    fun todayKey(): String
    fun formatDisplayDate(date: Date = Date()): String
}

class SystemDateProvider : DateProvider {
    override fun todayKey(): String {
        val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.KOREA)
        return formatter.format(Date())
    }

    override fun formatDisplayDate(date: Date): String {
        val formatter = SimpleDateFormat("yyyy년 M월 d일 (E)", Locale.KOREAN)
        return formatter.format(date)
    }
}
