package com.cyberreign.hackersim.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.cyberreign.hackersim.R
import com.cyberreign.hackersim.data.ContentDB
import com.cyberreign.hackersim.data.GameRepository

class AchievementsFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_achievements, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val p = GameRepository.state
        view.findViewById<TextView>(R.id.ach_count).text =
            "${p.achievements.size}/${ContentDB.achievements.size} başarım açıldı"
        val recycler = view.findViewById<RecyclerView>(R.id.ach_recycler)
        recycler.layoutManager = LinearLayoutManager(requireContext())
        recycler.adapter = AchievementAdapter(ContentDB.achievements)
    }
}

class AchievementAdapter(
    private val items: List<com.cyberreign.hackersim.data.AchievementDef>
) : RecyclerView.Adapter<AchievementAdapter.VH>() {

    class VH(v: View) : RecyclerView.ViewHolder(v) {
        val name: TextView = v.findViewById(R.id.ach_name)
        val desc: TextView = v.findViewById(R.id.ach_desc)
        val status: TextView = v.findViewById(R.id.ach_status)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH =
        VH(LayoutInflater.from(parent.context).inflate(R.layout.item_achievement, parent, false))

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        val a = items[position]
        val got = GameRepository.state.achievements.contains(a.id)
        holder.name.text = if (got || !a.secret) a.name else "???"
        holder.desc.text = a.desc
        holder.status.text = if (got) "✓" else "—"
    }
}
