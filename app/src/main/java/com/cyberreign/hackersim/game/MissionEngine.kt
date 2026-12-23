package com.cyberreign.hackersim.game

import com.cyberreign.hackersim.data.ContentDB
import com.cyberreign.hackersim.data.GameRepository
import com.cyberreign.hackersim.data.MissionDef
import com.cyberreign.hackersim.data.PlayerState
import com.cyberreign.hackersim.util.EventLog
import com.cyberreign.hackersim.util.Fmt

object MissionEngine {

    fun availableContracts(p: PlayerState): List<MissionDef> =
        ContentDB.missions.filter { !it.story && !p.completedMissions.contains(it.id) && p.level >= it.requiredLevel }

    fun currentStory(p: PlayerState): MissionDef? =
        ContentDB.missions
            .filter { it.story && it.chapter == p.storyChapter + 1 }
            .firstOrNull()

    fun storyProgress(p: PlayerState): List<MissionDef> =
        ContentDB.missions.filter { it.story }

    fun missionState(p: PlayerState, m: MissionDef): String {
        return when {
            p.completedMissions.contains(m.id) -> "TAMAM"
            p.activeMission == m.id -> "AKTİF"
            m.story && m.chapter > p.storyChapter + 1 -> "KİLİTLİ"
            p.level < m.requiredLevel -> "SEVİYE ${m.requiredLevel}"
            else -> "AÇIK"
        }
    }

    fun accept(p: PlayerState, m: MissionDef): Boolean {
        if (p.activeMission != null) return false
        if (p.completedMissions.contains(m.id)) return false
        if (p.level < m.requiredLevel) return false
        if (m.story && m.chapter > p.storyChapter + 1) return false
        p.activeMission = m.id
        EventLog.add("GÖREV", "Kabul edildi: ${m.title}")
        return true
    }

    fun checkCompletion(p: PlayerState, lastHackSuccess: Boolean, targetId: String?): MissionDef? {
        val id = p.activeMission ?: return null
        val m = ContentDB.mission(id) ?: return null
        if (!lastHackSuccess) return null
        val ok = when (m.kind) {
            "BREACH", "DOWNLOAD" -> m.targetId != null && m.targetId == targetId
            "CRACK" -> true
            "SCAN" -> true
            "SOCIAL" -> true
            else -> false
        }
        if (!ok) return null

        p.completedMissions.add(m.id)
        p.activeMission = null
        val reward = (m.reward * SkillTree.freelanceMultiplier(p)).toLong()
        Economy.addCredits(p, reward, "ÖDÜL")
        val xp = (m.xp * SkillTree.xpMultiplier(p)).toLong()
        val leveled = p.addXp(xp)
        var message = "Görev tamamlandı: ${m.title} | ${Fmt.credits(reward)} | +$xp XP"
        if (m.story) {
            p.storyChapter = m.chapter
            message += when (m.chapter) {
                4 -> " | AĞ İÇİNDE: Fenn'in üst yönetimi 'Miras' operasyonunu başlattı"
                8 -> " | HİKÂYE SONU: Miras devralındı. Ağdaki sıralaman değişti."
                else -> " | bölüm ${m.chapter}/8 tamamlandı"
            }
        }
        if (leveled) message += " | SEVİYE ${p.level}!"
        EventLog.add("GÖREV", message)
        return m
    }

    fun abort(p: PlayerState): Boolean {
        val id = p.activeMission ?: return false
        p.activeMission = null
        EventLog.add("GÖREV", "Görev bırakıldı: ${ContentDB.mission(id)?.title ?: id}")
        return true
    }
}
