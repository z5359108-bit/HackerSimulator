package com.cyberreign.hackersim

import com.cyberreign.hackersim.data.GameRepository
import com.cyberreign.hackersim.data.PlayerState
import org.json.JSONObject

object TestHarness {

    fun setState(p: PlayerState) {
        val f = GameRepository::class.java.getDeclaredField("state")
        f.isAccessible = true
        f.set(GameRepository, p)
    }

    fun setMeta(m: JSONObject) {
        val f = GameRepository::class.java.getDeclaredField("meta")
        f.isAccessible = true
        f.set(GameRepository, m)
    }

    fun freshState(archetype: String = "balanced", credits: Long = 500): PlayerState {
        val p = PlayerState(handle = "tester", archetype = archetype, credits = credits)
        setState(p)
        setMeta(JSONObject())
        clearSession()
        return p
    }

    fun clearSession() {
        val f = com.cyberreign.hackersim.game.HackerEngine::class.java.getDeclaredField("session")
        f.isAccessible = true
        f.set(com.cyberreign.hackersim.game.HackerEngine, null)
    }

    fun state(): PlayerState = GameRepository.state
}
