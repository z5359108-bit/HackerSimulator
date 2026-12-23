package com.cyberreign.hackersim.data

import org.json.JSONArray
import org.json.JSONObject

data class PlayerState(
    var handle: String = "ghost_0x00",
    var archetype: String = "balanced",
    var level: Int = 1,
    var xp: Long = 0,
    var skillPoints: Int = 3,
    var credits: Long = 500,
    var bankCredits: Long = 0,
    var debt: Long = 0,
    var btc: Double = 0.0,
    var heat: Int = 0,
    var daysSurvived: Long = 0,
    var ticks: Long = 0,
    var storyChapter: Int = 0,
    var hacksAttempted: Int = 0,
    var hacksSucceeded: Int = 0,
    var totalEarned: Long = 0,
    var crackedPasswords: Int = 0,
    var miniGameWins: Int = 0,
    val skills: LinkedHashMap<String, Int> = LinkedHashMap(),
    val ownedHardware: LinkedHashSet<String> = LinkedHashSet(),
    val ownedSoftware: LinkedHashSet<String> = LinkedHashSet(),
    val completedMissions: LinkedHashSet<String> = LinkedHashSet(),
    var activeMission: String? = null,
    val breached: LinkedHashSet<String> = LinkedHashSet(),
    val achievements: LinkedHashSet<String> = LinkedHashSet(),
    val intel: LinkedHashMap<String, Int> = LinkedHashMap(),
    val botnet: LinkedHashSet<String> = LinkedHashSet()
) {

    fun addXp(amount: Long): Boolean {
        xp += amount
        var leveled = false
        while (xp >= xpNeeded(level)) {
            xp -= xpNeeded(level)
            level++
            skillPoints += 2
            leveled = true
        }
        return leveled
    }

    fun toJournal(): JSONObject {
        val o = JSONObject()
        o.put("handle", handle)
        o.put("archetype", archetype)
        o.put("level", level)
        o.put("xp", xp)
        o.put("skillPoints", skillPoints)
        o.put("credits", credits)
        o.put("bankCredits", bankCredits)
        o.put("debt", debt)
        o.put("btc", btc)
        o.put("heat", heat)
        o.put("daysSurvived", daysSurvived)
        o.put("ticks", ticks)
        o.put("storyChapter", storyChapter)
        o.put("hacksAttempted", hacksAttempted)
        o.put("hacksSucceeded", hacksSucceeded)
        o.put("totalEarned", totalEarned)
        o.put("crackedPasswords", crackedPasswords)
        o.put("miniGameWins", miniGameWins)
        val skJson = JSONObject()
        skills.forEach { (k, v) -> skJson.put(k, v) }
        o.put("skills", skJson)
        o.put("ownedHardware", JSONArray(ownedHardware))
        o.put("ownedSoftware", JSONArray(ownedSoftware))
        o.put("completedMissions", JSONArray(completedMissions))
        o.put("activeMission", activeMission ?: JSONObject.NULL)
        o.put("breached", JSONArray(breached))
        o.put("achievements", JSONArray(achievements))
        val intelJson = JSONObject()
        intel.forEach { (k, v) -> intelJson.put(k, v) }
        o.put("intel", intelJson)
        o.put("botnet", JSONArray(botnet))
        return o
    }

    companion object {
        fun xpNeeded(level: Int): Long = 100L * level * level

        fun fromJournal(o: JSONObject): PlayerState {
            val p = PlayerState()
            p.handle = o.optString("handle", p.handle)
            p.archetype = o.optString("archetype", "balanced")
            p.level = o.optInt("level", 1)
            p.xp = o.optLong("xp", 0)
            p.skillPoints = o.optInt("skillPoints", 3)
            p.credits = o.optLong("credits", 500)
            p.bankCredits = o.optLong("bankCredits", 0)
            p.debt = o.optLong("debt", 0)
            p.btc = o.optDouble("btc", 0.0)
            p.heat = o.optInt("heat", 0)
            p.daysSurvived = o.optLong("daysSurvived", 0)
            p.ticks = o.optLong("ticks", 0)
            p.storyChapter = o.optInt("storyChapter", 0)
            p.hacksAttempted = o.optInt("hacksAttempted", 0)
            p.hacksSucceeded = o.optInt("hacksSucceeded", 0)
            p.totalEarned = o.optLong("totalEarned", 0)
            p.crackedPasswords = o.optInt("crackedPasswords", 0)
            p.miniGameWins = o.optInt("miniGameWins", 0)
            val sk = o.optJSONObject("skills")
            if (sk != null) sk.keys().forEach { k -> p.skills[k] = sk.optInt(k, 0) }
            listOf(
                "ownedHardware" to p.ownedHardware,
                "ownedSoftware" to p.ownedSoftware,
                "completedMissions" to p.completedMissions,
                "breached" to p.breached,
                "achievements" to p.achievements
            ).forEach { (key, set) ->
                val arr = o.optJSONArray(key)
                if (arr != null) for (i in 0 until arr.length()) set.add(arr.optString(i))
            }
            val intelObj = o.optJSONObject("intel")
            if (intelObj != null) intelObj.keys().forEach { k -> p.intel[k] = intelObj.optInt(k, 0) }
            val botnetArr = o.optJSONArray("botnet")
            if (botnetArr != null) for (i in 0 until botnetArr.length()) p.botnet.add(botnetArr.optString(i))
            p.activeMission = if (o.isNull("activeMission")) null else o.optString("activeMission")
            return p
        }
    }
}
