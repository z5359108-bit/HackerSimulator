package com.cyberreign.hackersim.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.cyberreign.hackersim.MainActivity
import com.cyberreign.hackersim.R
import com.cyberreign.hackersim.data.ContentDB
import com.cyberreign.hackersim.data.GameRepository
import com.cyberreign.hackersim.game.Device
import com.cyberreign.hackersim.game.Economy
import com.cyberreign.hackersim.game.HackerEngine
import com.cyberreign.hackersim.game.MissionEngine
import com.cyberreign.hackersim.game.SkillTree
import com.cyberreign.hackersim.game.TickEngine
import com.cyberreign.hackersim.game.TraceSystem
import com.cyberreign.hackersim.util.EventLog
import com.cyberreign.hackersim.util.Fmt

class DashboardFragment : Fragment() {

    private val listener = { _: Any -> refresh() }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_dashboard, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        view.findViewById<Button>(R.id.btn_shop).setOnClickListener {
            (activity as? MainActivity)?.openSection("shop")
        }
        view.findViewById<Button>(R.id.btn_skills).setOnClickListener {
            (activity as? MainActivity)?.openSection("skills")
        }
        view.findViewById<Button>(R.id.btn_achievements).setOnClickListener {
            (activity as? MainActivity)?.openSection("achievements")
        }
        view.findViewById<Button>(R.id.btn_settings).setOnClickListener {
            (activity as? MainActivity)?.openSection("settings")
        }
        view.findViewById<Button>(R.id.btn_terminal).setOnClickListener {
            (activity as? MainActivity)?.openSection("terminal")
        }

        TickEngine.subscribe(listener)
        refresh()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        TickEngine.unsubscribe(listener)
    }

    private fun refresh() {
        val view = view ?: return
        val p = GameRepository.state

        view.findViewById<TextView>(R.id.dash_level).text = "${p.level}"
        view.findViewById<TextView>(R.id.dash_xp).text =
            "${p.xp}/${100L * p.level * p.level}"
        view.findViewById<TextView>(R.id.dash_xp_sub).text =
            "yetenek puanı: ${p.skillPoints}"
        view.findViewById<TextView>(R.id.dash_heat).text =
            "HEAT: ${p.heat}/100 [${TraceSystem.heatLabel(p.heat)}]"
        view.findViewById<TextView>(R.id.dash_heat).setTextColor(
            androidx.core.content.ContextCompat.getColor(
                view.context,
                when {
                    p.heat >= 70 -> R.color.neon_red
                    p.heat >= 45 -> R.color.neon_amber
                    else -> R.color.neon_amber
                }
            )
        )
        view.findViewById<TextView>(R.id.dash_power).text =
            "${Device.hackPower(p)} / ${Device.stealthScore(p)}"
        view.findViewById<TextView>(R.id.dash_stats).text =
            "Sızma: ${p.hacksSucceeded}/${p.hacksAttempted} | Gün: ${p.daysSurvived} | Toplam: ${Fmt.credits(p.totalEarned)}"
        view.findViewById<TextView>(R.id.dash_btc).text =
            "₿ ${Fmt.btc(p.btc)}"
        view.findViewById<TextView>(R.id.dash_btc_sub).text =
            "≈ ${Fmt.price(Economy.btcPrice)}"

        view.findViewById<ProgressBar>(R.id.dash_heat_bar)?.progress = p.heat
        view.findViewById<View>(R.id.dash_hint_card)?.visibility =
            if (p.hacksAttempted == 0) View.VISIBLE else View.GONE

        val active = p.activeMission?.let { ContentDB.mission(it) }
        val missionText = if (active != null) {
            "AKTİF: ${active.title}\n${active.desc}"
        } else {
            val story = MissionEngine.currentStory(p)
            if (story != null) "Yeni hikâye bölümü: ${story.title}\nGörevler sekmesinden kabul et."
            else "Aktif görev yok."
        }
        view.findViewById<TextView>(R.id.dash_mission).text = missionText

        val botnetCard = view.findViewById<TextView>(R.id.dash_botnet)
        if (p.botnet.isEmpty()) {
            botnetCard.text = "Zombi ağın yok. BotnetKit al, hedefleri ele geçir ve 'botnet recruit' ile pasif gelir kur."
        } else {
            botnetCard.text = "Zombi: ${p.botnet.size} | tick başına: ${Fmt.credits(HackerEngine.botnetIncomePerTick(p))}"
        }

        val session = HackerEngine.session
        if (session != null) {
            botnetCard.append("\n\n!! AKTİF OTURUM: iz ${session.trace}/100 — Ağ sekmesinden takip et.")
        }

        val recent = EventLog.all().takeLast(3).joinToString("\n") { it.render() }
        view.findViewById<TextView>(R.id.dash_recent).text =
            if (recent.isBlank()) "Henüz olay yok." else recent
    }
}
