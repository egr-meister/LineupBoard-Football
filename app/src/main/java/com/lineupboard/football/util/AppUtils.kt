package com.lineupboard.football.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.UUID

/** Small, dependency-free helpers. All functions are null/exception safe. */
object AppUtils {

    fun newId(): String = UUID.randomUUID().toString()

    /** Current timestamp as an ISO-like string, safe for storage/sorting. */
    fun nowIso(): String {
        return try {
            val fmt = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US)
            fmt.timeZone = TimeZone.getTimeZone("UTC")
            fmt.format(Date())
        } catch (t: Throwable) {
            ""
        }
    }

    /** true if [value] is empty OR a valid yyyy-MM-dd date. */
    fun isValidDateOrBlank(value: String): Boolean {
        if (value.isBlank()) return true
        return try {
            val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }
            fmt.parse(value.trim())
            true
        } catch (t: Throwable) {
            false
        }
    }

    /** true if [value] is empty OR a valid HH:mm time. */
    fun isValidTimeOrBlank(value: String): Boolean {
        if (value.isBlank()) return true
        return try {
            val fmt = SimpleDateFormat("HH:mm", Locale.US).apply { isLenient = false }
            fmt.parse(value.trim())
            true
        } catch (t: Throwable) {
            false
        }
    }

    /**
     * Parses an ISO-8601 UTC date-time (e.g. 2026-07-10T14:00:00Z) into a
     * (date, time) pair in local time. Returns the raw string on failure and
     * never throws.
     */
    fun splitUtcDate(utc: String?): Pair<String, String> {
        if (utc.isNullOrBlank()) return "" to ""
        val patterns = listOf(
            "yyyy-MM-dd'T'HH:mm:ss'Z'",
            "yyyy-MM-dd'T'HH:mm:ssXXX",
            "yyyy-MM-dd'T'HH:mm'Z'",
            "yyyy-MM-dd'T'HH:mm:ss"
        )
        for (p in patterns) {
            try {
                val parser = SimpleDateFormat(p, Locale.US).apply {
                    timeZone = TimeZone.getTimeZone("UTC")
                    isLenient = false
                }
                val d = parser.parse(utc) ?: continue
                val dateFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
                val timeFmt = SimpleDateFormat("HH:mm", Locale.US)
                return dateFmt.format(d) to timeFmt.format(d)
            } catch (_: Throwable) {
                // try next pattern
            }
        }
        // Fallback: best-effort substring, still no crash.
        val datePart = utc.take(10)
        return datePart to ""
    }
}
