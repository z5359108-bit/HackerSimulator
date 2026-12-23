package com.cyberreign.hackersim.game

import com.cyberreign.hackersim.data.ContentDB
import com.cyberreign.hackersim.data.PlayerState
import com.cyberreign.hackersim.util.EventLog

object SkillTree {

    fun rank(p: PlayerState, nodeId: String): Int = p.skills[nodeId] ?: 0

    fun canUpgrade(p: PlayerState, nodeId: String): Boolean {
        val node = ContentDB.skill(nodeId) ?: return false
        val r = rank(p, nodeId)
        return r < node.maxRank && p.skillPoints > 0
    }

    fun upgrade(p: PlayerState, nodeId: String): Boolean {
        val node = ContentDB.skill(nodeId) ?: return false
        if (!canUpgrade(p, nodeId)) return false
        p.skills[nodeId] = rank(p, nodeId) + 1
        p.skillPoints--
        EventLog.add("SKILL", "${node.name} -> rütbe ${p.skills[nodeId]}")
        return true
    }

    fun rankIn(p: PlayerState, tree: String): Int =
        ContentDB.skillTrees.filter { it.tree == tree }.sumOf { rank(p, it.id) }

    fun crackBonus(p: PlayerState): Double {
        val c1 = rank(p, "sk_c1") * 0.06
        val c3 = rank(p, "sk_c3") * 0.04
        return c1 + c3
    }

    fun breachBonus(p: PlayerState): Double = rank(p, "sk_n2") * 0.05

    fun lootMultiplier(p: PlayerState): Double =
        1.0 + rank(p, "sk_n3") * 0.08 + if (p.archetype == "analyst") 0.05 else 0.0

    fun heatMultiplier(p: PlayerState): Double = 1.0 - rank(p, "sk_s1") * 0.08

    fun heatDecayMultiplier(p: PlayerState): Double = 1.0 + rank(p, "sk_s2") * 0.15

    fun raidReduction(p: PlayerState): Double = 1.0 - rank(p, "sk_s3") * 0.20

    fun freelanceMultiplier(p: PlayerState): Double = 1.0 + rank(p, "sk_o1") * 0.10

    fun xpMultiplier(p: PlayerState): Double = 1.0 + rank(p, "sk_o3") * 0.10
}
