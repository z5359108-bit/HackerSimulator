package com.cyberreign.hackersim.minigames

import com.cyberreign.hackersim.data.GameRepository
import com.cyberreign.hackersim.game.AchievementEngine
import com.cyberreign.hackersim.game.Economy
import com.cyberreign.hackersim.game.HackerEngine
import com.cyberreign.hackersim.game.MissionEngine
import com.cyberreign.hackersim.game.SkillTree
import com.cyberreign.hackersim.game.TraceSystem
import com.cyberreign.hackersim.util.EventLog
import com.cyberreign.hackersim.util.Fmt

object MinigameCoordinator {

    const val MODE_STANDALONE = "standalone"
    const val MODE_SESSION_FW = "session_fw"
    const val MODE_SESSION_CRACK = "session_crack"

    var mode: String = MODE_STANDALONE

    fun onBruteForceWin(): List<String> {
        if (mode == MODE_SESSION_CRACK) {
            mode = MODE_STANDALONE
            val s = HackerEngine.session
                ?: return listOf(">> mini oyun kazanıldı ama aktif oturum yok.")
            s.hashCracked = true
            val out = com.cyberreign.hackersim.terminal.TerminalCommands.execute("escalate")
            return listOf(">> hash tablosu ele geçirildi!", *out.toTypedArray())
        }
        mode = MODE_STANDALONE
        val p = GameRepository.state
        p.crackedPasswords++
        p.miniGameWins++
        val base = (400..900).random()
        val bonus = (base * (1 + SkillTree.rank(p, "sk_c2") * 0.10)).toLong()
        Economy.addCredits(p, bonus, "HASH")
        val leveled = p.addXp(120)
        MissionEngine.checkCompletion(p, true, null)
        AchievementEngine.checkAll(p)
        val lines = mutableListOf(
            ">> hash kirildi! sifre bulundu",
            ">> karaborsa degeri: ${Fmt.credits(bonus)}",
            ">> +120 XP | heat +4"
        )
        TraceSystem.addHeat(p, 4)
        if (leveled) lines += "*** SEVIYE ATLADIN: ${p.level}"
        return lines
    }

    fun onBruteForceFail(): List<String> {
        if (mode == MODE_SESSION_CRACK) {
            mode = MODE_STANDALONE
            HackerEngine.session?.let { it.trace += 15 }
            return listOf(
                ">> mini kırma oturumu başarısız — iz +15",
                ">> escalate'i normal yoldan dene (şans düşük ama mümkün)."
            )
        }
        mode = MODE_STANDALONE
        return listOf(
            ">> hash kirmadi, wordlist tukendi",
            ">> heat +2"
        ).also { TraceSystem.addHeat(GameRepository.state, 2) }
    }

    fun onFirewallWin(): List<String> {
        if (mode == MODE_SESSION_FW) {
            mode = MODE_STANDALONE
            val s = HackerEngine.session
                ?: return listOf(">> mini oyun kazanıldı ama aktif oturum yok.")
            s.fwBypassed = true
            val out = com.cyberreign.hackersim.terminal.TerminalCommands.execute("exploit")
            return listOf(">> güvenlik duvarı bypass edildi!", *out.toTypedArray())
        }
        mode = MODE_STANDALONE
        val p = GameRepository.state
        p.miniGameWins++
        val bonus = (600..1200).random().toLong()
        Economy.addCredits(p, bonus, "FIREWALL")
        val leveled = p.addXp(150)
        MissionEngine.checkCompletion(p, true, null)
        AchievementEngine.checkAll(p)
        val lines = mutableListOf(
            ">> guvenlik duvari asildi!",
            ">> odul: ${Fmt.credits(bonus)}",
            ">> +150 XP | heat +6"
        )
        TraceSystem.addHeat(p, 6)
        if (leveled) lines += "*** SEVIYE ATLADIN: ${p.level}"
        return lines
    }

    fun onFirewallFail(): List<String> {
        if (mode == MODE_SESSION_FW) {
            mode = MODE_STANDALONE
            HackerEngine.session?.let { it.trace += 15 }
            return listOf(
                ">> duvarı geçemedin — iz +15",
                ">> exploit'i normal yoldan dene (savunma alarmı hafif tetiklendi)."
            )
        }
        mode = MODE_STANDALONE
        return listOf(
            ">> duvari gecemedin, alarm caldi",
            ">> heat +10"
        ).also { TraceSystem.addHeat(GameRepository.state, 10) }
    }
}
