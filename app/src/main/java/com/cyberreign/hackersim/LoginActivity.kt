package com.cyberreign.hackersim

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.cyberreign.hackersim.data.GameRepository
import com.cyberreign.hackersim.data.SaveManager
import com.cyberreign.hackersim.util.Fmt

class LoginActivity : AppCompatActivity() {

    private var selectedArchetype = "phantom"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        GameRepository.init(this)

        val hasSave = SaveManager(this).hasSave() && GameRepository.initialized &&
                GameRepository.state.ticks > 0L

        if (hasSave) showWelcome() else showRegistration()
    }

    private fun showWelcome() {
        setContentView(R.layout.activity_login_welcome)
        val p = GameRepository.state
        findViewById<TextView>(R.id.welcome_handle).text = p.handle
        findViewById<TextView>(R.id.welcome_info).text =
            "Seviye ${p.level}  |  Toplam ${Fmt.credits(p.totalEarned)}\n" +
                    "Sızma: ${p.hacksSucceeded}  |  Gün: ${p.daysSurvived}"

        findViewById<Button>(R.id.btn_continue).setOnClickListener {
            goMain()
        }
        findViewById<Button>(R.id.btn_new_identity).setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Yeni kimlik")
                .setMessage("Mevcut kayıt kalıcı olarak silinecek. Devam edilsin mi?")
                .setPositiveButton("Sil ve yeniden başla") { _, _ ->
                    SaveManager(this).wipe()
                    GameRepository.reset("ghost_0x00")
                    showRegistration()
                }
                .setNegativeButton("İptal", null)
                .show()
        }
    }

    private fun showRegistration() {
        setContentView(R.layout.activity_login)

        val handleInput = findViewById<EditText>(R.id.login_handle)
        val errorView = findViewById<TextView>(R.id.login_handle_error)
        val btnCreate = findViewById<Button>(R.id.btn_create)

        val cards = mapOf(
            "phantom" to findViewById<LinearLayout>(R.id.login_arch_phantom),
            "breacher" to findViewById<LinearLayout>(R.id.login_arch_breacher),
            "analyst" to findViewById<LinearLayout>(R.id.login_arch_analyst)
        )
        val checks = mapOf(
            "phantom" to findViewById<ImageView>(R.id.check_phantom),
            "breacher" to findViewById<ImageView>(R.id.check_breacher),
            "analyst" to findViewById<ImageView>(R.id.check_analyst)
        )

        fun refreshCards() {
            cards.forEach { (id, card) ->
                val selected = id == selectedArchetype
                card.setBackgroundResource(
                    if (selected) R.drawable.bg_archetype_selected else R.drawable.bg_archetype
                )
                checks[id]?.visibility = if (selected) View.VISIBLE else View.GONE
            }
        }
        cards.forEach { (id, card) ->
            card.setOnClickListener {
                selectedArchetype = id
                refreshCards()
            }
        }
        refreshCards()

        fun handleValid(): Boolean {
            val h = handleInput.text.toString().trim().lowercase()
            return h.length >= 3 && h.all { it in 'a'..'z' || it in '0'..'9' || it == '_' }
        }

        fun updateError() {
            val raw = handleInput.text.toString().trim()
            if (raw.isEmpty()) {
                errorView.visibility = View.GONE
            } else if (!handleValid()) {
                errorView.visibility = View.VISIBLE
                errorView.text = "3-14 karakter: a-z, 0-9, _"
            } else {
                errorView.visibility = View.GONE
            }
        }
        handleInput.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun afterTextChanged(s: android.text.Editable?) = updateError()
        })

        fun create() {
            if (!handleValid()) {
                errorView.visibility = View.VISIBLE
                errorView.text = "3-14 karakter: a-z, 0-9, _"
                return
            }
            val handle = handleInput.text.toString().trim().lowercase()
            GameRepository.reset(handle, selectedArchetype)
            Toast.makeText(this, "Kimlik oluşturuldu: $handle", Toast.LENGTH_SHORT).show()
            goMain()
        }

        btnCreate.setOnClickListener { create() }
        handleInput.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                create()
                true
            } else false
        }
    }

    private fun goMain() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
        overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
    }
}
