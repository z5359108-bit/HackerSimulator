package com.cyberreign.hackersim.game

import com.cyberreign.hackersim.data.GameRepository
import com.cyberreign.hackersim.data.PlayerState
import com.cyberreign.hackersim.util.EventLog
import com.cyberreign.hackersim.util.Fmt
import kotlin.random.Random

data class RaidResult(val busted: Boolean, val fine: Long, val heatAfter: Int, val message: String)

object TraceSystem {

    private val rng = Random(System.nanoTime())

    const val RAID_THRESHOLD = 100

    fun addHeat(p: PlayerState, raw: Int): Int {
        var factor = SkillTree.heatMultiplier(p) * (1.0 - Device.stealthScore(p) * 0.01)
        if (p.archetype == "phantom") factor *= 0.9
        val reduced = (raw * factor).toInt().coerceAtLeast(1)
        p.heat = (p.heat + reduced).coerceAtMost(150)
        return reduced
    }

    fun reduceHeat(p: PlayerState, amount: Int): Int {
        val eff = (amount * SkillTree.heatDecayMultiplier(p)).toInt().coerceAtLeast(1)
        val before = p.heat
        p.heat = (p.heat - eff).coerceAtLeast(0)
        return before - p.heat
    }

    fun coverTracks(p: PlayerState): Int {
        val wipe = p.ownedSoftware.contains("sw_stealth_wipe")
        val amount = if (wipe) 25 else 12
        val removed = reduceHeat(p, amount)
        EventLog.add("TRACE", "İzler temizlendi: -%d heat".format(removed))
        return removed
    }

    fun raidCheck(p: PlayerState): RaidResult {
        if (p.heat < 60) return RaidResult(false, 0, p.heat, "Net sessiz.")
        val chance = ((p.heat - 55) / 100.0) * SkillTree.raidReduction(p)
        if (rng.nextDouble() < chance) {
            val fine = (p.credits * 0.3).toLong() + 200
            val paid = fine.coerceAtMost(p.credits)
            p.credits -= paid
            val heatBefore = p.heat
            if (heatBefore >= 90) {
                GameRepository.meta.put("survivor_flag", true)
            }
            p.heat = (p.heat * 0.4).toInt()
            val msg = "BASKIN! Ekip kapına dayandı. Ekipman yapılandırıldı, " +
                    "${Fmt.credits(paid)} ceza ödedin. Heat ${heatBefore} -> ${p.heat}"
            EventLog.add("BASKIN", msg)
            return RaidResult(true, paid, p.heat, msg)
        }
        return RaidResult(false, 0, p.heat, "Gölgede kal.")
    }

    fun heatLabel(heat: Int): String = when {
        heat < 20 -> "TEMİZ"
        heat < 45 -> "TEDİRGİN"
        heat < 70 -> "ŞÜPHELİ"
        heat < 90 -> "ARANAN"
        else -> "YAKIN TAKİP"
    }
}
