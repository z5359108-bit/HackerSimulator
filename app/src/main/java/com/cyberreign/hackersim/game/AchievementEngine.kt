package com.cyberreign.hackersim.game

import com.cyberreign.hackersim.data.AchievementDef
import com.cyberreign.hackersim.data.ContentDB
import com.cyberreign.hackersim.data.GameRepository
import com.cyberreign.hackersim.data.PlayerState
import com.cyberreign.hackersim.util.EventLog

object AchievementEngine {

    fun checkAll(p: PlayerState) {
        val unlocked = mutableListOf<AchievementDef>()
        ContentDB.achievements.forEach { a ->
            if (!p.achievements.contains(a.id) && condition(a.id, p)) {
                p.achievements.add(a.id)
                unlocked.add(a)
            }
        }
        unlocked.forEach {
            EventLog.add("BAŞARIM", "${it.name} açıldı: ${it.desc}")
        }
    }

    private fun condition(id: String, p: PlayerState): Boolean = when (id) {
        "a_first_hack" -> p.hacksSucceeded >= 1
        "a_ten_hacks" -> p.hacksSucceeded >= 10
        "a_rich" -> p.totalEarned >= 50000
        "a_ghost" -> p.heat == 0 && p.hacksSucceeded >= 10
        "a_cracker" -> p.crackedPasswords >= 10
        "a_gamer" -> p.miniGameWins >= 5
        "a_trader" -> (GameRepository.meta.optLong("btc_profit", 0)) >= 5000
        "a_story" -> p.storyChapter >= 4
        "a_legend" -> p.storyChapter >= 8
        "a_max_skill" -> p.skills.any { entry ->
            ContentDB.skill(entry.key)?.maxRank == entry.value && entry.value >= 5
        }
        "a_survivor" -> GameRepository.meta.optBoolean("survivor_flag", false)
        "a_collector" -> p.ownedHardware.containsAll(ContentDB.hardware.map { it.id })
        "a_botnet" -> p.botnet.size >= 5
        "a_agent" -> p.breached.contains("t_guvenlik")
        "a_deep" -> GameRepository.meta.optBoolean("deep_clean_flag", false)
        else -> false
    }

    fun markSurvivor() {
        GameRepository.meta.put("survivor_flag", true)
    }
}
