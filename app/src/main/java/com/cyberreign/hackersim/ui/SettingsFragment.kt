package com.cyberreign.hackersim.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import com.cyberreign.hackersim.R
import com.cyberreign.hackersim.data.GameRepository
import com.cyberreign.hackersim.util.EventLog

class SettingsFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_settings, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        view.findViewById<TextView>(R.id.settings_info).text =
            "CyberReign: Hacker Simulator v1.4.0\nKurgusal bir hacking oyunudur; hiçbir gerçek sistemle bağlantısı yoktur.\n\nKayıt: otomatik (her tick)\nHandle: ${GameRepository.state.handle}"

        view.findViewById<Button>(R.id.btn_rename).setOnClickListener {
            val input = EditText(requireContext()).apply {
                hint = "yeni handle"
                setText(GameRepository.state.handle)
            }
            AlertDialog.Builder(requireContext())
                .setTitle("Handle değiştir")
                .setView(input)
                .setPositiveButton("Tamam") { _, _ ->
                    val name = input.text.toString().trim()
                    if (name.isNotEmpty()) {
                        GameRepository.state.handle = name.take(24)
                        GameRepository.persist()
                        GameRepository.notifyChanged()
                        EventLog.add("SYS", "handle değişti: $name")
                    }
                }
                .setNegativeButton("İptal", null)
                .show()
        }

        view.findViewById<Button>(R.id.btn_export).setOnClickListener {
            val json = GameRepository.exportSave()
            val dialog = AlertDialog.Builder(requireContext())
                .setTitle("Kayıt JSON (kopyala)")
                .setMessage(json)
                .setPositiveButton("Tamam", null)
                .create()
            dialog.show()
            Toast.makeText(requireContext(), "JSON gösterildi", Toast.LENGTH_SHORT).show()
        }

        view.findViewById<Button>(R.id.btn_import).setOnClickListener {
            val input = EditText(requireContext()).apply { hint = "kayıt json" }
            AlertDialog.Builder(requireContext())
                .setTitle("Kayıt yükle")
                .setView(input)
                .setPositiveButton("Yükle") { _, _ ->
                    val ok = GameRepository.importSave(input.text.toString())
                    Toast.makeText(
                        requireContext(),
                        if (ok) "Kayıt yüklendi" else "Geçersiz kayıt",
                        Toast.LENGTH_SHORT
                    ).show()
                }
                .setNegativeButton("İptal", null)
                .show()
        }

        view.findViewById<Button>(R.id.btn_reset).setOnClickListener {
            AlertDialog.Builder(requireContext())
                .setTitle("Oyunu sıfırla")
                .setMessage("Tüm ilerleme silinecek. Emin misin?")
                .setPositiveButton("Sıfırla") { _, _ ->
                    GameRepository.reset("ghost_0x00")
                    EventLog.clear()
                    EventLog.add("SYS", "Yeni kimlik: ghost_0x00")
                    Toast.makeText(requireContext(), "Oyun sıfırlandı", Toast.LENGTH_SHORT).show()
                    val intent = android.content.Intent(
                        requireContext(),
                        com.cyberreign.hackersim.LoginActivity::class.java
                    )
                    intent.flags = android.content.Intent.FLAG_ACTIVITY_NEW_TASK or
                            android.content.Intent.FLAG_ACTIVITY_CLEAR_TOP
                    startActivity(intent)
                    requireActivity().finish()
                }
                .setNegativeButton("İptal", null)
                .show()
        }
    }
}
