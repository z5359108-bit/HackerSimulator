package com.cyberreign.hackersim.data

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONObject

class SaveManager(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("cyberreign_save", Context.MODE_PRIVATE)

    companion object {
        const val KEY_STATE = "state_json"
        const val KEY_META = "meta_json"
    }

    fun save(state: PlayerState, meta: JSONObject) {
        prefs.edit()
            .putString(KEY_STATE, state.toJournal().toString())
            .putString(KEY_META, meta.toString())
            .apply()
    }

    fun load(): PlayerState? {
        val raw = prefs.getString(KEY_STATE, null) ?: return null
        return try {
            PlayerState.fromJournal(JSONObject(raw))
        } catch (e: Exception) {
            null
        }
    }

    fun loadMeta(): JSONObject? {
        val raw = prefs.getString(KEY_META, null) ?: return null
        return try { JSONObject(raw) } catch (e: Exception) { null }
    }

    fun hasSave(): Boolean = prefs.contains(KEY_STATE)

    fun wipe() = prefs.edit().clear().apply()
}
