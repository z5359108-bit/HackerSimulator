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

data class Session(
    val targetId: String,
    var stage: String,
    var trace: Int,
    var rooted: Boolean,
    var failCount: Int,
    var lootLeft: Long,
    var looted: Long,
    var cleaned: Boolean,
    var fwBypassed: Boolean = false,
    var hashCracked: Boolean = false
)

object HackerEngine {

    private val rng = Random(System.nanoTime())

    var session: Session? = null
        private set

    fun sessionTarget(): TargetDef? = session?.let { ContentDB.target(it.targetId) }

    // ---------- intel ----------

    fun intel(p: PlayerState, targetId: String): Int = p.intel[targetId] ?: 0

    private fun addIntel(p: PlayerState, targetId: String, amount: Int) {
        val cur = p.intel[targetId] ?: 0
        p.intel[targetId] = (cur + amount).coerceAtMost(100)
    }

    // ---------- classic quick hit ----------

    fun successChance(p: PlayerState, t: TargetDef): Double {
        val power = Device.hackPower(p).toDouble()
        val difficulty = t.security * 3.0
        val base = power / (power + difficulty * 4.0)
        val intelBonus = intel(p, t.id) * 0.0025
        val chance = base * (1.0 + SkillTree.breachBonus(p)) + intelBonus
        return chance.coerceIn(0.05, 0.95)
    }

    fun exploitMatches(p: PlayerState, t: TargetDef): Boolean {
        val needed = t.minExploit ?: return true
        val sw = ContentDB.software(needed) ?: return true
        if (!p.ownedSoftware.contains(needed)) return false
        return sw.worksOn.isEmpty() || sw.worksOn.intersect(t.services).isNotEmpty()
    }

    fun probe(p: PlayerState, t: TargetDef): List<String> {
        val lines = mutableListOf<String>()
        val hasScanner = p.ownedSoftware.contains("sw_portscanner")
        var gain = if (hasScanner) 35 else 20
        if (p.archetype == "analyst") gain += 10
        addIntel(p, t.id, gain)
        val i = intel(p, t.id)
        lines += ">> PortRecon baslatildi: ${t.host}"
        lines += "   OS tespiti : ${if (i >= 25) t.os else "? (daha fazla tarama gerekli)"}"
        if (i >= 40 || hasScanner) {
            lines += "PORT       STATE     SERVICE   VERSION"
            t.banners.forEach { b ->
                val parts = b.trim().split(Regex("\\s+"), limit = 2)
                val port = parts.getOrNull(0) ?: b
                val rest = parts.getOrNull(1) ?: ""
                val rparts = rest.split(Regex("\\s+"), limit = 2)
                val svc = rparts.getOrNull(0) ?: ""
                val ver = rparts.getOrNull(1) ?: ""
                val state = if (svc == "filtered") "filtered" else "open"
                lines += "   " + port.padEnd(10) + state.padEnd(10) + svc.padEnd(10) + ver
            }
        } else {
            lines += "PORT       STATE     SERVICE   VERSION"
            lines += "   (yuzey taramasi yetersiz — PortRecon satin al veya tekrar tara)"
        }
        lines += "   guvenlik  : ${t.security}/10${if (t.encrypted) "  | DB sifreli" else ""}"
        if (i >= 60) {
            lines += "   ganimet   : ${Fmt.credits(t.lootMin)} - ${Fmt.credits(t.lootMax)}"
        }
        val exploitNeeded = t.minExploit?.let { ContentDB.software(it)?.name }
        lines += "   exploit   : ${exploitNeeded ?: "gerekli degil"}"
        if (i >= 30) lines += "   basari    : ${Fmt.pct(successChance(p, t))}"
        if (!hasExploitFor(p, t)) lines += "!! UYARI: gerekli exploit yok — saldiri anlamsiz olur"
        else if (!exploitMatches(p, t)) lines += "!! UYARI: exploit bu servis kategorilerinde zayif"
        lines += ">> istihbarat: %$i"
        return lines
    }

    fun hasExploitFor(p: PlayerState, t: TargetDef): Boolean {
        val needed = t.minExploit ?: return true
        return p.ownedSoftware.contains(needed)
    }

    fun hack(p: PlayerState, t: TargetDef): HackResult {
        val lines = mutableListOf<String>()
        p.hacksAttempted++
        lines += ">> hızlı vuruş başlıyor: ${t.ip} ..."
        lines += ">> ${t.note}"

        if (!hasExploitFor(p, t)) {
            val needed = t.minExploit?.let { ContentDB.software(it)?.name } ?: "exploit"
            lines += "!! başarısız: $needed yüklü değil"
            val heat = TraceSystem.addHeat(p, 2)
            lines += ">> heat +$heat (şu an ${p.heat})"
            return HackResult(t, false, 0, heat, lines)
        }

        val chance = successChance(p, t)
        val roll = rng.nextDouble()
        val success = roll < chance

        return if (success) {
            val lootRange = (t.lootMin..t.lootMax).random(rng)
            val loot = (lootRange * 0.45 * SkillTree.lootMultiplier(p)).toLong()
            Economy.addCredits(p, loot, "GANİMET")
            val heat = TraceSystem.addHeat(p, (t.heatOnSuccess * 0.8).toInt().coerceAtLeast(2))
            p.hacksSucceeded++
            val leveled = p.addXp((t.xp * SkillTree.xpMultiplier(p)).toLong())
            p.breached.add(t.id)
            lines += ">> exploit çalıştırılıyor..."
            lines += ">> erişim elde edildi, hızlı ganimet alınıyor..."
            lines += ">> ${Fmt.credits(loot)} el konuldu (hızlı vuruş: havuzun %45'i)"
            lines += ">> derin ganimet için 'connect ${t.id}' ile tam oturum aç"
            lines += ">> heat +$heat (şu an ${p.heat})"
            if (leveled) lines += "*** SEVİYE ATLADIN: ${p.level} (2 yetenek puanı kazanıldı)"
            lines += ">> bağlantı kapandı"
            HackResult(t, true, loot, heat, lines)
        } else {
            val heat = TraceSystem.addHeat(p, (t.heatOnSuccess * 0.5).toInt().coerceAtLeast(2))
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
            val bonus = (r.loot * 0.3).toLong()
            Economy.addCredits(p, bonus, "VERİ")
            p.addXp((t.xp * 0.5 * SkillTree.xpMultiplier(p)).toLong())
            return r.copy(
                loot = r.loot + bonus,
                lines = r.lines + listOf(">> arşiv kopyalandı: ek ${Fmt.credits(bonus)}")
            )
        }
        return r
    }

    // ---------- deep attack session ----------

    fun connect(p: PlayerState, t: TargetDef): List<String> {
        if (session != null) {
            val cur = sessionTarget()
            return listOf("!! zaten aktif oturum var: ${cur?.name ?: "?"} (disconnect ile çık)")
        }
        if (!hasExploitFor(p, t)) {
            val needed = t.minExploit?.let { ContentDB.software(it)?.name } ?: "exploit"
            return listOf("!! $needed yüklü değil. shop sw → buy ile edin.")
        }
        p.hacksAttempted++
        val pool = ((t.lootMin..t.lootMax).random(rng) * SkillTree.lootMultiplier(p)).toLong()
        session = Session(
            targetId = t.id,
            stage = "İÇERİDE",
            trace = (8 + t.security).coerceAtMost(30),
            rooted = false,
            failCount = 0,
            lootLeft = pool,
            looted = 0,
            cleaned = false
        )
        val proxy = if (p.ownedSoftware.contains("sw_stealth_proxy")) " | HayaletProxy aktif" else ""
        return listOf(
            ">> oturum açılıyor: ${t.ip}",
            ">> ${t.note}",
            ">> servisler: ${t.services.joinToString(", ")}",
            ">> gizli kanal kuruldu (iz hızı: tick başına ~${traceRate(p, t)})$proxy",
            ">> sırada: exploit çalıştır. (komutlar: status, exploit, loot, clean, disconnect)"
        )
    }

    fun traceRate(p: PlayerState, t: TargetDef): Int {
        var rate = 2 + t.security / 2
        rate = (rate * (1.0 - Device.stealthScore(p) * 0.03)).toInt().coerceAtLeast(1)
        if (p.ownedSoftware.contains("sw_stealth_proxy")) rate = (rate * 0.7).toInt().coerceAtLeast(1)
        if (p.ownedSoftware.contains("sw_rootkit")) rate = (rate * 0.85).toInt().coerceAtLeast(1)
        return rate
    }

    fun tickSession(p: PlayerState): List<String> {
        val s = session ?: return emptyList()
        val t = ContentDB.target(s.targetId) ?: return emptyList()
        s.trace += traceRate(p, t)
        if (s.trace >= 100) {
            val fine = (p.credits * 0.15).toLong().coerceAtLeast(100)
            p.credits = (p.credits - fine).coerceAtLeast(0)
            val heat = TraceSystem.addHeat(p, t.heatOnSuccess + 15)
            val lines = listOf(
                "!!! İZ YAKALANDI: ${t.name} savunma sistemi senin kaynak IP'ni kilitledi!",
                "!! oturum düşürüldü. ${Fmt.credits(fine)} gizli 'vakıf' ödemesi yapıldı.",
                "!! heat +$heat (şu an ${p.heat}). 'cover' ile iz sil.",
                ">> ipucu: loot edip erken çıkmak her zaman güvenli değildir; clean sonra disconnect."
            )
            session = null
            return lines
        }
        return emptyList()
    }

    fun exploit(p: PlayerState): List<String> {
        val s = session ?: return listOf("!! aktif oturum yok (connect <id>)")
        val t = ContentDB.target(s.targetId) ?: return listOf("!! hedef kayboldu")
        if (s.rooted) return listOf(">> zaten kök erişimin var. loot veya clean ile devam et.")
        val matched = exploitMatches(p, t)
        val intelBonus = intel(p, t.id) * 0.003
        val power = Device.hackPower(p).toDouble()
        val difficulty = t.security * 3.2
        var chance = power / (power + difficulty * 4.0) + intelBonus
        chance *= if (matched) 1.15 else 0.75
        chance *= (1.0 + SkillTree.breachBonus(p))
        chance = chance.coerceIn(0.10, 0.92)

        val lines = mutableListOf<String>()
        if (s.fwBypassed) {
            s.fwBypassed = false
            s.stage = "ERİŞİM"
            s.failCount = 0
            s.trace += 4
            lines += ">> güvenlik duvarı bypass'ı devrede — exploit iz bırakarak geçti"
            if (t.encrypted) {
                lines += ">> veritabanı şifreli [0x${"%08x".format(rng.nextInt())}]"
                lines += ">> sırada: escalate (root şifresini kırmak için cracker gerekir)"
            } else {
                s.rooted = true
                s.stage = "KÖK"
                lines += ">> kök kabuğu alındı (root@${t.ip})"
                lines += ">> sırada: loot ile ganimeti çek, clean ile izleri sil"
            }
            return lines
        }
        lines += ">> exploit dağıtılıyor (${if (matched) "servis uyumu iyi" else "servis uyumu zayıf"}) | şans: ${Fmt.pct(chance)}"
        return if (rng.nextDouble() < chance) {
            s.stage = "ERİŞİM"
            s.failCount = 0
            s.trace += 6
            if (t.encrypted) {
                lines += ">> exploit başarılı! ama veritabanı şifreli [0x${"%08x".format(rng.nextInt())}]"
                lines += ">> sırada: escalate (root şifresini kırmak için cracker gerekir)"
            } else {
                s.rooted = true
                s.stage = "KÖK"
                lines += ">> exploit başarılı! kök kabuğu alındı (root@${t.ip})"
                lines += ">> sırada: loot ile ganimeti çek, clean ile izleri sil"
            }
            lines
        } else {
            s.failCount++
            s.trace += 12
            if (s.failCount >= 3) {
                session = null
                lines += "!! savunma 3. denemede bağlantıyı kesti. oturum kapandı."
                lines += "!! heat biraz arttı; daha fazla intel topla (probe) ve tekrar dene."
                TraceSystem.addHeat(p, 6)
            } else {
                lines += "!! exploit reddedildi (deneme $s.failCount/3). iz +12."
            }
            lines
        }
    }

    fun escalate(p: PlayerState): List<String> {
        val s = session ?: return listOf("!! aktif oturum yok")
        val t = ContentDB.target(s.targetId) ?: return listOf("!! hedef kayboldu")
        if (!t.encrypted) return listOf(">> bu hedefte root kilidi yok; exploit yeterli.")
        if (s.rooted) return listOf(">> zaten kökdesin.")
        if (s.stage != "ERİŞİM") return listOf(">> önce exploit başarılı olmalı.")
        val hasCracker = p.ownedSoftware.contains("sw_cracker") || p.ownedSoftware.contains("sw_cracker_rainbow")
        if (!hasCracker) return listOf("!! root şifresi hash'li: sw_cracker (HashLok) veya sw_cracker_rainbow gerekli.")
        val rainbow = p.ownedSoftware.contains("sw_cracker_rainbow")
        var chance = 0.45 + SkillTree.crackBonus(p) + (if (rainbow) 0.2 else 0.0) +
                Device.stats(p).gpuPower * 0.02
        chance = chance.coerceIn(0.15, 0.95)
        if (s.hashCracked) {
            s.hashCracked = false
            s.rooted = true
            s.stage = "KÖK"
            s.trace += 3
            p.crackedPasswords++
            return listOf(
                ">> mini kırma oturumundaki tabela ele geçti — hash tablosu doğrudan çözüldü!",
                ">> root kimlik bilgileri alındı. tam erişim: loot ve clean hazır."
            )
        }
        return if (rng.nextDouble() < chance) {
            s.rooted = true
            s.stage = "KÖK"
            s.trace += 8
            p.crackedPasswords++
            listOf(
                ">> hash kırılıyor (${if (rainbow) "Gökkuşağı Atlası" else "HashLok"})... şans: ${Fmt.pct(chance)}",
                ">> root kimlik bilgileri ele geçirildi!",
                ">> tam erişim: loot ve clean hazır."
            )
        } else {
            s.failCount++
            s.trace += 10
            if (s.failCount >= 3) {
                session = null
                listOf("!! çok fazla gürültü; sistem seni attı. oturum kapandı.")
            } else {
                listOf("!! hash direndi. tekrar dene (deneme $s.failCount/3, iz +10).")
            }
        }
    }

    fun loot(p: PlayerState): List<String> {
        val s = session ?: return listOf("!! aktif oturum yok")
        val t = ContentDB.target(s.targetId) ?: return listOf("!! hedef kayboldu")
        if (!s.rooted) return listOf("!! ganimet için kök erişimi gerek (exploit / escalate).")
        if (s.lootLeft <= 0) return listOf(">> havuz boş. clean + disconnect zamanı.")
        val chunk = (s.lootLeft * (0.3 + rng.nextDouble(0.0, 0.25))).toLong().coerceAtLeast(1)
        val taken = chunk.coerceAtMost(s.lootLeft)
        s.lootLeft -= taken
        s.looted += taken
        s.trace += (5 + rng.nextInt(0, 8))
        Economy.addCredits(p, taken, "GANİMET")
        val lines = mutableListOf<String>()
        lines += ">> veri sızdırılıyor... ${Fmt.credits(taken)} aktarıldı (kalan: ${Fmt.credits(s.lootLeft)})"
        lines += ">> iz: ${s.trace}/100"
        if (s.lootLeft <= 0) lines += ">> havuz tükendi. clean ile izleri sil, sonra disconnect."
        if (p.activeMission != null) {
            val done = MissionEngine.checkCompletion(p, true, t.id)
            if (done != null) lines += "*** GÖREV TAMAMLANDI: ${done.title}"
        }
        p.hacksSucceeded++
        p.breached.add(t.id)
        p.addXp((t.xp * 0.6 * SkillTree.xpMultiplier(p)).toLong())
        AchievementEngine.checkAll(p)
        return lines
    }

    fun clean(p: PlayerState): List<String> {
        val s = session ?: return listOf("!! aktif oturum yok")
        val wipe = p.ownedSoftware.contains("sw_stealth_wipe")
        val power = if (wipe) 30 else 15
        val before = s.trace
        s.trace = (s.trace - power).coerceAtLeast(0)
        s.cleaned = true
        return listOf(
            ">> loglar düzenleniyor${if (wipe) " (LogSilici)" else ""}: iz $before -> ${s.trace}",
            if (s.trace <= 5) ">> neredeyse iz bırakmadın. disconnect ile güvenle çık." else ">> biraz daha clean yapabilirsin."
        )
    }

    fun disconnect(p: PlayerState): List<String> {
        val s = session ?: return listOf("!! aktif oturum yok")
        val t = ContentDB.target(s.targetId) ?: run {
            session = null
            return listOf("!! hedef kayboldu, oturum kapandı")
        }
        val leaked = (s.trace / 4).coerceAtLeast(if (s.cleaned) 1 else 4)
        val heat = TraceSystem.addHeat(p, leaked)
        val lines = mutableListOf<String>()
        lines += ">> oturum kapatılıyor..."
        if (s.looted > 0) lines += ">> toplam ganimet: ${Fmt.credits(s.looted)} | heat +$heat (şu an ${p.heat})"
        else lines += ">> ganimet yok, sessiz çıkış. heat +$heat"
        if (s.rooted && s.cleaned && s.trace <= 10 && s.looted > 0) {
            GameRepository.meta.put("deep_clean_flag", true)
            lines += "*** KUSUZSUZ ÇIKIŞ: kök + ganimet + minimal iz. Efsane iş."
        }
        botnetHint(p, t)?.let { lines += it }
        session = null
        return lines
    }

    private fun botnetHint(p: PlayerState, t: TargetDef): String? {
        return when {
            p.botnet.contains(t.id) -> ">> bu hedef zaten botnet'te."
            !p.ownedSoftware.contains("sw_botnet_master") && t.security <= 5 ->
                ">> not: BotnetKit satın alırsan bu hedefi zombi yapabilirsin (botnet recruit ${t.id})"
            else -> null
        }
    }

    // ---------- botnet ----------

    fun botnetIncomePerTick(p: PlayerState): Long {
        var income = 0L
        p.botnet.forEach { id ->
            val t = ContentDB.target(id) ?: return@forEach
            income += t.security * 12L
        }
        return income
    }

    fun botnetRecruit(p: PlayerState, targetId: String): List<String> {
        val t = ContentDB.target(targetId) ?: return listOf("!! hedef bulunamadi: $targetId")
        if (!p.ownedSoftware.contains("sw_botnet_master")) return listOf("!! BotnetKit gerekli (shop sw → buy sw_botnet_master)")
        if (!p.breached.contains(targetId)) return listOf("!! önce ${t.name} hedefini ele geçir (breach).")
        if (p.botnet.contains(targetId)) return listOf(">> ${t.name} zaten botnet'te.")
        p.botnet.add(targetId)
        EventLog.add("BOTNET", "${t.name} zombi ağına katıldı (${p.botnet.size} zombi)")
        return listOf(
            ">> ${t.name} zombi ağına eklendi.",
            ">> zombi sayısı: ${p.botnet.size} | tick başına gelir: ${Fmt.credits(botnetIncomePerTick(p))}",
            ">> uyarı: her zombi günlük heat +1 üretir."
        )
    }

    fun botnetList(p: PlayerState): List<String> {
        if (p.botnet.isEmpty()) return listOf("botnet boş. breach + 'botnet recruit <id>' ile büyüt.")
        val lines = mutableListOf("BOTNET: ${p.botnet.size} zombi | tick başına ${Fmt.credits(botnetIncomePerTick(p))}")
        p.botnet.forEach { id ->
            val t = ContentDB.target(id)
            lines += "  ${id.padEnd(12)} ${t?.name ?: "?"} (guv ${t?.security ?: 0})"
        }
        return lines
    }

    // ---------- misc ----------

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
