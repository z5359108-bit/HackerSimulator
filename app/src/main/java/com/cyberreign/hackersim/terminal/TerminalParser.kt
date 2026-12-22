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
        "   ______      __     ______",
        "  / ____/_  __/ /_   / ____/___  _________ _",
        " / /   / / / / __/  / /   / __ \\/ ___/ __ `/",
        "/ /___/ /_/ / /_   / /___/ /_/ / /  / /_/ /",
        "\\____/\\__,_/\\__/   \\____/\\____/_/   \\__,_/",
        "",
        "CyberReign Terminal v1.0 - komutlar icin 'help' yaz",
        "IP'ler ve sistemler bu oyunda kurgusaldır.",
        ""
    )
}
