package com.cyberreign.hackersim

import com.cyberreign.hackersim.data.ContentDB
import com.cyberreign.hackersim.game.AchievementEngine
import com.cyberreign.hackersim.game.HackerEngine
import com.cyberreign.hackersim.game.MissionEngine
import com.cyberreign.hackersim.game.SkillTree
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class EngineTest {

    @Before
    fun setup() {
        TestHarness.freshState()
    }

    private fun transit() = ContentDB.target("t_transit")!!
    private fun hospital() = ContentDB.target("t_hospital")!!

    // ---------- probe ----------

    @Test
    fun `probe grants intel and reveals data progressively`() {
        val p = TestHarness.state()
        val lines1 = HackerEngine.probe(p, transit())
        assertTrue(lines1.any { it.contains("istihbarat") })
        val i1 = HackerEngine.intel(p, "t_transit")
        assertTrue(i1 > 0)
        val lines2 = HackerEngine.probe(p, transit())
        assertTrue(HackerEngine.intel(p, "t_transit") > i1)
        assertTrue(lines2.any { it.contains("PORT") })
    }

    @Test
    fun `probe with scanner grants more intel`() {
        val p = TestHarness.state()
        p.ownedSoftware.add("sw_portscanner")
        HackerEngine.probe(p, transit())
        assertTrue(HackerEngine.intel(p, "t_transit") >= 35)
    }

    @Test
    fun `analyst probe grants bonus intel`() {
        val plain = TestHarness.freshState("balanced")
        HackerEngine.probe(plain, transit())
        val analyst = TestHarness.freshState("analyst")
        HackerEngine.probe(analyst, transit())
        assertTrue(HackerEngine.intel(analyst, "t_transit") > HackerEngine.intel(plain, "t_transit"))
    }

    @Test
    fun `probe warns when exploit missing`() {
        val p = TestHarness.state()
        val lines = HackerEngine.probe(p, hospital())
        assertTrue(lines.any { it.contains("UYARI") })
    }

    // ---------- quick hack ----------

    @Test
    fun `hack without required exploit fails safely`() {
        val p = TestHarness.state()
        val credits = p.credits
        val r = HackerEngine.hack(p, hospital())
        assertFalse(r.success)
        assertEquals(credits, p.credits)
        assertTrue(p.heat > 0)
    }

    @Test
    fun `many quick hacks keep invariants`() {
        val p = TestHarness.state()
        p.credits = 0
        p.totalEarned = 0
        var successes = 0
        repeat(300) {
            val r = HackerEngine.hack(p, transit())
            assertTrue(p.credits >= 0)
            assertTrue(p.heat in 0..150)
            if (r.success) {
                successes++
                assertTrue("loot within quick-hit ceiling", r.loot <= transit().lootMax)
                assertTrue(p.breached.contains("t_transit"))
            }
        }
        assertTrue("expected some successes over 300 tries, got $successes", successes > 10)
        assertEquals(p.credits, p.totalEarned)
    }

    @Test
    fun `breacher archetype has more hack power`() {
        val a = TestHarness.freshState("balanced")
        val b = TestHarness.freshState("breacher")
        assertEquals(
            com.cyberreign.hackersim.game.Device.hackPower(a) + 2,
            com.cyberreign.hackersim.game.Device.hackPower(b)
        )
    }

    @Test
    fun `phantom archetype has more stealth`() {
        val a = TestHarness.freshState("balanced")
        val b = TestHarness.freshState("phantom")
        assertEquals(
            com.cyberreign.hackersim.game.Device.stealthScore(a) + 2,
            com.cyberreign.hackersim.game.Device.stealthScore(b)
        )
    }

    // ---------- deep session ----------

    @Test
    fun `connect requires exploit when gated`() {
        val p = TestHarness.state()
        val out = HackerEngine.connect(p, hospital())
        assertTrue(out.first().contains("!!"))
        assertNull(HackerEngine.session)
    }

    @Test
    fun `only one session at a time`() {
        val p = TestHarness.state()
        HackerEngine.connect(p, transit())
        assertNotNull(HackerEngine.session)
        val out = HackerEngine.connect(p, transit())
        assertTrue(out.first().contains("!!"))
    }

    @Test
    fun `session lifecycle invariants under repeated play`() {
        repeat(100) {
            val p = TestHarness.freshState()
            HackerEngine.connect(p, transit())
            var rooted = false
            repeat(12) {
                val s = HackerEngine.session
                if (s == null) return@repeat
                if (!s.rooted) {
                    val out = HackerEngine.exploit(p)
                    assertTrue(out.isNotEmpty())
                    if (HackerEngine.session?.rooted == true) rooted = true
                } else {
                    val out = HackerEngine.loot(p)
                    val s2 = HackerEngine.session
                    if (s2 != null) {
                        assertTrue(s2.lootLeft >= 0)
                        assertTrue(s2.looted >= 0)
                        assertTrue(s2.looted + s2.lootLeft <= 12_000 * 2)
                    }
                    assertTrue(out.isNotEmpty())
                }
                assertTrue(p.credits >= 0)
                assertTrue(p.heat in 0..150)
            }
            if (HackerEngine.session != null) {
                HackerEngine.clean(p)
                HackerEngine.disconnect(p)
            }
            assertNull(HackerEngine.session)
            if (rooted) assertTrue(p.hacksSucceeded >= 1)
        }
    }

    @Test
    fun `exploit and loot rejected without session`() {
        val p = TestHarness.state()
        assertTrue(HackerEngine.exploit(p).first().contains("!!"))
        assertTrue(HackerEngine.loot(p).first().contains("!!"))
        assertTrue(HackerEngine.clean(p).first().contains("!!"))
        assertTrue(HackerEngine.disconnect(p).first().contains("!!"))
        assertTrue(HackerEngine.escalate(p).first().contains("!!"))
    }

    @Test
    fun `loot requires root`() {
        val p = TestHarness.state()
        HackerEngine.connect(p, transit())
        val out = HackerEngine.loot(p)
        assertTrue(out.first().contains("!!"))
        HackerEngine.disconnect(p)
    }

    @Test
    fun `firewall bypass guarantees exploit success`() {
        val p = TestHarness.state()
        p.ownedSoftware.add("sw_exploit_adv")
        HackerEngine.connect(p, hospital())
        val s = HackerEngine.session!!
        s.fwBypassed = true
        val out = HackerEngine.exploit(p)
        assertTrue(out.first().contains("bypass"))
        assertEquals("ERİŞİM", HackerEngine.session!!.stage)
        assertTrue(HackerEngine.session!!.rooted || hospital().encrypted)
    }

    @Test
    fun `escalate requires cracker on encrypted targets`() {
        val p = TestHarness.state()
        p.ownedSoftware.add("sw_exploit_adv")
        HackerEngine.connect(p, hospital())
        val s = HackerEngine.session!!
        s.stage = "ERİŞİM"
        val out = HackerEngine.escalate(p)
        assertTrue(out.first().contains("!!"))
        HackerEngine.disconnect(p)
    }

    @Test
    fun `hashCracked flag guarantees root`() {
        val p = TestHarness.state()
        p.ownedSoftware.add("sw_exploit_adv")
        p.ownedSoftware.add("sw_cracker_rainbow")
        HackerEngine.connect(p, hospital())
        val s = HackerEngine.session!!
        s.stage = "ERİŞİM"
        s.hashCracked = true
        val out = HackerEngine.escalate(p)
        assertTrue(HackerEngine.session!!.rooted)
        assertTrue(out.isNotEmpty())
        HackerEngine.disconnect(p)
    }

    @Test
    fun `escalate on unencrypted target is informative`() {
        val p = TestHarness.state()
        HackerEngine.connect(p, transit())
        val out = HackerEngine.escalate(p)
        assertTrue(out.first().contains("kilit yok") || out.first().contains("yeterli"))
        HackerEngine.disconnect(p)
    }

    // ---------- botnet ----------

    @Test
    fun `botnet recruit rules`() {
        val p = TestHarness.state()
        val out1 = HackerEngine.botnetRecruit(p, "t_transit")
        assertTrue(out1.first().contains("!!"))
        p.ownedSoftware.add("sw_botnet_master")
        val out2 = HackerEngine.botnetRecruit(p, "t_transit")
        assertTrue(out2.first().contains("!!"))
        p.breached.add("t_transit")
        val out3 = HackerEngine.botnetRecruit(p, "t_transit")
        assertTrue(out3.any { it.contains("zombi") })
        val out4 = HackerEngine.botnetRecruit(p, "t_transit")
        assertTrue(out4.first().contains("zaten"))
        assertTrue(HackerEngine.botnetIncomePerTick(p) > 0)
        assertTrue(HackerEngine.botnetList(p).isNotEmpty())
    }

    // ---------- missions ----------

    @Test
    fun `mission state matrix`() {
        val p = TestHarness.state()
        val s2 = ContentDB.mission("m_s2")!!
        assertEquals("KİLİTLİ", MissionEngine.missionState(p, s2))
        p.storyChapter = 1
        assertEquals("AÇIK", MissionEngine.missionState(p, s2))
        p.activeMission = "m_s2"
        assertEquals("AKTİF", MissionEngine.missionState(p, s2))
        p.completedMissions.add("m_s2")
        p.activeMission = null
        assertEquals("TAMAM", MissionEngine.missionState(p, s2))
    }

    @Test
    fun `mission accept rules`() {
        val p = TestHarness.state()
        val s1 = ContentDB.mission("m_s1")!!
        val s2 = ContentDB.mission("m_s2")!!
        assertTrue(MissionEngine.accept(p, s1))
        assertFalse(MissionEngine.accept(p, s2))
        assertTrue(MissionEngine.abort(p))
        assertFalse(MissionEngine.abort(p))
        p.storyChapter = 1
        assertTrue(MissionEngine.accept(p, s2))
    }

    @Test
    fun `completion only for matching target`() {
        val p = TestHarness.freshState(credits = 0)
        p.activeMission = "m_s1"
        assertNull(MissionEngine.checkCompletion(p, true, "t_school"))
        val done = MissionEngine.checkCompletion(p, true, "t_transit")
        assertNotNull(done)
        assertEquals("m_s1", done!!.id)
        assertNull(p.activeMission)
        assertTrue(p.credits > 0)
        assertEquals(1, p.storyChapter)
    }

    @Test
    fun `failed hack never completes mission`() {
        val p = TestHarness.freshState(credits = 0)
        p.activeMission = "m_s1"
        assertNull(MissionEngine.checkCompletion(p, false, "t_transit"))
    }

    @Test
    fun `story progression reaches the end`() {
        val p = TestHarness.freshState(credits = 0)
        for (chapter in 1..8) {
            val m = MissionEngine.currentStory(p)!!
            p.activeMission = m.id
            assertNotNull(MissionEngine.checkCompletion(p, true, m.targetId))
        }
        assertNull(MissionEngine.currentStory(p))
        assertEquals(8, p.storyChapter)
        AchievementEngine.checkAll(p)
        assertTrue(p.achievements.contains("a_legend"))
    }

    // ---------- skills & achievements ----------

    @Test
    fun `skill upgrade rules`() {
        val p = TestHarness.freshState()
        p.skillPoints = 0
        assertFalse(SkillTree.upgrade(p, "sk_n2"))
        p.skillPoints = 12
        repeat(5) { assertTrue(SkillTree.upgrade(p, "sk_n2")) }
        assertFalse(SkillTree.upgrade(p, "sk_n2"))
        assertFalse(SkillTree.upgrade(p, "yok_boyle"))
        assertTrue(p.achievements.contains("a_max_skill") ||
                AchievementEngine.checkAll(p).let { true })
        AchievementEngine.checkAll(p)
        assertTrue(p.achievements.contains("a_max_skill"))
    }

    @Test
    fun `achievements unlock on conditions`() {
        val p = TestHarness.freshState()
        p.hacksSucceeded = 1
        AchievementEngine.checkAll(p)
        assertTrue(p.achievements.contains("a_first_hack"))
        assertFalse(p.achievements.contains("a_ten_hacks"))
        p.hacksSucceeded = 10
        p.heat = 0
        AchievementEngine.checkAll(p)
        assertTrue(p.achievements.contains("a_ten_hacks"))
        assertTrue(p.achievements.contains("a_ghost"))
        p.breached.add("t_national")
        AchievementEngine.checkAll(p)
        assertTrue(p.achievements.contains("a_agent"))
        ContentDB.hardware.forEach { p.ownedHardware.add(it.id) }
        AchievementEngine.checkAll(p)
        assertTrue(p.achievements.contains("a_collector"))
        p.botnet.addAll(listOf("a", "b", "c", "d", "e"))
        AchievementEngine.checkAll(p)
        assertTrue(p.achievements.contains("a_botnet"))
        p.totalEarned = 60_000
        AchievementEngine.checkAll(p)
        assertTrue(p.achievements.contains("a_rich"))
    }

    @Test
    fun `trader achievement via profit meta`() {
        val p = TestHarness.freshState()
        com.cyberreign.hackersim.data.GameRepository.meta.put("btc_profit", 6000L)
        AchievementEngine.checkAll(p)
        assertTrue(p.achievements.contains("a_trader"))
        com.cyberreign.hackersim.data.GameRepository.meta.put("btc_profit", 100L)
        val p2 = TestHarness.freshState()
        AchievementEngine.checkAll(p2)
        assertFalse(p2.achievements.contains("a_trader"))
    }
}
