package com.cyberreign.hackersim.terminal

import com.cyberreign.hackersim.data.ContentDB
import com.cyberreign.hackersim.data.GameRepository
import com.cyberreign.hackersim.data.TargetDef
import com.cyberreign.hackersim.game.AchievementEngine
import com.cyberreign.hackersim.game.Device
import com.cyberreign.hackersim.game.Economy
import com.cyberreign.hackersim.game.HackerEngine
import com.cyberreign.hackersim.game.MissionEngine
import com.cyberreign.hackersim.game.SkillTree
import com.cyberreign.hackersim.game.TraceSystem
import com.cyberreign.hackersim.util.EventLog
import com.cyberreign.hackersim.util.Fmt

object TerminalCommands {

    var postOutput: ((List<String>) -> Unit)? = null
    var requestMinigame: ((String, String?) -> Unit)? = null

    private fun p() = GameRepository.state

    fun execute(input: String): List<String> {
        val tokens = TerminalParser.tokenize(input)
        if (tokens.isEmpty()) return emptyList()
        val cmd = tokens[0].lowercase()
        val args = tokens.drop(1)
        return try {
            dispatch(cmd, args)
        } catch (e: Exception) {
            listOf("!! hata: ${e.message ?: e.javaClass.simpleName}")
        }
    }

    private fun dispatch(cmd: String, args: List<String>): List<String> {
        return when (cmd) {
            "help" -> help()
            "clear" -> listOf("__CLEAR__")
            "sysinfo" -> sysinfo()
            "whoami" -> whoami()
            "scan" -> scan()
            "probe" -> probe(args)
            "hack" -> hack(args)
            "download" -> download(args)
            "connect" -> connect(args)
            "exploit" -> HackerEngine.exploit(p())
            "escalate" -> HackerEngine.escalate(p())
            "loot" -> HackerEngine.loot(p())
            "clean" -> sessionClean()
            "disconnect" -> sessionDisconnect()
            "status" -> status()
            "botnet" -> botnet(args)
            "crack" -> crack()
            "firewall" -> firewall()
            "cover" -> cover()
            "trace" -> trace()
            "shop" -> shop(args)
            "buy" -> buy(args)
            "skills" -> skills()
            "upgrade" -> upgrade(args)
            "missions" -> missions()
            "story" -> story()
            "accept" -> accept(args)
            "abort" -> abort()
            "balance" -> balance()
            "deposit" -> deposit(args)
            "withdraw" -> withdraw(args)
            "loan" -> loan(args)
            "repay" -> repay(args)
            "btc" -> btc(args)
            "jobs" -> jobs()
            "work" -> work()
            "achievements" -> achievements()
            "log" -> log()
            "save" -> save()
            "sudo" -> sudo()
            "rm" -> rm()
            else -> listOf("bilinmeyen komut: $cmd (help dene)")
        }
    }

    private fun help(): List<String> = listOf(
        "KOMUTLAR:",
        "  sysinfo              - sistem ozetin",
        "  scan                 - agi tara, hedefleri listele",
        "  probe <id>           - hedefi incele (sans hesabi)",
        "  hack <id>            - hizli vuris (%45 ganimet, az risk)",
        "  download <id>        - hizli vuris + arsiv kopya (ekstra odul)",
        "  connect <id>         - DERIN OTURUM ac (tam ganimet havuzu, canli iz riski)",
        "  exploit              - oturumda exploit dene (servis uyumu onemli)",
        "  escalate             - sifreli db'de root hash kir",
        "  loot                 - kok erisimi ile ganimet cek (iz artar)",
        "  clean                - oturum izlerini sil",
        "  disconnect           - oturumu kapat (kalan iz heat olur)",
        "  status               - oturum + botnet durumu",
        "  botnet recruit <id>  - ele gecirdigin sistemi zombi yap (BotnetKit)",
        "  crack                - sifre kirma mini oyunu (HashLok gerekir)",
        "  firewall             - guvenlik duvari mini oyunu",
        "  cover                - izlerini temizle (heat -)",
        "  trace                - heat durumun",
        "  shop <hw|sw>         - magazayi listele",
        "  buy <id>             - esya satin al",
        "  skills               - yetenek agacin",
        "  upgrade <id>         - yetenek yukselt",
        "  missions             - gorevler",
        "  story                - hikaye bolumleri",
        "  accept <id>          - gorev kabul et",
        "  abort                - aktif gorevi birak",
        "  balance              - cuzdan",
        "  deposit/withdraw <n> - banka islemleri",
        "  loan/repay <n>       - kredi islemleri",
        "  btc buy|sell <miktar>- bitcoin al/sat",
        "  jobs / work          - meşru isler",
        "  achievements         - basarimlar",
        "  log                  - olay gunlugu",
        "  save                 - kaydet",
        "  clear                - ekran temizle"
    )

    private fun sysinfo(): List<String> {
        val s = Device.stats(p())
        val active = p().activeMission?.let { ContentDB.mission(it)?.title } ?: "yok"
        return listOf(
            "handle   : ${p().handle}",
            "seviye   : ${p().level}  (xp ${p().xp}/${PlayerXp.xpNeeded(p().level)})",
            "kredi    : ${Fmt.credits(p().credits)}  banka: ${Fmt.credits(p().bankCredits)}",
            "btc      : ${Fmt.btc(p().btc)}  fiyat: ${Fmt.price(Economy.btcPrice)}",
            "heat     : ${p().heat}/100 [${TraceSystem.heatLabel(p().heat)}]",
            "yetenek puanı: ${p().skillPoints}",
            "donanim  : cpu=${s.cpuPower} ram=${s.ramPower} net=${s.netPower} gpu=${s.gpuPower} sogutma=${s.coolPower}",
            "hack gucu: ${Device.hackPower(p())} | gizlilik: ${Device.stealthScore(p())}",
            "aktif gorev: $active"
        )
    }

    private fun whoami(): List<String> = listOf(
        "${p().handle} - seviye ${p().level} hacker",
        "${p().hacksSucceeded} basarili sızma | ${p().crackedPasswords} kirilan sifre",
        "kayit: gun ${p().daysSurvived} | toplam kazanilen: ${Fmt.credits(p().totalEarned)}"
    )

    private fun scan(): List<String> {
        val lines = mutableListOf(">> ag taranıyor...")
        ContentDB.targets.forEach { t ->
            val known = p().breached.contains(t.id)
            val tag = if (known) " [ELE GECIRILDI]" else ""
            val exploit = t.minExploit?.let { ContentDB.software(it)?.name } ?: "acik"
            lines += "  ${t.id.padEnd(10)} ${t.name.padEnd(30)} guv:${t.security}/10 exploit:$exploit$tag"
        }
        lines += ">> ${ContentDB.targets.size} hedef bulundu. probe <id> ile incele."
        AchievementEngine.checkAll(p())
        return lines
    }

    private fun probe(args: List<String>): List<String> {
        val t = resolveTarget(args.getOrNull(0)) ?: return listOf("kullanim: probe <id> (scan ile id'leri gor)")
        return HackerEngine.probe(p(), t)
    }

    private fun hack(args: List<String>): List<String> {
        val t = resolveTarget(args.getOrNull(0)) ?: return listOf("kullanim: hack <id>")
        val result = HackerEngine.hack(p(), t)
        if (result.success) {
            MissionEngine.checkCompletion(p(), true, t.id)
            AchievementEngine.checkAll(p())
        }
        return result.lines
    }

    private fun download(args: List<String>): List<String> {
        val t = resolveTarget(args.getOrNull(0)) ?: return listOf("kullanim: download <id>")
        val result = HackerEngine.downloadAll(p(), t)
        if (result.success) {
            MissionEngine.checkCompletion(p(), true, t.id)
            AchievementEngine.checkAll(p())
        }
        return result.lines
    }

    private fun connect(args: List<String>): List<String> {
        val t = resolveTarget(args.getOrNull(0)) ?: return listOf("kullanim: connect <id>")
        val out = HackerEngine.connect(p(), t)
        AchievementEngine.checkAll(p())
        return out
    }

    private fun sessionClean(): List<String> = HackerEngine.clean(p())

    private fun sessionDisconnect(): List<String> {
        val out = HackerEngine.disconnect(p())
        AchievementEngine.checkAll(p())
        return out
    }

    private fun status(): List<String> {
        val lines = mutableListOf<String>()
        val s = HackerEngine.session
        if (s == null) {
            lines += ">> aktif oturum yok"
        } else {
            val t = ContentDB.target(s.targetId)
            val bar = buildString { repeat(s.trace / 5) { append("#") }; repeat(20 - s.trace / 5) { append(".") } }
            lines += "OTURUM: ${t?.name} (${s.targetId})"
            lines += "  asama  : ${s.stage}${if (s.rooted) " [ROOT]" else ""}"
            lines += "  ganimet: alinan ${Fmt.credits(s.looted)} / kalan ${Fmt.credits(s.lootLeft)}"
            lines += "  iz     : [$bar] ${s.trace}/100 (tick basina ~${HackerEngine.traceRate(p(), t!!)})"
            lines += "  komutlar: exploit${if (s.rooted) "" else "/escalate"} | loot | clean | disconnect"
        }
        lines += ""
        lines += HackerEngine.botnetList(p())
        return lines
    }

    private fun botnet(args: List<String>): List<String> {
        return when (args.getOrNull(0)?.lowercase()) {
            "recruit" -> HackerEngine.botnetRecruit(p(), args.getOrNull(1) ?: "")
            "list", null, "status" -> HackerEngine.botnetList(p())
            else -> listOf("kullanim: botnet [recruit <id>|list]")
        }
    }

    private fun crack(): List<String> {
        if (!p().ownedSoftware.contains("sw_cracker") && !p().ownedSoftware.contains("sw_cracker_rainbow")) {
            return listOf("!! sifre kirmak icin HashLok veya Gokkusagi Atlas satin al (shop sw)")
        }
        requestMinigame?.invoke("brute", null)
        return listOf(">> HashLok baslatildi, mini oyun penceresini kullan...")
    }

    private fun firewall(): List<String> {
        requestMinigame?.invoke("firewall", null)
        return listOf(">> guvenlik duvari delme modulu yuklendi...")
    }

    private fun cover(): List<String> {
        val removed = TraceSystem.coverTracks(p())
        AchievementEngine.checkAll(p())
        return listOf(">> izler temizlendi: heat -${removed} (simdi ${p().heat})")
    }

    private fun trace(): List<String> {
        val h = p().heat
        val bar = buildString { repeat(h / 5) { append("#") }; repeat(20 - h / 5) { append(".") } }
        return listOf("heat [$bar] $h/100 [${TraceSystem.heatLabel(h)}]",
            if (h >= 60) "!! baskin riski yuksek, 'cover' ile iz sil" else "net sessiz")
    }

    private fun shop(args: List<String>): List<String> {
        val cat = args.getOrNull(0)?.lowercase()
        val lines = mutableListOf("MAGAZA - buy <id> ile satin al")
        if (cat == "hw" || cat == null) {
            lines += "DONANIM:"
            ContentDB.hardware.forEach {
                val owned = p().ownedHardware.contains(it.id)
                lines += "  ${it.id.padEnd(14)} ${it.name.padEnd(18)} ${it.category.padEnd(5)} ${Fmt.credits(it.price).padEnd(12)} guc:${it.power}${if (owned) " [SAHIBSIN]" else ""}"
            }
        }
        if (cat == "sw" || cat == null) {
            lines += "YAZILIM:"
            ContentDB.software.forEach {
                val owned = p().ownedSoftware.contains(it.id)
                lines += "  ${it.id.padEnd(14)} ${it.name.padEnd(18)} ${it.kind.padEnd(8)} ${Fmt.credits(it.price).padEnd(12)} guc:${it.power}${if (owned) " [SAHIBSIN]" else ""}"
            }
        }
        return lines
    }

    private fun buy(args: List<String>): List<String> {
        val id = args.getOrNull(0) ?: return listOf("kullanim: buy <id>")
        val p = p()
        val hw = ContentDB.hardware(id)
        val sw = ContentDB.software(id)
        if (hw == null && sw == null) return listOf("esya bulunamadi: $id")
        val name = hw?.name ?: sw?.name
        val price = hw?.price ?: sw?.price
        val owned = hw?.let { p.ownedHardware.contains(it.id) } ?: false ||
                sw?.let { p.ownedSoftware.contains(it.id) } ?: false
        if (owned) return listOf("$name zaten sende")
        if (p.credits < (price ?: 0)) return listOf("yetersiz kredi: ${Fmt.credits(price ?: 0)} gerekli")
        p.credits -= price ?: 0
        if (hw != null) p.ownedHardware.add(hw.id) else p.ownedSoftware.add(sw!!.id)
        EventLog.add("SHOP", "$name alindi")
        AchievementEngine.checkAll(p)
        return listOf(">> $name satin alindi: -${Fmt.credits(price ?: 0)}", ">> kurulum tamamlandi")
    }

    private fun skills(): List<String> {
        val lines = mutableListOf("YETENEK AGACI - puan: ${p().skillPoints} (upgrade <id>)")
        var lastTree = ""
        ContentDB.skillTrees.forEach { n ->
            if (n.tree != lastTree) { lines += " ${n.tree}:"; lastTree = n.tree }
            val r = p().skills[n.id] ?: 0
            lines += "  ${n.id.padEnd(8)} ${n.name.padEnd(16)} [$r/${n.maxRank}] ${n.desc}"
        }
        return lines
    }

    private fun upgrade(args: List<String>): List<String> {
        val id = args.getOrNull(0) ?: return listOf("kullanim: upgrade <id>")
        val ok = SkillTree.upgrade(p(), id)
        return if (ok) {
            AchievementEngine.checkAll(p())
            listOf(">> yukseltildi: ${ContentDB.skill(id)?.name} [${p().skills[id]}/${ContentDB.skill(id)?.maxRank}]")
        } else {
            listOf("!! yukseltilemedi (puan yetersiz veya max rütbe)")
        }
    }

    private fun missions(): List<String> {
        val lines = mutableListOf("GOREVLER (accept <id>):")
        val active = p().activeMission?.let { ContentDB.mission(it) }
        if (active != null) lines += " AKTIF: ${active.title} - ${active.desc} (abort ile birak)"
        val story = MissionEngine.currentStory(p())
        if (story != null) {
            lines += " HIKAYE:"
            lines += "  ${story.id.padEnd(8)} ${story.title.padEnd(20)} odul:${Fmt.credits(story.reward)} seviye:${story.requiredLevel}"
        }
        val contracts = MissionEngine.availableContracts(p())
        if (contracts.isNotEmpty()) {
            lines += " FRILANS:"
            contracts.forEach {
                lines += "  ${it.id.padEnd(8)} ${it.title.padEnd(20)} odul:${Fmt.credits(it.reward)} seviye:${it.requiredLevel}"
            }
        }
        return lines
    }

    private fun story(): List<String> {
        val lines = mutableListOf("HIKAYE - 'CyberReign'")
        MissionEngine.storyProgress(p()).forEach { m ->
            val state = MissionEngine.missionState(p(), m)
            lines += "  bolum ${m.chapter}: ${m.title} [$state]"
        }
        return lines
    }

    private fun accept(args: List<String>): List<String> {
        val m = ContentDB.mission(args.getOrNull(0) ?: "")
            ?: return listOf("gorev bulunamadi (missions dene)")
        return if (MissionEngine.accept(p(), m)) listOf(">> gorev kabul: ${m.title}", ">> ${m.desc}")
        else listOf("!! kabul edilemedi (aktif gorev var ya da kilitli)")
    }

    private fun abort(): List<String> =
        if (MissionEngine.abort(p())) listOf(">> gorev birakildi") else listOf("!! aktif gorev yok")

    private fun balance(): List<String> = listOf(
        "cuzdan : ${Fmt.credits(p().credits)}",
        "banka  : ${Fmt.credits(p().bankCredits)}",
        "borc   : ${Fmt.credits(p().debt)}",
        "btc    : ${Fmt.btc(p().btc)} x ${Fmt.price(Economy.btcPrice)} = ${Fmt.credits((p().btc * Economy.btcPrice).toLong())}",
        "toplam varlik: ${Fmt.credits(p().credits + p().bankCredits - p().debt + (p().btc * Economy.btcPrice).toLong())}"
    )

    private fun deposit(args: List<String>): List<String> {
        val n = args.getOrNull(0)?.toLongOrNull() ?: return listOf("kullanim: deposit <miktar>")
        return if (Economy.deposit(n)) listOf(">> bankaya yatirildi: ${Fmt.credits(n)}") else listOf("!! gecersiz miktar")
    }

    private fun withdraw(args: List<String>): List<String> {
        val n = args.getOrNull(0)?.toLongOrNull() ?: return listOf("kullanim: withdraw <miktar>")
        return if (Economy.withdraw(n)) listOf(">> bankadan cekildi: ${Fmt.credits(n)}") else listOf("!! gecersiz miktar")
    }

    private fun loan(args: List<String>): List<String> {
        val n = args.getOrNull(0)?.toLongOrNull() ?: return listOf("kullanim: loan <miktar>")
        return if (Economy.takeLoan(n)) listOf(">> kredi alindi: ${Fmt.credits(n)} (borc: ${Fmt.credits(p().debt)})")
        else listOf("!! limit asildi (max ${Fmt.credits(Economy.LOAN_LIMIT)})")
    }

    private fun repay(args: List<String>): List<String> {
        val n = args.getOrNull(0)?.toLongOrNull() ?: return listOf("kullanim: repay <miktar>")
        return if (Economy.repay(n)) listOf(">> odeme: ${Fmt.credits(n)} (kalan borc: ${Fmt.credits(p().debt)})")
        else listOf("!! odeme yapilamadi")
    }

    private fun btc(args: List<String>): List<String> {
        val op = args.getOrNull(0)?.lowercase()
        val amount = args.getOrNull(1)?.toDoubleOrNull()
        return when {
            op == "buy" && amount != null -> {
                if (Economy.buyBtc(amount.toLong())) listOf(">> ${Fmt.credits(amount.toLong())} BTC alindi. fiyat: ${Fmt.price(Economy.btcPrice)}")
                else listOf("!! yetersiz kredi")
            }
            op == "sell" && amount != null -> {
                val gained = Economy.sellBtc(amount)
                if (gained > 0) listOf(">> ${Fmt.btc(amount)} satildi: ${Fmt.credits(gained)}")
                else listOf("!! yeterli btc yok")
            }
            op == null -> listOf("btc fiyati: ${Fmt.price(Economy.btcPrice)} | kullanim: btc buy|sell <miktar>")
            else -> listOf("kullanim: btc buy|sell <miktar>")
        }
    }

    private fun jobs(): List<String> = listOf(
        "MESRU ISLER (work ile yap):",
        "  bug-bounty raporu   : 150-400 (seviye 1)",
        "  veri kurtarma       : 300-700 (seviye 3)",
        "  guvenlik danismanligi: 800-1600 (seviye 5)"
    )

    private fun work(): List<String> {
        val p = p()
        val (min, max) = when {
            p.level >= 5 -> 800L to 1600L
            p.level >= 3 -> 300L to 700L
            else -> 150L to 400L
        }
        val pay = (min..max).random().toLong()
        val bonus = (pay * SkillTree.freelanceMultiplier(p)).toLong()
        Economy.addCredits(p, bonus, "IS")
        p.addXp(30)
        return listOf(">> gunluk is tamamlandi: ${Fmt.credits(bonus)} kazandin (+30 XP)")
    }

    private fun achievements(): List<String> {
        val lines = mutableListOf("BASARIMLAR: ${p().achievements.size}/${ContentDB.achievements.size}")
        ContentDB.achievements.forEach { a ->
            val got = p().achievements.contains(a.id)
            val name = if (got || !a.secret) a.name else "???"
            lines += "  [${if (got) "X" else " "}] $name - ${a.desc}"
        }
        return lines
    }

    private fun log(): List<String> = EventLog.all().takeLast(15).map { it.render() }

    private fun save(): List<String> {
        GameRepository.persist()
        return listOf(">> oyun kaydedildi")
    }

    private fun sudo(): List<String> = listOf(
        "sudo: yetki reddedildi. Bu terminalde zaten koktesin, dostum."
    )

    private fun rm(): List<String> = listOf(
        "rm: riskli emir. Gercek sistemlerde denemeye kalkma :)"
    )

    private fun resolveTarget(idOrName: String?): TargetDef? {
        if (idOrName == null) return null
        ContentDB.target(idOrName)?.let { return it }
        return ContentDB.targets.firstOrNull {
            it.name.lowercase().contains(idOrName.lowercase())
        }
    }

    private object PlayerXp {
        fun xpNeeded(level: Int): Long = 100L * level * level
    }
}
