package com.cyberreign.hackersim.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.cyberreign.hackersim.R
import com.cyberreign.hackersim.data.GameRepository
import com.cyberreign.hackersim.data.TargetDef
import com.cyberreign.hackersim.game.HackerEngine
import com.cyberreign.hackersim.util.Fmt

class TargetAdapter(
    private val items: List<TargetDef>,
    private val onAction: (TargetDef, String) -> Unit
) : RecyclerView.Adapter<TargetAdapter.VH>() {

    class VH(v: View) : RecyclerView.ViewHolder(v) {
        val name: TextView = v.findViewById(R.id.target_name)
        val meta: TextView = v.findViewById(R.id.target_meta)
        val services: TextView = v.findViewById(R.id.target_services)
        val chance: TextView = v.findViewById(R.id.target_chance)
        val intel: TextView = v.findViewById(R.id.target_intel)
        val btnProbe: Button = v.findViewById(R.id.btn_probe)
        val btnHack: Button = v.findViewById(R.id.btn_hack)
        val btnConnect: Button = v.findViewById(R.id.btn_connect)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH =
        VH(LayoutInflater.from(parent.context).inflate(R.layout.item_target, parent, false))

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        val t = items[position]
        val p = GameRepository.state
        val breached = p.breached.contains(t.id)
        holder.name.text = "${t.name}${if (breached) " ✓" else ""}"
        holder.meta.text = "${t.ip} | guv ${t.security}/10 | ganimet ${Fmt.credits(t.lootMin)}-${Fmt.credits(t.lootMax)}${if (t.encrypted) " | ŞİFRELİ" else ""}"
        holder.services.text = "portlar: ${t.services.joinToString("  ") { svc ->
            when (svc) {
                "ssh" -> "22/ssh"; "http" -> "80/http"; "db" -> "3306/db"
                "rdp" -> "3389/rdp"; "voip" -> "5060/voip"; "scada" -> "20000/scada"
                else -> "1900/iot"
            }
        }}"
        val intelPct = HackerEngine.intel(p, t.id)
        holder.intel.text = "intel %$intelPct"
        holder.intel.setBackgroundResource(
            if (intelPct >= 60) R.drawable.bg_chip_green else R.drawable.bg_chip_amber
        )
        holder.chance.text = Fmt.pct(HackerEngine.successChance(p, t))
        holder.btnProbe.setOnClickListener { onAction(t, "probe") }
        holder.btnHack.setOnClickListener { onAction(t, "hack") }
        holder.btnConnect.setOnClickListener { onAction(t, "connect") }
    }
}
