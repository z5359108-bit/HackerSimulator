package com.cyberreign.hackersim.game

import com.cyberreign.hackersim.data.ContentDB
import com.cyberreign.hackersim.data.PlayerState

data class DeviceStats(
    val cpuPower: Int,
    val ramPower: Int,
    val netPower: Int,
    val gpuPower: Int,
    val coolPower: Int,
    val exploitPower: Int,
    val stealthPower: Int
) {
    val totalPower: Int get() = cpuPower + ramPower + netPower + gpuPower + coolPower
}

object Device {

    fun stats(p: PlayerState): DeviceStats {
        var cpu = 1; var ram = 1; var net = 1; var gpu = 0; var cool = 0
        p.ownedHardware.forEach { id ->
            val item = ContentDB.hardware(id) ?: return@forEach
            when (item.category) {
                "CPU" -> cpu = maxOf(cpu, item.power)
                "RAM" -> ram = maxOf(ram, item.power)
                "NET" -> net = maxOf(net, item.power)
                "GPU" -> gpu += item.power
                "COOL" -> cool += item.power
            }
        }
        var exploit = 0; var stealth = 0
        p.ownedSoftware.forEach { id ->
            val item = ContentDB.software(id) ?: return@forEach
            when (item.kind) {
                "EXPLOIT" -> exploit = maxOf(exploit, item.power)
                "STEALTH" -> stealth += item.power
                else -> {}
            }
        }
        return DeviceStats(cpu, ram, net, gpu, cool, exploit, stealth)
    }

    fun hackPower(p: PlayerState): Int {
        val s = stats(p)
        val base = s.cpuPower + s.ramPower + s.gpuPower / 2 + s.exploitPower * 2
        return base + if (p.archetype == "breacher") 2 else 0
    }

    fun stealthScore(p: PlayerState): Int {
        val s = stats(p)
        return s.netPower + s.stealthPower + if (p.archetype == "phantom") 2 else 0
    }
}
