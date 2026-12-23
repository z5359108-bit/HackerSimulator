package com.cyberreign.hackersim.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.cyberreign.hackersim.R
import com.cyberreign.hackersim.data.GameRepository
import com.cyberreign.hackersim.game.MissionEngine

class MissionsFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_missions, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val recycler = view.findViewById<RecyclerView>(R.id.missions_recycler)
        recycler.layoutManager = LinearLayoutManager(requireContext())
        recycler.adapter = makeAdapter()
        view.findViewById<Button>(R.id.btn_abort).setOnClickListener {
            MissionEngine.abort(GameRepository.state)
            refresh(recycler)
        }
        refresh(recycler)
    }

    private fun refresh(recycler: RecyclerView) {
        val hasActive = GameRepository.state.activeMission != null
        view?.findViewById<Button>(R.id.btn_abort)?.visibility =
            if (hasActive) View.VISIBLE else View.GONE
        recycler.adapter = makeAdapter()
    }

    private fun makeAdapter(): MissionAdapter {
        val recycler = view?.findViewById<RecyclerView>(R.id.missions_recycler)
        return MissionAdapter(
            MissionEngine.storyProgress(GameRepository.state) +
                    MissionEngine.availableContracts(GameRepository.state)
        ) { m, action ->
            if (action == "accept") MissionEngine.accept(GameRepository.state, m)
            recycler?.let { r -> refresh(r) }
        }
    }
}
