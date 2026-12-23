package com.cyberreign.hackersim.ui

import android.os.Bundle
import android.view.KeyEvent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.cyberreign.hackersim.R
import com.cyberreign.hackersim.terminal.TerminalCommands
import com.cyberreign.hackersim.terminal.TerminalParser
import com.cyberreign.hackersim.util.EventLog

class TerminalFragment : Fragment() {

    private lateinit var adapter: LogAdapter
    private val lines = mutableListOf<String>()
    private var historyIndex = -1

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_terminal, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val recycler = view.findViewById<RecyclerView>(R.id.terminal_output)
        adapter = LogAdapter(lines)
        recycler.layoutManager = LinearLayoutManager(requireContext()).apply {
            stackFromEnd = true
        }
        recycler.adapter = adapter

        if (lines.isEmpty()) {
            appendLines(TerminalParser.banner())
        }

        val input = view.findViewById<EditText>(R.id.terminal_input)
        input.setOnEditorActionListener { _, actionId, event ->
            if (actionId == EditorInfo.IME_ACTION_SEND ||
                (event != null && event.keyCode == KeyEvent.KEYCODE_ENTER && event.action == KeyEvent.ACTION_DOWN)
            ) {
                submit(input)
                true
            } else false
        }
        input.setOnKeyListener { _, keyCode, event ->
            if (event.action == KeyEvent.ACTION_DOWN && keyCode == KeyEvent.KEYCODE_DPAD_UP) {
                if (TerminalParser.history.isNotEmpty()) {
                    historyIndex = when {
                        historyIndex < 0 -> TerminalParser.history.size - 1
                        historyIndex > 0 -> historyIndex - 1
                        else -> historyIndex
                    }
                    input.setText(TerminalParser.history.toList()[historyIndex])
                }
                true
            } else if (event.action == KeyEvent.ACTION_DOWN && keyCode == KeyEvent.KEYCODE_DPAD_DOWN) {
                if (historyIndex >= 0 && historyIndex < TerminalParser.history.size - 1) {
                    historyIndex++
                    input.setText(TerminalParser.history.toList()[historyIndex])
                } else {
                    historyIndex = -1
                    input.setText("")
                }
                true
            } else false
        }

        view.findViewById<TextView>(R.id.terminal_send).setOnClickListener { submit(input) }

        TerminalCommands.postOutput = { out -> appendLines(out) }
        TerminalCommands.requestMinigame = { type, _ ->
            com.cyberreign.hackersim.minigames.MinigameCoordinator.mode =
                com.cyberreign.hackersim.minigames.MinigameCoordinator.MODE_STANDALONE
            when (type) {
                "brute" -> com.cyberreign.hackersim.minigames.BruteForceMinigame()
                    .show(parentFragmentManager, com.cyberreign.hackersim.minigames.BruteForceMinigame.TAG)
                "firewall" -> com.cyberreign.hackersim.minigames.FirewallMinigame()
                    .show(parentFragmentManager, com.cyberreign.hackersim.minigames.FirewallMinigame.TAG)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        TerminalCommands.postOutput = null
        TerminalCommands.requestMinigame = null
    }

    private fun submit(input: EditText) {
        val text = input.text.toString()
        input.setText("")
        if (text.isBlank()) return
        TerminalParser.pushHistory(text)
        historyIndex = -1
        appendLines(listOf("root@ops:~# $text"))
        val out = TerminalCommands.execute(text)
        if (out.isNotEmpty()) appendLines(out)
    }

    private fun appendLines(newLines: List<String>) {
        if (newLines.singleOrNull() == "__CLEAR__") {
            lines.clear()
            adapter.notifyDataSetChanged()
            return
        }
        lines.addAll(newLines)
        while (lines.size > 300) lines.removeAt(0)
        adapter.notifyDataSetChanged()
        view?.findViewById<RecyclerView>(R.id.terminal_output)?.scrollToPosition(lines.size - 1)
    }
}
