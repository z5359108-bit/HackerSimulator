package com.cyberreign.hackersim.game

import com.cyberreign.hackersim.data.ContentDB
import com.cyberreign.hackersim.data.GameRepository
import com.cyberreign.hackersim.data.PlayerState
import com.cyberreign.hackersim.data.TargetDef
import com.cyberreign.hackersim.util.EventLog
import com.cyberreign.hackersim.util.Fmt
import kotlin.random.Random

data class HackResult(
    val target: TargetDef,
    val success: Boolean,
    val loot: Long,
    val heatGained: Int,
    val lines: List<String>
)

object HackerEngine {

    private val rng = Random(System.nanoTime())

    fun successChance(p: PlayerState, t: TargetDef): Double {
        val power = Device.hackPower(p).toDouble()
        val difficulty = t.security * 3.0
        val base = power / (power + difficulty * 4.0)
        val chance = base * (1.0 + SkillTree.breachBonus(p))
        return chance.coerceIn(0.05, 0.95)
    }

    fun probe(p: PlayerState, t: TargetDef): List<String> {
        val lines = mutableListOf<String>()
        lines += ">> ${t.name} (${t.ip}) algılanıyor..."
        val hasScanner = p.ownedSoftware.contains("sw_portscanner")
        lines += "portlar: " + if (hasScanner) "22/ssh 80/http 443/https 3306/mysql (detaylı)" else "22/ssh 80/http"
        lines += "güvenlik seviyesi: ${t.security}/10"
        val exploitNeeded = t.minExploit?.let { ContentDB.software(it)?.name }
        lines += if (exploitNeeded != null) "gerekli exploit: $exploitNeeded" else "gerekli exploit: yok"
        lines += "tahmini başarı şansı: ${Fmt.pct(successChance(p, t))}"
        if (!hasExploitFor(p, t)) lines += "!! UYARI: uygun exploit yok, saldırı anlamsız olur"
        return lines
    }

    fun hasExploitFor(p: PlayerState, t: TargetDef): Boolean {
        val needed = t.minExploit ?: return true
        return p.ownedSoftware.contains(needed)
    }

    fun hack(p: PlayerState, t: TargetDef): HackResult {
        val lines = mutableListOf<String>()
        p.hacksAttempted++
        lines += ">> bağlantı kuruluyor: ${t.ip} ..."
        lines += ">> ${t.flavor}"

        if (!hasExploitFor(p, t)) {
            val needed = t.minExploit?.let { ContentDB.software(it)?.name } ?: "exploit"
            lines += "!! başarısız: $needed yüklü değil"
            return HackResult(t, false, 0, 2, lines)
        }

        val chance = successChance(p, t)
        val roll = rng.nextDouble()
        val success = roll < chance

        return if (success) {
            val lootRange = (t.lootMin..t.lootMax).random(rng)
            val loot = (lootRange * SkillTree.lootMultiplier(p)).toLong()
            Economy.addCredits(p, loot, "GANİMET")
            val heat = TraceSystem.addHeat(p, t.heatOnSuccess)
            p.hacksSucceeded++
            val leveled = p.addXp((t.xp * SkillTree.xpMultiplier(p)).toLong())
            p.breached.add(t.id)
            lines += ">> exploit çalıştırılıyor..."
            lines += ">> kök erişimi elde edildi!"
            lines += ">> veri sızdırılıyor... ${Fmt.credits(loot)} el konuldu"
            lines += ">> heat +$heat (şu an ${p.heat})"
            if (leveled) lines += "*** SEVİYE ATLADIN: ${p.level} (2 yetenek puanı kazanıldı)"
            lines += ">> oturum kapatıldı"
            HackResult(t, true, loot, heat, lines)
        } else {
            val heat = TraceSystem.addHeat(p, (t.heatOnSuccess * 0.6).toInt().coerceAtLeast(2))
            val partial = (t.lootMin * 0.1).toLong() * rng.nextInt(0, 2)
            if (partial > 0) Economy.addCredits(p, partial, "KIRINTI")
            lines += ">> exploit çalıştırılıyor..."
            lines += ">> savunma direndi! bağlantı kesildi"
            if (partial > 0) lines += ">> yine de ${Fmt.credits(partial)} toparlandı"
            lines += ">> heat +$heat (şu an ${p.heat})"
            p.addXp((t.xp * 0.3 * SkillTree.xpMultiplier(p)).toLong())
            HackResult(t, false, partial, heat, lines)
        }
    }

    fun downloadAll(p: PlayerState, t: TargetDef): HackResult {
        val r = hack(p, t)
        if (r.success) {
            val bonus = (r.loot * 0.25).toLong()
            Economy.addCredits(p, bonus, "VERİ")
            val leveled = p.addXp((t.xp * 0.5).toLong())
            return r.copy(
                loot = r.loot + bonus,
                lines = r.lines + listOf(">> arşiv kopyalandı: ek ${Fmt.credits(bonus)}")
            )
        }
        return r
    }

    fun randomLootString(): String {
        val files = listOf(
            "musteri_veritabani.sql", "sifreler.txt", "kamera_kayit.mp4", "sozlesmeler.pdf",
            "ic_eposta.pst", "yedek.zip", "konum_loglari.csv", "salt_deck.xlsx",
            "sunucu_anahtari.pem", "ozel_sohbet.json"
        )
        return files.random(rng)
    }

    fun breachMissionReady(p: PlayerState, targetId: String?): Boolean {
        if (targetId == null) return true
        return p.breached.contains(targetId)
    }
}
