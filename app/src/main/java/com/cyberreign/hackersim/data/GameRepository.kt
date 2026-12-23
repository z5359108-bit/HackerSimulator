package com.cyberreign.hackersim.data

import android.content.Context
import org.json.JSONObject

object GameRepository {

    private var saveManager: SaveManager? = null
    private val listeners = mutableListOf<(PlayerState) -> Unit>()

    lateinit var state: PlayerState
        private set

    var meta: JSONObject = JSONObject()
        private set

    val isNewGame: Boolean get() = state.ticks == 0L

    val initialized: Boolean
        get() = saveManager != null && this::state.isInitialized

    fun init(context: Context) {
        if (saveManager != null) return
        saveManager = SaveManager(context.applicationContext)
        state = saveManager?.load() ?: PlayerState()
        meta = saveManager?.loadMeta() ?: JSONObject()
    }

    fun subscribe(l: (PlayerState) -> Unit) { listeners.add(l) }
    fun unsubscribe(l: (PlayerState) -> Unit) { listeners.remove(l) }

    fun notifyChanged() {
        val snapshot = state
        listeners.forEach { it(snapshot) }
    }

    fun persist() {
        saveManager?.save(state, meta)
    }

    fun reset(newHandle: String, archetype: String = "balanced") {
        state = PlayerState(handle = newHandle, archetype = archetype)
        meta = JSONObject()
        persist()
        notifyChanged()
    }

    fun exportSave(): String = state.toJournal().toString()

    fun importSave(json: String): Boolean {
        return try {
            state = PlayerState.fromJournal(JSONObject(json))
            persist()
            notifyChanged()
            true
        } catch (e: Exception) {
            false
        }
    }
}
