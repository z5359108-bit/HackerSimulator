package com.cyberreign.hackersim.ui

import android.widget.Button
import android.widget.TextView
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.cyberreign.hackersim.R
import com.cyberreign.hackersim.data.ContentDB
import com.cyberreign.hackersim.data.GameRepository
import com.cyberreign.hackersim.data.SkillNode
import com.cyberreign.hackersim.game.AchievementEngine
import com.cyberreign.hackersim.game.SkillTree

class SkillsFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_skills, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val recycler = view.findViewById<RecyclerView>(R.id.skills_recycler)
        recycler.layoutManager = LinearLayoutManager(requireContext())
        recycler.adapter = makeAdapter()
    }

    private fun makeAdapter(): SkillAdapter {
        val recycler = view?.findViewById<RecyclerView>(R.id.skills_recycler)
        return SkillAdapter(ContentDB.skillTrees) { node ->
            val ok = SkillTree.upgrade(GameRepository.state, node.id)
            if (ok) {
                AchievementEngine.checkAll(GameRepository.state)
                GameRepository.notifyChanged()
            }
            recycler?.adapter = makeAdapter()
        }
    }
}

class SkillAdapter(
    private val nodes: List<SkillNode>,
    private val onUpgrade: (SkillNode) -> Unit
) : RecyclerView.Adapter<SkillAdapter.VH>() {

    class VH(v: View) : RecyclerView.ViewHolder(v) {
        val tree: TextView = v.findViewById(R.id.skill_tree)
        val name: TextView = v.findViewById(R.id.skill_name)
        val desc: TextView = v.findViewById(R.id.skill_desc)
        val rank: TextView = v.findViewById(R.id.skill_rank)
        val btn: Button = v.findViewById(R.id.btn_skill_up)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH =
        VH(LayoutInflater.from(parent.context).inflate(R.layout.item_skill, parent, false))

    override fun getItemCount(): Int = nodes.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        val n = nodes[position]
        val p = GameRepository.state
        val r = SkillTree.rank(p, n.id)
        holder.tree.text = n.tree
        holder.name.text = n.name
        holder.desc.text = n.desc
        holder.rank.text = "${r}/${n.maxRank}"
        holder.btn.isEnabled = SkillTree.canUpgrade(p, n.id)
        holder.btn.setOnClickListener { onUpgrade(n) }
    }
}
