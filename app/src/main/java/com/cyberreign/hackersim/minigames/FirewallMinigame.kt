package com.cyberreign.hackersim.minigames

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.cyberreign.hackersim.R
import com.cyberreign.hackersim.terminal.TerminalCommands

class FirewallMinigame : BottomSheetDialogFragment() {

    private val handler = Handler(Looper.getMainLooper())
    private val sequence = mutableListOf<Int>()
    private var playerIndex = 0
    private var showing = false
    private lateinit var prompt: TextView
    private val buttons = mutableListOf<TextView>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.dialog_firewall, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        prompt = view.findViewById(R.id.fw_prompt)
        buttons.add(view.findViewById(R.id.fw_b0))
        buttons.add(view.findViewById(R.id.fw_b1))
        buttons.add(view.findViewById(R.id.fw_b2))
        buttons.add(view.findViewById(R.id.fw_b3))

        buttons.forEachIndexed { idx, btn ->
            btn.setOnClickListener {
                if (showing) return@setOnClickListener
                flash(idx)
                if (idx == sequence[playerIndex]) {
                    playerIndex++
                    if (playerIndex >= sequence.size) {
                        if (sequence.size >= 6) {
                            TerminalCommands.postOutput?.invoke(MinigameCoordinator.onFirewallWin())
                            dismiss()
                        } else {
                            sequence.add((0..3).random())
                            playerIndex = 0
                            showSequence()
                        }
                    }
                } else {
                    TerminalCommands.postOutput?.invoke(MinigameCoordinator.onFirewallFail())
                    dismiss()
                }
            }
        }

        sequence.add((0..3).random())
        showSequence()
    }

    private fun showSequence() {
        showing = true
        prompt.text = "Diziyi izle... (uzunluk ${sequence.size})"
        sequence.forEachIndexed { round, idx ->
            handler.postDelayed({ flash(idx) }, round * 700L + 400L)
        }
        handler.postDelayed({
            showing = false
            playerIndex = 0
            prompt.text = "Şimdi tekrarla! (uzunluk ${sequence.size})"
        }, sequence.size * 700L + 500L)
    }

    private fun flash(idx: Int) {
        val btn = buttons.getOrNull(idx) ?: return
        btn.alpha = 0.3f
        handler.postDelayed({ btn.alpha = 1f }, 250)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        handler.removeCallbacksAndMessages(null)
    }

    companion object {
        const val TAG = "FirewallMinigame"
    }
}
