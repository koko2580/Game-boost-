package com.example.firebase

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Lightweight in-memory ring buffer storing recent non-PII technical error codes
 * (e.g., overlay start failures or window exceptions) for analytics and bug reports.
 */
object AppErrorReporter {
    private const val MAX_ENTRIES = 10
    private val lock = Any()
    private val entries = ArrayDeque<String>(MAX_ENTRIES)

    @Volatile
    var lastErrorSummary: String? = null
        private set

    fun record(source: String, detail: String) {
        val safeSource = source.trim().take(40).ifBlank { "App" }
        val safeDetail = detail.replace(Regex("\\s+"), " ").trim().take(160)
        if (safeDetail.isEmpty()) return
        val summary = "$safeSource: $safeDetail".take(200)
        val stamp = SimpleDateFormat("HH:mm:ss", Locale.US).format(Date())
        val line = "[$stamp] $summary"
        synchronized(lock) {
            if (entries.size >= MAX_ENTRIES) entries.removeFirst()
            entries.addLast(line)
            lastErrorSummary = summary
        }
    }

    fun recentLogText(maxChars: Int = 1400): String {
        val joined = synchronized(lock) { entries.joinToString("\n") }
        return if (joined.length <= maxChars) joined else joined.takeLast(maxChars)
    }

    fun clear() {
        synchronized(lock) {
            entries.clear()
            lastErrorSummary = null
        }
    }
}
