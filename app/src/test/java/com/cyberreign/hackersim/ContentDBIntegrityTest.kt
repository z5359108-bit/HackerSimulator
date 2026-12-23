package com.cyberreign.hackersim

import com.cyberreign.hackersim.data.ContentDB
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ContentDBIntegrityTest {

    @Test
    fun `all id namespaces are unique`() {
        assertEquals(ContentDB.targets.size, ContentDB.targets.map { it.id }.toSet().size)
        assertEquals(ContentDB.missions.size, ContentDB.missions.map { it.id }.toSet().size)
        assertEquals(ContentDB.software.size, ContentDB.software.map { it.id }.toSet().size)
        assertEquals(ContentDB.hardware.size, ContentDB.hardware.map { it.id }.toSet().size)
        assertEquals(ContentDB.skillTrees.size, ContentDB.skillTrees.map { it.id }.toSet().size)
        assertEquals(ContentDB.achievements.size, ContentDB.achievements.map { it.id }.toSet().size)
    }

    @Test
    fun `targets have sane values`() {
        ContentDB.targets.forEach { t ->
            assertTrue("${t.id} security", t.security in 1..10)
            assertTrue("${t.id} lootMin>0", t.lootMin > 0)
            assertTrue("${t.id} lootMin<=lootMax", t.lootMin <= t.lootMax)
            assertTrue("${t.id} heat>0", t.heatOnSuccess > 0)
            assertTrue("${t.id} xp>0", t.xp > 0)
            assertTrue("${t.id} host not blank", t.host.isNotBlank())
            assertTrue("${t.id} services not empty", t.services.isNotEmpty())
            assertTrue("${t.id} banners not empty", t.banners.isNotEmpty())
            assertTrue("${t.id} os not blank", t.os.isNotBlank())
            assertTrue("${t.id} note not blank", t.note.isNotBlank())
            if (t.encrypted) assertTrue("${t.id} encrypted needs sec>=3", t.security >= 3)
        }
    }

    @Test
    fun `targets progress by loot and security`() {
        val byLoot = ContentDB.targets.sortedBy { it.lootMax }
        val secs = byLoot.map { it.security }
        assertTrue("security should not decrease as loot grows", secs.zipWithNext().all { (a, b) -> a <= b })
    }

    @Test
    fun `all banner lines parse to port-service-version`() {
        ContentDB.targets.forEach { t ->
            t.banners.forEach { b ->
                val parts = b.trim().split(Regex("\\s+"))
                assertTrue("${t.id} banner '$b' too short", parts.size >= 3)
                assertTrue("${t.id} banner port numeric", parts[0].endsWith("/tcp"))
            }
        }
    }

    @Test
    fun `services use known categories`() {
        val known = setOf("ssh", "http", "db", "rdp", "voip", "scada", "iot")
        ContentDB.targets.forEach { t ->
            t.services.forEach { assertTrue("${t.id} service $it", it in known) }
        }
    }

    @Test
    fun `mission target and exploit references exist`() {
        ContentDB.missions.forEach { m ->
            m.targetId?.let { assertNotNull("${m.id} target", ContentDB.target(it)) }
            assertTrue("${m.id} reward>0", m.reward > 0)
            assertTrue("${m.id} xp>0", m.xp > 0)
            assertTrue("${m.id} level>=1", m.requiredLevel >= 1)
        }
        ContentDB.targets.forEach { t ->
            t.minExploit?.let { assertNotNull("${t.id} exploit gate", ContentDB.software(it)) }
        }
    }

    @Test
    fun `story chapters are 1 to 8 without gaps`() {
        val chapters = ContentDB.missions.filter { it.story }.map { it.chapter }.sorted()
        assertEquals((1..8).toList(), chapters)
    }

    @Test
    fun `software and hardware have sane values`() {
        ContentDB.software.forEach {
            assertTrue("${it.id} price>=0", it.price >= 0)
            assertTrue("${it.id} power>0", it.power > 0)
            assertTrue("${it.id} name not blank", it.name.isNotBlank())
            assertTrue("${it.id} desc not blank", it.desc.isNotBlank())
            assertTrue("${it.id} kind", it.kind in setOf("TOOL", "EXPLOIT", "CRACK", "STEALTH", "AV"))
        }
        ContentDB.hardware.forEach {
            assertTrue("${it.id} price>=0", it.price >= 0)
            assertTrue("${it.id} power>0", it.power > 0)
            assertTrue("${it.id} name not blank", it.name.isNotBlank())
            assertTrue("${it.id} desc not blank", it.desc.isNotBlank())
            assertTrue("${it.id} cat", it.category in setOf("CPU", "RAM", "NET", "GPU", "COOL"))
        }
    }

    @Test
    fun `every exploit-gated target is covered by some exploit`() {
        val allServices = ContentDB.software.flatMap { it.worksOn }.toSet()
        ContentDB.targets.forEach { t ->
            t.minExploit?.let { gate ->
                val sw = ContentDB.software(gate)!!
                assertTrue(
                    "${t.id} services ${t.services} not covered by $gate",
                    sw.worksOn.isEmpty() || sw.worksOn.intersect(t.services).isNotEmpty()
                )
                assertTrue(allServices.isNotEmpty())
            }
        }
    }

    @Test
    fun `skill ranks within bounds and achievements exist`() {
        ContentDB.skillTrees.forEach { assertTrue("${it.id} maxRank", it.maxRank in 1..10) }
        ContentDB.achievements.forEach { assertTrue("${it.id} desc", it.desc.isNotBlank()) }
    }
}
