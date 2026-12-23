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
        "╔══════════════════════════════╗",
        "║  CYBERREIGN OPERATIONS       ║",
        "║  SHELL  v2.1                 ║",
        "╚══════════════════════════════╝",
        " oturum : ghost@ops",
        " rol    : bağımsız ağ operasyonu",
        " not    : tüm makineler kurgusaldır",
        "",
        " komut listesi: help",
        ""
    )
}
