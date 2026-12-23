package com.cyberreign.hackersim.game

import android.os.Handler
import android.os.Looper
import com.cyberreign.hackersim.data.GameRepository
import com.cyberreign.hackersim.data.PlayerState
import com.cyberreign.hackersim.util.EventLog
import kotlin.random.Random

object TickEngine {

    private val rng = Random(System.nanoTime())
    private val handler = Handler(Looper.getMainLooper())
    private val listeners = mutableListOf<(PlayerState) -> Unit>()

    private const val INTERVAL_MS = 1500L
    private const val TICKS_PER_DAY = 40

    private var running = false

    fun subscribe(l: (PlayerState) -> Unit) { listeners.add(l) }
    fun unsubscribe(l: (PlayerState) -> Unit) { listeners.remove(l) }

    fun start() {
        if (running) return
        running = true
        handler.postDelayed(loop, INTERVAL_MS)
    }

    fun stop() {
        running = false
        handler.removeCallbacks(loop)
    }

    private val loop = object : Runnable {
        override fun run() {
            if (!running) return
            tick()
            handler.postDelayed(this, INTERVAL_MS)
        }
    }

    fun tick() {
        val p = GameRepository.state
        p.ticks++
        val wasDay = p.ticks % TICKS_PER_DAY == 0L
        if (wasDay) p.daysSurvived++

        Economy.tickPrice()
        if (wasDay) Economy.interestTick()

        val decay = if (p.ownedSoftware.contains("sw_av")) 4 else 2
        TraceSystem.reduceHeat(p, decay)

        HackerEngine.tickSession(p).forEach { EventLog.add("OTURUM", it) }

        if (p.botnet.isNotEmpty()) {
            val income = HackerEngine.botnetIncomePerTick(p)
            if (income > 0) Economy.addCredits(p, income, "BOTNET")
            if (wasDay) TraceSystem.addHeat(p, p.botnet.size)
        }

        randomEvent(p)

        GameRepository.persist()
        GameRepository.notifyChanged()
        listeners.forEach { it(p) }
    }

    private fun randomEvent(p: PlayerState) {
        val roll = rng.nextDouble()
        when {
            roll < 0.02 -> {
                val income = (200..1200).random(rng).toLong()
                Economy.addCredits(p, income, "OLAY")
                EventLog.add("OLAY", "Darknet'te eski bir işinin kârı geri döndü")
            }
            roll < 0.035 -> {
                TraceSystem.addHeat(p, 8)
                EventLog.add("OLAY", "Bir eski ortak polise bilgi sızdırdı olabilir...")
            }
            roll < 0.05 -> {
                EventLog.add("OLAY", "Piyasada korku: BTC fiyatı dalgalanıyor")
                Economy.tickPrice()
            }
            roll < 0.06 -> {
                val grant = (50..300).random(rng).toLong()
                p.skillPoints += 1
                EventLog.add("OLAY", "Anonim bir mentor sana kitap gönderdi (+1 yetenek puanı)")
            }
        }
        if (p.heat >= 60 && rng.nextDouble() < 0.08) {
            val r = TraceSystem.raidCheck(p)
            if (r.busted) EventLog.add("BASKIN", r.message)
        }
    }
}
