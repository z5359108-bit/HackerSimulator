package com.cyberreign.hackersim.minigames

import com.cyberreign.hackersim.data.GameRepository
import com.cyberreign.hackersim.game.AchievementEngine
import com.cyberreign.hackersim.game.Economy
import com.cyberreign.hackersim.game.MissionEngine
import com.cyberreign.hackersim.game.SkillTree
import com.cyberreign.hackersim.game.TraceSystem
import com.cyberreign.hackersim.util.EventLog
import com.cyberreign.hackersim.util.Fmt

object MinigameCoordinator {

    fun onBruteForceWin(): List<String> {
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

    fun onBruteForceFail(): List<String> = listOf(
        ">> hash kirmadi, wordlist tukendi",
        ">> heat +2"
    ).also { TraceSystem.addHeat(GameRepository.state, 2) }

    fun onFirewallWin(): List<String> {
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

    fun onFirewallFail(): List<String> = listOf(
        ">> duvari gecemedin, alarm caldi",
        ">> heat +10"
    ).also { TraceSystem.addHeat(GameRepository.state, 10) }
}
