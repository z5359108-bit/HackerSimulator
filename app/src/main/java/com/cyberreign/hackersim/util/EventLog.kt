package com.cyberreign.hackersim.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class LogEntry(val time: Long, val tag: String, val message: String) {
    fun render(): String {
        val df = SimpleDateFormat("MM-dd HH:mm", Locale.US)
        return "[${df.format(Date(time))}] $tag :: $message"
    }
}

object EventLog {
    private val entries = ArrayDeque<LogEntry>()
    private val listeners = mutableListOf<(List<LogEntry>) -> Unit>()
    const val MAX = 120

    fun subscribe(l: (List<LogEntry>) -> Unit) { listeners.add(l) }
    fun unsubscribe(l: (List<LogEntry>) -> Unit) { listeners.remove(l) }

    fun add(tag: String, message: String) {
        entries.addLast(LogEntry(System.currentTimeMillis(), tag, message))
        while (entries.size > MAX) entries.removeFirst()
        notifySubscribers()
    }

    fun all(): List<LogEntry> = entries.toList()

    fun clear() { entries.clear(); notifySubscribers() }

    private fun notifySubscribers() {
        val snapshot = all()
        listeners.forEach { it(snapshot) }
    }
}
