package com.cyberreign.hackersim.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.cyberreign.hackersim.R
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
        holder.title.text = "${if (m.story) "Bölüm ${m.chapter}: " else ""}${m.title}"
        holder.desc.text = m.desc
        holder.meta.text = "ödül: ${Fmt.credits(m.reward)} | xp: ${m.xp}"
        holder.state.text = state
        val done = state == "TAMAMLANDI"
        holder.state.setBackgroundResource(
            if (done) R.drawable.bg_chip_amber else R.drawable.bg_chip_green
        )
        holder.state.setTextColor(
            androidx.core.content.ContextCompat.getColor(
                holder.state.context, if (done) R.color.neon_amber else R.color.neon_green
            )
        )
        holder.btn.isEnabled = state == "AÇIK" && p.activeMission == null
        holder.btn.setOnClickListener { onAction(m, "accept") }
    }
}
