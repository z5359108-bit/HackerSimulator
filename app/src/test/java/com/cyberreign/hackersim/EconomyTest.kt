package com.cyberreign.hackersim

import com.cyberreign.hackersim.data.GameRepository
import com.cyberreign.hackersim.game.Economy
import com.cyberreign.hackersim.game.TraceSystem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class EconomyTest {

    @Before
    fun setup() {
        TestHarness.freshState(credits = 1000)
    }

    @Test
    fun `addCredits accumulates and ignores non-positive`() {
        val p = TestHarness.state()
        Economy.addCredits(p, 100, "TEST")
        Economy.addCredits(p, 0, "TEST")
        Economy.addCredits(p, -5, "TEST")
        assertEquals(1100, p.credits)
        assertEquals(100, p.totalEarned)
    }

    @Test
    fun `deposit withdraw rules`() {
        val p = TestHarness.state()
        assertFalse(Economy.deposit(0))
        assertFalse(Economy.deposit(-10))
        assertFalse(Economy.deposit(2000))
        assertTrue(Economy.deposit(400))
        assertEquals(600, p.credits)
        assertEquals(400, p.bankCredits)
        assertFalse(Economy.withdraw(0))
        assertFalse(Economy.withdraw(5000))
        assertTrue(Economy.withdraw(150))
        assertEquals(750, p.credits)
        assertEquals(250, p.bankCredits)
    }

    @Test
    fun `loan limit and repay`() {
        val p = TestHarness.state()
        assertFalse(Economy.takeLoan(0))
        assertFalse(Economy.takeLoan(-5))
        assertFalse(Economy.takeLoan(Economy.LOAN_LIMIT + 1))
        assertTrue(Economy.takeLoan(1000))
        assertEquals(2000, p.credits)
        assertTrue(p.debt >= 1000)
        assertTrue(Economy.repay(200))
        assertTrue(p.debt < 1050)
        val before = p.debt
        Economy.repay(10_000_000)
        assertEquals(0, p.debt)
        assertTrue(before > 0)
    }

    @Test
    fun `repay with zero debt fails`() {
        assertFalse(Economy.repay(100))
    }

    @Test
    fun `btc buy sell roundtrip updates accounting`() {
        val p = TestHarness.state()
        assertTrue(Economy.buyBtc(500))
        assertTrue(p.btc > 0)
        assertEquals(500, p.credits)
        assertTrue(Economy.sellBtc(p.btc) >= 0)
        assertEquals(0.0, p.btc, 1e-9)
        assertFalse(Economy.buyBtc(-1))
        assertFalse(Economy.buyBtc(10_000_000))
    }

    @Test
    fun `btc partial sell keeps invested basis consistent`() {
        val p = TestHarness.state()
        Economy.buyBtc(1000)
        val half = p.btc / 2
        val gross = Economy.sellBtc(half)
        assertTrue(gross >= 0)
        assertTrue(p.btc >= 0)
        val rest = Economy.sellBtc(p.btc)
        assertTrue(rest >= 0)
        assertEquals(0.0, p.btc, 1e-9)
        assertTrue(GameRepository.meta.optLong("btc_invested", 0) >= 0)
    }

    @Test
    fun `sellBtc with nothing returns zero`() {
        assertEquals(0L, Economy.sellBtc(1.0))
        assertEquals(0L, Economy.sellBtc(-1.0))
    }

    @Test
    fun `interest tick grows debt and bank`() {
        val p = TestHarness.state()
        p.debt = 1000
        p.bankCredits = 1000
        Economy.interestTick()
        assertTrue(p.debt > 1000)
        assertTrue(p.bankCredits > 1000)
    }

    @Test
    fun `heat bounds and labels`() {
        val p = TestHarness.state()
        TraceSystem.addHeat(p, -5)
        assertEquals(1, p.heat)
        repeat(200) { TraceSystem.addHeat(p, 50) }
        assertTrue(p.heat <= 150)
        assertEquals("YAKIN TAKİP", TraceSystem.heatLabel(150))
        assertEquals("TEMİZ", TraceSystem.heatLabel(0))
        assertEquals("ARANAN", TraceSystem.heatLabel(80))
        TraceSystem.reduceHeat(p, 100_000)
        assertEquals(0, p.heat)
    }

    @Test
    fun `raid never below threshold`() {
        val p = TestHarness.state()
        p.heat = 10
        val r = TraceSystem.raidCheck(p)
        assertFalse(r.busted)
    }

    @Test
    fun `survivor flag set on raid from heat 90+`() {
        val p = TestHarness.state()
        var sawBust = false
        repeat(50) {
            p.heat = 100
            val r = TraceSystem.raidCheck(p)
            if (r.busted) {
                sawBust = true
                assertTrue(GameRepository.meta.optBoolean("survivor_flag", false))
            }
        }
        assertTrue(sawBust)
    }
}
