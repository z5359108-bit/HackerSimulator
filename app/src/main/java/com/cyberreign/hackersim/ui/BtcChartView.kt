package com.cyberreign.hackersim.ui

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.util.AttributeSet
import android.view.View
import com.cyberreign.hackersim.R
import com.cyberreign.hackersim.game.Economy
import kotlin.math.max
import kotlin.math.min

class BtcChartView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : View(context, attrs) {

    private val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = context.getColor(R.color.neon_cyan)
        style = Paint.Style.STROKE
        strokeWidth = 4f
    }
    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0x3300D4FF
        style = Paint.Style.FILL
    }
    private val path = Path()

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val data = Economy.history()
        if (data.size < 2) return
        val minV = data.min()
        val maxV = data.max()
        val range = max(maxV - minV, 1.0)
        val w = width.toFloat()
        val h = height.toFloat()
        path.reset()
        data.forEachIndexed { i, v ->
            val x = w * i / (data.size - 1)
            val y = h - ((v - minV) / range * (h * 0.9) + h * 0.05).toFloat()
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        canvas.drawPath(path, fillPaint)
        canvas.drawPath(path, linePaint)
    }
}
