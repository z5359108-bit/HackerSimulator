package com.cyberreign.hackersim.game

import com.cyberreign.hackersim.data.GameRepository
import com.cyberreign.hackersim.data.PlayerState
import com.cyberreign.hackersim.util.EventLog
import com.cyberreign.hackersim.util.Fmt
import kotlin.random.Random

object Economy {

    private val rng = Random(System.nanoTime())
    private val priceHistory = ArrayDeque<Double>()

    var btcPrice: Double = 42000.0
        private set

    const val LOAN_LIMIT = 20000L
    const val LOAN_RATE = 0.05

    init {
        repeat(40) { pushPrice(42000.0) }
    }

    private fun pushPrice(p: Double) {
        priceHistory.addLast(p)
        if (priceHistory.size > 60) priceHistory.removeFirst()
    }

    fun history(): List<Double> = priceHistory.toList()

    fun tickPrice() {
        val drift = rng.nextDouble(-0.04, 0.045)
        val shock = if (rng.nextDouble() < 0.06) rng.nextDouble(-0.12, 0.14) else 0.0
        btcPrice = (btcPrice * (1.0 + drift + shock)).coerceIn(8000.0, 250000.0)
        pushPrice(btcPrice)
    }

    fun buyBtc(amountCredits: Long): Boolean {
        val p = GameRepository.state
        if (amountCredits <= 0 || p.credits < amountCredits) return false
        p.credits -= amountCredits
        p.btc += amountCredits / btcPrice
        GameRepository.meta.put(
            "btc_invested",
            GameRepository.meta.optLong("btc_invested", 0) + amountCredits
        )
        EventLog.add("BTC", "${Fmt.credits(amountCredits)} karşılığı ${Fmt.btc(p.btc)} alındı")
        return true
    }

    fun sellBtc(amountBtc: Double): Long {
        val p = GameRepository.state
        val sell = amountBtc.coerceAtMost(p.btc)
        if (sell <= 0.0) return 0
        val gross = (sell * btcPrice).toLong()
        val invested = GameRepository.meta.optLong("btc_invested", 0)
        val basis = if (p.btc <= 0.0) invested else (invested * (sell / p.btc)).toLong()
        val profit = (gross - basis).coerceAtLeast(0L)
        if (profit > 0) {
            GameRepository.meta.put(
                "btc_profit",
                GameRepository.meta.optLong("btc_profit", 0) + profit
            )
        }
        GameRepository.meta.put(
            "btc_invested",
            (invested - basis).coerceAtLeast(0L)
        )
        p.btc -= sell
        p.credits += gross
        p.totalEarned += gross
        EventLog.add("BTC", "${Fmt.btc(sell)} satıldı: ${Fmt.credits(gross)}")
        return gross
    }

    fun takeLoan(amount: Long): Boolean {
        val p = GameRepository.state
        if (amount <= 0 || p.debt + amount > LOAN_LIMIT) return false
        p.debt += (amount * (1.0 + LOAN_RATE)).toLong()
        p.credits += amount
        EventLog.add("BANKA", "Kredi alındı: ${Fmt.credits(amount)} (faiz %5)")
        return true
    }

    fun repay(amount: Long): Boolean {
        val p = GameRepository.state
        val pay = amount.coerceAtMost(p.debt).coerceAtMost(p.bankCredits + p.credits)
        if (pay <= 0) return false
        val fromBank = pay.coerceAtMost(p.bankCredits)
        p.bankCredits -= fromBank
        p.credits -= (pay - fromBank)
        p.debt -= pay
        EventLog.add("BANKA", "Ödeme yapıldı: ${Fmt.credits(pay)}")
        return true
    }

    fun deposit(amount: Long): Boolean {
        val p = GameRepository.state
        if (amount <= 0 || p.credits < amount) return false
        p.credits -= amount
        p.bankCredits += amount
        return true
    }

    fun withdraw(amount: Long): Boolean {
        val p = GameRepository.state
        if (amount <= 0 || p.bankCredits < amount) return false
        p.bankCredits -= amount
        p.credits += amount
        return true
    }

    fun interestTick() {
        val p = GameRepository.state
        if (p.debt > 0) {
            val interest = (p.debt * 0.01).toLong()
            p.debt += interest
            if (interest > 0) EventLog.add("BANKA", "Borç faizi: ${Fmt.credits(interest)}")
        }
        if (p.bankCredits > 0) {
            val gain = (p.bankCredits * 0.005).toLong()
            p.bankCredits += gain
        }
    }

    fun addCredits(p: PlayerState, amount: Long, tag: String) {
        if (amount <= 0) return
        p.credits += amount
        p.totalEarned += amount
        EventLog.add(tag, Fmt.credits(amount))
    }
}
