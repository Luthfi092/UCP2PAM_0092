package com.example.ternakku.util

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

object AppFormatter {

    private val localeId: Locale = Locale.forLanguageTag("id-ID")
    private val apiDateRegex = Regex("""\d{4}-\d{2}-\d{2}""")

    private fun apiDateFormat(utc: Boolean = false) =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            isLenient = false
            if (utc) timeZone = TimeZone.getTimeZone("UTC")
        }

    /** 150000 -> "Rp150.000" */
    fun rupiah(value: Long?): String {
        val format = NumberFormat.getCurrencyInstance(localeId).apply {
            maximumFractionDigits = 0
        }
        return format.format(value ?: 0L)
    }

    /** Cek format YYYY-MM-DD dan tanggalnya benar-benar ada (mis. 2024-02-30 ditolak). */
    fun isValidApiDate(value: String): Boolean {
        if (!apiDateRegex.matches(value)) return false
        return runCatching { apiDateFormat().parse(value) }.getOrNull() != null
    }

    fun isFutureDate(value: String): Boolean {
        val today = apiDateFormat().format(Date())
        return value > today
    }

    /** "2024-01-12" -> "12 Januari 2024" */
    fun tanggalIndonesia(value: String?): String {
        if (value.isNullOrBlank()) return "-"
        val date = runCatching { apiDateFormat().parse(value.take(10)) }.getOrNull() ?: return value
        return SimpleDateFormat("d MMMM yyyy", localeId).format(date)
    }

    /** Untuk DatePicker (nilai millis dalam UTC). */
    fun millisToApiDate(millis: Long): String = apiDateFormat(utc = true).format(Date(millis))

    fun apiDateToMillis(value: String): Long? {
        if (!isValidApiDate(value)) return null
        return runCatching { apiDateFormat(utc = true).parse(value)?.time }.getOrNull()
    }
}
