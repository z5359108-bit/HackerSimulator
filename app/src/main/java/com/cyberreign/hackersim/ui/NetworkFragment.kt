package com.cyberreign.hackersim.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.cyberreign.hackersim.MainActivity
import com.cyberreign.hackersim.R
import com.cyberreign.hackersim.data.ContentDB
import com.cyberreign.hackersim.data.GameRepository
import com.cyberreign.hackersim.game.Device
import com.cyberreign.hackersim.terminal.TerminalCommands

class NetworkFragment : Fragment() {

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
        recycler.adapter = TargetAdapter(ContentDB.targets) { target, action ->
            val out = when (action) {
                "probe" -> TerminalCommands.execute("probe ${target.id}")
                "hack" -> TerminalCommands.execute("hack ${target.id}")
                else -> emptyList()
            }
            TerminalCommands.postOutput?.invoke(out)
            (activity as? MainActivity)?.openSection("terminal")
        }
    }
}
