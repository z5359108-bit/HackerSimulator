package com.cyberreign.hackersim.terminal

object TerminalParser {

    val history = ArrayDeque<String>()

    fun pushHistory(cmd: String) {
        if (cmd.isBlank()) return
        history.remove(cmd)
        history.addLast(cmd)
        if (history.size > 50) history.removeFirst()
    }

    fun tokenize(input: String): List<String> =
        input.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }

    fun banner(): List<String> = listOf(
        "CyberReign Operations Shell v2.0",
        "--------------------------------",
        "oturum : ghost@ops",
        "rol    : bagimsiz ag operasyonu",
        "not    : bu ortam kurgusal bir simülasyondur;",
        "         tum ana bilgisayarlar ve veriler hayalidir.",
        "",
        "komut listesi icin: help",
        ""
    )
}
