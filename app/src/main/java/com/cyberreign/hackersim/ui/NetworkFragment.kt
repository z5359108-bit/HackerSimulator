package com.cyberreign.hackersim.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.cyberreign.hackersim.R
import com.cyberreign.hackersim.data.ContentDB
import com.cyberreign.hackersim.data.GameRepository
import com.cyberreign.hackersim.game.Device
import com.cyberreign.hackersim.game.HackerEngine
import com.cyberreign.hackersim.game.TickEngine
import com.cyberreign.hackersim.minigames.BruteForceMinigame
import com.cyberreign.hackersim.minigames.FirewallMinigame
import com.cyberreign.hackersim.minigames.MinigameCoordinator
import com.cyberreign.hackersim.terminal.TerminalCommands
import com.cyberreign.hackersim.util.EventLog
import com.cyberreign.hackersim.util.Fmt

class NetworkFragment : Fragment() {

    private val listener = { _: Any -> refreshSession() }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_network, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val p = GameRepository.state
        view.findViewById<TextView>(R.id.net_power).text =
            "Hack Gücü: ${Device.hackPower(p)} | Gizlilik: ${Device.stealthScore(p)}"

        val recycler = view.findViewById<RecyclerView>(R.id.net_recycler)
        recycler.layoutManager = LinearLayoutManager(requireContext())
        recycler.adapter = TargetAdapter(ContentDB.targets) { t, a -> runAction(t, a) }

        view.findViewById<Button>(R.id.btn_exploit).setOnClickListener {
            val s = HackerEngine.session
            val t = s?.let { ContentDB.target(it.targetId) }
            if (s != null && !s.rooted && !s.fwBypassed && t != null && t.security >= 5) {
                MinigameCoordinator.mode = MinigameCoordinator.MODE_SESSION_FW
                FirewallMinigame().show(parentFragmentManager, FirewallMinigame.TAG)
            } else {
                runSessionCmd("exploit")
            }
        }
        view.findViewById<Button>(R.id.btn_escalate).setOnClickListener {
            val s = HackerEngine.session
            val t = s?.let { ContentDB.target(it.targetId) }
            val ps = GameRepository.state
            val hasCracker = ps.ownedSoftware.contains("sw_cracker") ||
                    ps.ownedSoftware.contains("sw_cracker_rainbow")
            if (s != null && !s.rooted && !s.hashCracked && t?.encrypted == true &&
                t.security >= 5 && hasCracker
            ) {
                MinigameCoordinator.mode = MinigameCoordinator.MODE_SESSION_CRACK
                BruteForceMinigame().show(parentFragmentManager, BruteForceMinigame.TAG)
            } else {
                runSessionCmd("escalate")
            }
        }
        view.findViewById<Button>(R.id.btn_loot).setOnClickListener { runSessionCmd("loot") }
        view.findViewById<Button>(R.id.btn_clean).setOnClickListener { runSessionCmd("clean") }
        view.findViewById<Button>(R.id.btn_disconnect).setOnClickListener { runSessionCmd("disconnect") }

        TickEngine.subscribe(listener)
        refreshSession()
    }

    private fun runAction(target: com.cyberreign.hackersim.data.TargetDef, action: String) {
        val cmd = when (action) {
            "probe" -> "probe ${target.id}"
            "hack" -> "hack ${target.id}"
            "connect" -> "connect ${target.id}"
            else -> null
        } ?: return
        val out = TerminalCommands.execute(cmd)
        TerminalCommands.postOutput?.invoke(out)
        EventLog.add("AĞ", out.firstOrNull()?.removePrefix(">> ") ?: action)
        refreshSession()
        view?.findViewById<RecyclerView>(R.id.net_recycler)?.let {
            it.adapter = TargetAdapter(ContentDB.targets) { t, a -> runAction(t, a) }
        }
    }

    private fun runSessionCmd(cmd: String) {
        val out = TerminalCommands.execute(cmd)
        TerminalCommands.postOutput?.invoke(out)
        EventLog.add("OTURUM", out.firstOrNull()?.removePrefix(">> ") ?: cmd)
        refreshSession()
        view?.findViewById<RecyclerView>(R.id.net_recycler)?.let {
            it.adapter = TargetAdapter(ContentDB.targets) { t, a -> runAction(t, a) }
        }
    }

    private fun refreshSession() {
        val view = view ?: return
        val panel = view.findViewById<View>(R.id.net_session) ?: return
        val s = HackerEngine.session
        if (s == null) {
            panel.visibility = View.GONE
            return
        }
        panel.visibility = View.VISIBLE
        val t = ContentDB.target(s.targetId)

        view.findViewById<TextView>(R.id.session_title).text = "OTURUM: ${t?.name ?: s.targetId}"
        val stage = view.findViewById<TextView>(R.id.session_stage)
        val stageText = when {
            s.rooted -> "KÖK"
            s.stage == "ERİŞİM" -> "ERİŞİM"
            else -> "İÇERİDE"
        }
        stage.text = stageText
        val (bg, fg) = when (stageText) {
            "KÖK" -> R.drawable.bg_chip_green to R.color.neon_green
            "ERİŞİM" -> R.drawable.bg_chip_cyan to R.color.neon_cyan
            else -> R.drawable.bg_chip_amber to R.color.neon_amber
        }
        stage.setBackgroundResource(bg)
        stage.setTextColor(ContextCompat.getColor(requireContext(), fg))

        view.findViewById<ProgressBar>(R.id.session_trace_bar).progress = s.trace
        view.findViewById<TextView>(R.id.session_info).text =
            "iz ${s.trace}/100  |  ganimet: ${Fmt.credits(s.looted)} alındı, " +
                    "${Fmt.credits(s.lootLeft)} kaldı" +
                    if (t?.encrypted == true && !s.rooted) "  |  DB şifreli" else ""

        view.findViewById<Button>(R.id.btn_exploit).isEnabled = !s.rooted
        view.findViewById<Button>(R.id.btn_escalate).isEnabled =
            !s.rooted && t?.encrypted == true
        view.findViewById<Button>(R.id.btn_loot).isEnabled = s.rooted && s.lootLeft > 0
    }

    override fun onDestroyView() {
        super.onDestroyView()
        TickEngine.unsubscribe(listener)
    }
}
