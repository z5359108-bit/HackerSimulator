package com.cyberreign.hackersim.util

import java.util.Locale

object Fmt {

    fun credits(v: Long): String = String.format(Locale.US, "\u20B5 %,d", v)

    fun creditsSigned(v: Long): String =
        if (v >= 0) "+${credits(v)}" else "-${credits(-v)}"

    fun btc(v: Double): String = String.format(Locale.US, "\u20BF %.4f", v)

    fun price(v: Double): String = String.format(Locale.US, "\u20B5 %.0f", v)

    fun pct(v: Double): String = String.format(Locale.US, "%%%.0f", v * 100)

    fun secs(total: Long): String {
        val d = total / 86400
        val h = (total % 86400) / 3600
        val m = (total % 3600) / 60
        val s = total % 60
        return if (d > 0) "%dd %02dh" .format(Locale.US, d, h)
        else if (h > 0) "%dh %02dm".format(Locale.US, h, m)
        else "%02d:%02d".format(Locale.US, m, s)
    }

    fun ip(r: kotlin.random.Random): String =
        "${r.nextInt(223) + 1}.${r.nextInt(256)}.${r.nextInt(256)}.${r.nextInt(254) + 1}"
}
