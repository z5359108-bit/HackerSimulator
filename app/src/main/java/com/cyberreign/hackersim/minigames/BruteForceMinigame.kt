package com.cyberreign.hackersim.minigames

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.cyberreign.hackersim.R
import com.cyberreign.hackersim.terminal.TerminalCommands
import kotlin.random.Random

class BruteForceMinigame : BottomSheetDialogFragment() {

    private val rng = Random(System.nanoTime())
    private lateinit var secret: String
    private var attemptsLeft = 6

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.dialog_bruteforce, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val alphabet = "abcdef0123456789"
        secret = (1..4).map { alphabet[rng.nextInt(alphabet.length)] }.joinToString("")

        val status = view.findViewById<TextView>(R.id.bf_status)
        val guessInput = view.findViewById<TextView>(R.id.bf_guess)

        status.text = "4 karakterlik hex sifreyi tahmin et (6 hak)"
        guessInput.hint = "örn: a3f0"

        view.findViewById<TextView>(R.id.bf_submit).setOnClickListener {
            val guess = guessInput.text?.toString()?.trim()?.lowercase() ?: ""
            if (guess.length != 4) {
                status.text = "4 karakter gir!"
                return@setOnClickListener
            }
            var exact = 0
            var partial = 0
            val secretChars = secret.toCharArray()
            val guessChars = guess.toCharArray()
            val used = BooleanArray(4)
            for (i in 0 until 4) {
                if (guessChars[i] == secretChars[i]) { exact++; used[i] = true; secretChars[i] = '*' }
            }
            for (i in 0 until 4) {
                if (guessChars[i] == secretChars[i]) continue
                for (j in 0 until 4) {
                    if (!used[j] && guessChars[i] == secretChars[j]) { partial++; used[j] = true; break }
                }
            }
            attemptsLeft--
            guessInput.text = ""
            if (exact == 4) {
                TerminalCommands.postOutput?.invoke(MinigameCoordinator.onBruteForceWin())
                dismiss()
            } else if (attemptsLeft <= 0) {
                TerminalCommands.postOutput?.invoke(MinigameCoordinator.onBruteForceFail() + listOf(">> sifre: $secret"))
                dismiss()
            } else {
                status.text = "kesin: $exact, yanlis yerde: $partial | kalan hak: $attemptsLeft"
            }
        }
    }

    companion object {
        const val TAG = "BruteForceMinigame"
    }
}
