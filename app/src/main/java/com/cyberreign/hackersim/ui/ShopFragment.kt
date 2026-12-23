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
import com.cyberreign.hackersim.game.AchievementEngine

class ShopFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_shop, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val recycler = view.findViewById<RecyclerView>(R.id.shop_recycler)
        recycler.layoutManager = LinearLayoutManager(requireContext())
        recycler.adapter = makeAdapter()
    }

    private fun makeAdapter(): ShopAdapter {
        val recycler = view?.findViewById<RecyclerView>(R.id.shop_recycler)
        val p = GameRepository.state
        val items: List<ShopRow> = ContentDB.hardware.map {
            ShopRow(it.id, it.name, "${it.category} · güç ${it.power}", it.price,
                p.ownedHardware.contains(it.id), true)
        } + ContentDB.software.map {
            ShopRow(it.id, it.name, "${it.kind} · güç ${it.power}", it.price,
                p.ownedSoftware.contains(it.id), false)
        }
        return ShopAdapter(items) { row ->
            val state = GameRepository.state
            val item = if (row.isHardware) ContentDB.hardware(row.id) else ContentDB.software(row.id)
            if (item != null && state.credits >= row.price && !row.owned) {
                state.credits -= row.price
                if (row.isHardware) state.ownedHardware.add(row.id) else state.ownedSoftware.add(row.id)
                com.cyberreign.hackersim.util.EventLog.add(
                    "SHOP",
                    "${row.name} alındı: -${com.cyberreign.hackersim.util.Fmt.credits(row.price)}"
                )
                AchievementEngine.checkAll(state)
                GameRepository.notifyChanged()
            }
            recycler?.adapter = makeAdapter()
        }
    }
}

data class ShopRow(
    val id: String, val name: String, val meta: String,
    val price: Long, val owned: Boolean, val isHardware: Boolean
)
