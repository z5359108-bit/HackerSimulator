package com.cyberreign.hackersim

import com.cyberreign.hackersim.data.PlayerState
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PlayerStateTest {

    @Test
    fun `defaults are sane`() {
        val p = PlayerState()
        assertEquals(1, p.level)
        assertEquals(0, p.xp)
        assertEquals(500, p.credits)
        assertEquals(0, p.heat)
        assertEquals("balanced", p.archetype)
        assertTrue(p.skills.isEmpty())
    }

    @Test
    fun `addXp levels up and grants skill points`() {
        val p = PlayerState()
        val leveled = p.addXp(100)
        assertTrue(leveled)
        assertEquals(2, p.level)
        assertEquals(5, p.skillPoints)
        assertEquals(0, p.xp)
    }

    @Test
    fun `addXp can skip multiple levels`() {
        val p = PlayerState()
        p.addXp(100 + 400 + 900)
        assertEquals(4, p.level)
        assertEquals(9, p.skillPoints)
        assertEquals(0, p.xp)
    }

    @Test
    fun `json round trip preserves everything`() {
        val p = PlayerState(handle = "roundtrip", archetype = "phantom")
        p.addXp(150)
        p.credits = 999
        p.bankCredits = 50
        p.debt = 10
        p.btc = 0.5
        p.heat = 77
        p.skills["sk_c1"] = 2
        p.ownedHardware.add("cpu_mid")
        p.ownedSoftware.add("sw_cracker")
        p.completedMissions.add("m_s1")
        p.activeMission = "m_s2"
        p.breached.add("t_transit")
        p.achievements.add("a_first_hack")
        p.intel["t_transit"] = 44
        p.botnet.add("t_cctv")

        val restored = PlayerState.fromJournal(p.toJournal())
        assertEquals("roundtrip", restored.handle)
        assertEquals("phantom", restored.archetype)
        assertEquals(2, restored.level)
        assertEquals(5, restored.skillPoints)
        assertEquals(999, restored.credits)
        assertEquals(50, restored.bankCredits)
        assertEquals(10, restored.debt)
        assertEquals(0.5, restored.btc, 1e-9)
        assertEquals(77, restored.heat)
        assertEquals(2, restored.skills["sk_c1"])
        assertTrue(restored.ownedHardware.contains("cpu_mid"))
        assertTrue(restored.ownedSoftware.contains("sw_cracker"))
        assertTrue(restored.completedMissions.contains("m_s1"))
        assertEquals("m_s2", restored.activeMission)
        assertTrue(restored.breached.contains("t_transit"))
        assertTrue(restored.achievements.contains("a_first_hack"))
        assertEquals(44, restored.intel["t_transit"])
        assertTrue(restored.botnet.contains("t_cctv"))
    }

    @Test
    fun `json tolerates missing fields`() {
        val p = PlayerState.fromJournal(JSONObject())
        assertEquals(1, p.level)
        assertEquals(3, p.skillPoints)
        assertEquals("ghost_0x00", p.handle)
    }

    @Test
    fun `xpNeeded grows quadratically`() {
        assertEquals(100L, PlayerState.xpNeeded(1))
        assertEquals(400L, PlayerState.xpNeeded(2))
        assertEquals(900L, PlayerState.xpNeeded(3))
    }
}
