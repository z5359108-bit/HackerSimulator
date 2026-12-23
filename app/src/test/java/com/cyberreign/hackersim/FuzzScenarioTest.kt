package com.cyberreign.hackersim

import com.cyberreign.hackersim.data.ContentDB
import com.cyberreign.hackersim.game.AchievementEngine
import com.cyberreign.hackersim.game.Economy
import com.cyberreign.hackersim.game.HackerEngine
import com.cyberreign.hackersim.game.MissionEngine
import com.cyberreign.hackersim.game.SkillTree
import com.cyberreign.hackersim.game.TraceSystem
import com.cyberreign.hackersim.terminal.TerminalCommands
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/**
 * Rastgele yüzlerce oyun senaryosu: her senaryoda rastgele eylemler ve terminal komutları
 * çalıştırılır; her adımdan sonra oyun değişmezleri (invariants) doğrulanır.
 */
class FuzzScenarioTest {

    private val archetypes = listOf("balanced", "phantom", "breacher", "analyst")
    private val allTargets = ContentDB.targets.map { it.id }
    private val allSoftware = ContentDB.software.map { it.id }
    private val allHardware = ContentDB.hardware.map { it.id }
    private val allMissions = ContentDB.missions.map { it.id }
    private val allSkills = ContentDB.skillTrees.map { it.id }

    private val terminalCommands = listOf(
        "help", "sysinfo", "whoami", "scan", "status", "trace", "balance", "missions",
        "story", "jobs", "achievements", "log", "botnet list", "shop", "shop sw", "shop hw",
        "skills", "sudo", "rm", "clear", "bilinmeyen", "probe", "hack", "hack yok_oyle_bir_id",
        "connect", "exploit", "escalate", "loot", "clean", "disconnect", "work",
        "deposit 100", "withdraw 100", "loan 500", "repay 500", "deposit -5", "withdraw abc",
        "btc", "btc buy 100", "btc sell 100", "btc sell -3", "btc foo bar",
        "buy sw_portscanner", "buy cpu_mid", "buy yok", "upgrade sk_n1", "upgrade yok",
        "accept m_s1", "accept m_c1", "abort", "accept yok", "botnet recruit t_transit",
        "cover", "crack", "firewall"
    )

    private fun assertInvariants(p: com.cyberreign.hackersim.data.PlayerState, ctx: String) {
        assertTrue("$ctx credits>=0 (${p.credits})", p.credits >= 0)
        assertTrue("$ctx bank>=0", p.bankCredits >= 0)
        assertTrue("$ctx debt>=0", p.debt >= 0)
        assertTrue("$ctx btc>=0", p.btc >= 0.0)
        assertTrue("$ctx heat range (${p.heat})", p.heat in 0..150)
        assertTrue("$ctx xp>=0", p.xp >= 0)
        assertTrue("$ctx level>=1", p.level >= 1)
        assertTrue("$ctx skillPoints>=0", p.skillPoints >= 0)
        assertTrue("$ctx totalEarned>=0", p.totalEarned >= 0)
        assertTrue("$ctx hacksAttempted>=0", p.hacksAttempted >= 0)
        assertTrue("$ctx hacksSucceeded<=attempted", p.hacksSucceeded <= p.hacksAttempted)
        p.intel.values.forEach { assertTrue("$ctx intel range $it", it in 0..100) }
        HackerEngine.session?.let { s ->
            assertTrue("$ctx trace>=0", s.trace >= 0)
            assertTrue("$ctx lootLeft>=0", s.lootLeft >= 0)
            assertTrue("$ctx looted>=0", s.looted >= 0)
            assertTrue("$ctx failCount in 0..3", s.failCount in 0..3)
        }
    }

    private fun simulateTick(p: com.cyberreign.hackersim.data.PlayerState, rng: Random) {
        p.ticks++
        Economy.tickPrice()
        TraceSystem.reduceHeat(p, 2)
        HackerEngine.tickSession(p).forEach { }
        if (p.botnet.isNotEmpty()) {
            Economy.addCredits(p, HackerEngine.botnetIncomePerTick(p), "BOTNET")
        }
        if (p.heat >= 60 && rng.nextDouble() < 0.15) TraceSystem.raidCheck(p)
        AchievementEngine.checkAll(p)
        assertInvariants(p, "tick")
    }

    @Test
    fun `300 random scenarios stay consistent`() {
        val rng = Random(20240607)
        repeat(300) { scenario ->
            val p = TestHarness.freshState(archetype = archetypes.random(rng))
            if (rng.nextDouble() < 0.5) p.ownedSoftware.add("sw_portscanner")
            if (rng.nextDouble() < 0.3) p.ownedSoftware.add("sw_exploit_basic")
            if (rng.nextDouble() < 0.2) p.ownedSoftware.add("sw_cracker")
            if (rng.nextDouble() < 0.2) p.ownedSoftware.add("sw_botnet_master")

            repeat(120) { step ->
                val roll = rng.nextDouble()
                when {
                    roll < 0.15 -> {
                        val t = ContentDB.target(allTargets.random(rng))!!
                        when (rng.nextInt(4)) {
                            0 -> HackerEngine.probe(p, t)
                            1 -> HackerEngine.hack(p, t)
                            2 -> HackerEngine.downloadAll(p, t)
                            else -> HackerEngine.connect(p, t)
                        }
                    }
                    roll < 0.30 -> {
                        when (rng.nextInt(6)) {
                            0 -> HackerEngine.exploit(p)
                            1 -> HackerEngine.escalate(p)
                            2 -> HackerEngine.loot(p)
                            3 -> HackerEngine.clean(p)
                            4 -> HackerEngine.disconnect(p)
                            else -> HackerEngine.botnetRecruit(p, allTargets.random(rng))
                        }
                    }
                    roll < 0.42 -> {
                        TerminalCommands.execute(terminalCommands.random(rng))
                    }
                    roll < 0.52 -> {
                        val m = ContentDB.mission(allMissions.random(rng))!!
                        if (rng.nextBoolean()) MissionEngine.accept(p, m)
                        else MissionEngine.checkCompletion(
                            p, rng.nextBoolean(), m.targetId ?: allTargets.random(rng)
                        )
                    }
                    roll < 0.62 -> {
                        SkillTree.upgrade(p, allSkills.random(rng))
                    }
                    roll < 0.72 -> {
                        if (rng.nextBoolean()) {
                            val item = ContentDB.hardware(allHardware.random(rng))
                            if (item != null && p.credits >= item.price) {
                                p.credits -= item.price
                                p.ownedHardware.add(item.id)
                            }
                        } else {
                            val item = ContentDB.software(allSoftware.random(rng))
                            if (item != null && p.credits >= item.price) {
                                p.credits -= item.price
                                p.ownedSoftware.add(item.id)
                            }
                        }
                    }
                    roll < 0.80 -> {
                        if (rng.nextBoolean()) Economy.deposit((1..500).random(rng).toLong())
                        else Economy.withdraw((1..500).random(rng).toLong())
                    }
                    roll < 0.86 -> {
                        Economy.buyBtc((1..2000).random(rng).toLong())
                    }
                    roll < 0.92 -> {
                        if (p.btc > 0) Economy.sellBtc(p.btc * rng.nextDouble())
                    }
                    roll < 0.96 -> {
                        TraceSystem.addHeat(p, (1..30).random(rng))
                        if (rng.nextBoolean()) TraceSystem.coverTracks(p)
                    }
                    else -> {
                        p.addXp((10..500).random(rng).toLong())
                    }
                }
                assertInvariants(p, "scenario=$scenario step=$step roll=$roll")
                if (step % 15 == 0) simulateTick(p, rng)
            }
            if (HackerEngine.session != null) HackerEngine.disconnect(p)
            assertInvariants(p, "end scenario=$scenario")
        }
    }

    @Test
    fun `terminal commands never crash at extreme heat`() {
        val rng = Random(4242)
        repeat(200) {
            val p = TestHarness.freshState()
            p.heat = (100..150).random(rng)
            val out = TerminalCommands.execute("trace")
            assertTrue(out.isNotEmpty())
            assertTrue(out.first().contains("/100"))
            HackerEngine.connect(p, ContentDB.target(allTargets.random(rng)) ?: ContentDB.target("t_transit")!!)
            HackerEngine.session?.trace = (95..140).random(rng)
            val status = TerminalCommands.execute("status")
            assertTrue(status.isNotEmpty())
            if (HackerEngine.session != null) HackerEngine.disconnect(p)
        }
    }

    @Test
    fun `rapid connect disconnect loops never corrupt state`() {
        val rng = Random(777)
        repeat(150) {
            val p = TestHarness.freshState()
            repeat(20) {
                HackerEngine.connect(p, ContentDB.target("t_transit")!!)
                HackerEngine.exploit(p)
                HackerEngine.loot(p)
                HackerEngine.clean(p)
                HackerEngine.disconnect(p)
            }
            assertInvariants(p, "loop")
        }
    }

    @Test
    fun `credits and earned accounting never diverge from zero baseline`() {
        val rng = Random(9090)
        repeat(100) {
            val p = TestHarness.freshState(credits = 0)
            repeat(60) {
                val t = ContentDB.target(allTargets.random(rng))!!
                if (HackerEngine.session == null && rng.nextBoolean()) {
                    HackerEngine.connect(p, t)
                } else {
                    HackerEngine.hack(p, t)
                }
                Economy.addCredits(p, 0, "ZERO")
                Economy.addCredits(p, -3, "NEG")
            }
            assertEquals(p.credits, p.totalEarned)
            assertInvariants(p, "accounting")
        }
    }
}
