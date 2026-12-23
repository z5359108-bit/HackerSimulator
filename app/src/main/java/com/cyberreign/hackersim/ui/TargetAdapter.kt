package com.cyberreign.hackersim.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.cyberreign.hackersim.R
import com.cyberreign.hackersim.data.ContentDB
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
        val host: TextView = v.findViewById(R.id.target_host)
        val services: TextView = v.findViewById(R.id.target_services)
        val chance: TextView = v.findViewById(R.id.target_chance)
        val intel: TextView = v.findViewById(R.id.target_intel)
        val sec: TextView = v.findViewById(R.id.target_sec)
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
        val inBotnet = p.botnet.contains(t.id)

        holder.name.text = buildString {
            append(t.name)
            if (breached) append("  ✓")
        }
        holder.host.text = t.host

        val intelPct = HackerEngine.intel(p, t.id)
        holder.intel.text = "İNTEL %$intelPct"
        holder.intel.setBackgroundResource(
            when {
                intelPct >= 60 -> R.drawable.bg_chip_green
                intelPct > 0 -> R.drawable.bg_chip_amber
                else -> R.drawable.bg_chip_dim
            }
        )
        holder.intel.setTextColor(
            ContextCompat.getColor(
                holder.intel.context,
                when {
                    intelPct >= 60 -> R.color.neon_green
                    intelPct > 0 -> R.color.neon_amber
                    else -> R.color.text_dim
                }
            )
        )

        holder.sec.text = "GÜV ${t.security}/10"

        holder.services.text = when {
            intelPct <= 0 -> "keşif yapılmadı — önce TARA"
            else -> t.services.joinToString("   ") { svc ->
                when (svc) {
                    "ssh" -> "22/ssh"; "http" -> "80/http"; "db" -> "3306/db"
                    "rdp" -> "3389/rdp"; "voip" -> "5060/voip"; "scada" -> "20000/scada"
                    else -> "1900/iot"
                }
            }
        }

        val lootText = if (intelPct >= 60)
            "ganimet ${Fmt.credits(t.lootMin)}–${Fmt.credits(t.lootMax)}"
        else "ganimet ?"
        val flags = buildList {
            if (t.encrypted) add("ŞİFRELİ DB")
            if (inBotnet) add("BOTNET'TE")
        }
        holder.meta.text = listOf(lootText, *flags.toTypedArray()).joinToString("  |  ")

        holder.chance.text = Fmt.pct(HackerEngine.successChance(p, t))
        holder.chance.setBackgroundResource(
            if (HackerEngine.successChance(p, t) >= 0.5) R.drawable.bg_chip_green else R.drawable.bg_chip_amber
        )

        holder.btnProbe.setOnClickListener { onAction(t, "probe") }
        holder.btnHack.setOnClickListener { onAction(t, "hack") }
        holder.btnConnect.setOnClickListener { onAction(t, "connect") }
        val connectEnabled = !breached || HackerEngine.session == null
        holder.btnConnect.isEnabled = connectEnabled
        holder.btnConnect.alpha = if (connectEnabled) 1f else 0.45f
    }
}
