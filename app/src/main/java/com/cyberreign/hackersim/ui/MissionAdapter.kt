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
import com.cyberreign.hackersim.data.MissionDef
import com.cyberreign.hackersim.game.MissionEngine
import com.cyberreign.hackersim.util.Fmt

class MissionAdapter(
    private val items: List<MissionDef>,
    private val onAction: (MissionDef, String) -> Unit
) : RecyclerView.Adapter<MissionAdapter.VH>() {

    class VH(v: View) : RecyclerView.ViewHolder(v) {
        val title: TextView = v.findViewById(R.id.mission_title)
        val brief: TextView = v.findViewById(R.id.mission_brief)
        val desc: TextView = v.findViewById(R.id.mission_desc)
        val meta: TextView = v.findViewById(R.id.mission_meta)
        val state: TextView = v.findViewById(R.id.mission_state)
        val btn: Button = v.findViewById(R.id.btn_accept)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH =
        VH(LayoutInflater.from(parent.context).inflate(R.layout.item_mission, parent, false))

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        val m = items[position]
        val p = GameRepository.state
        val state = MissionEngine.missionState(p, m)
        val ctx = holder.itemView.context

        holder.title.text = "${if (m.story) "Bölüm ${m.chapter}: " else ""}${m.title}"
        holder.brief.text = buildString {
            append("TÜR: ${m.kind}")
            val target = m.targetId?.let { ContentDB.target(it) }
            if (target != null) append("  |  HEDEF: ${target.name}")
            append("  |  ${m.id.uppercase()}")
        }
        holder.desc.text = m.desc
        holder.meta.text = "ödül: ${Fmt.credits(m.reward)}  |  xp: ${m.xp}"

        holder.state.text = state
        val (chipBg, chipFg) = when (state) {
            "AÇIK" -> R.drawable.bg_chip_green to R.color.neon_green
            "AKTİF" -> R.drawable.bg_chip_cyan to R.color.neon_cyan
            "TAMAM" -> R.drawable.bg_chip_amber to R.color.neon_amber
            else -> R.drawable.bg_chip_dim to R.color.text_dim
        }
        holder.state.setBackgroundResource(chipBg)
        holder.state.setTextColor(ContextCompat.getColor(ctx, chipFg))

        val canAccept = state == "AÇIK" && p.activeMission == null
        holder.btn.isEnabled = canAccept
        holder.btn.text = when {
            canAccept -> "KABUL ET"
            state == "AKTİF" -> "GÖREVDE"
            state == "TAMAM" -> "TAMAMLANDI"
            state.startsWith("SEVİYE") -> state
            else -> "KİLİTLİ"
        }
        holder.btn.alpha = if (canAccept) 1f else 0.45f
        holder.btn.setOnClickListener { if (canAccept) onAction(m, "accept") }
    }
}
