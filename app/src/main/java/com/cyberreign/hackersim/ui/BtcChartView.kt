package com.cyberreign.hackersim.ui

import android.content.Context
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Shader
import android.util.AttributeSet
import android.view.View
import com.cyberreign.hackersim.R
import com.cyberreign.hackersim.game.Economy
import com.cyberreign.hackersim.util.Fmt
import kotlin.math.max
import kotlin.math.min

class BtcChartView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : View(context, attrs) {

    private val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0x1A22D3EE
        strokeWidth = dp(1f)
    }
    private var linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = context.getColor(R.color.neon_cyan)
        style = Paint.Style.STROKE
        strokeWidth = dp(2f)
        strokeJoin = Paint.Join.ROUND
        strokeCap = Paint.Cap.ROUND
    }
    private var fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }
    private val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF6B7A8C.toInt()
        textSize = dp(9f)
    }
    private val lastPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = context.getColor(R.color.neon_cyan)
        textSize = dp(10f)
        isFakeBoldText = true
    }
    private val emptyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF3D4A58.toInt()
        textSize = dp(11f)
        textAlign = Paint.Align.CENTER
    }
    private val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = context.getColor(R.color.neon_cyan)
        style = Paint.Style.FILL
    }

    private val path = Path()
    private val area = Path()

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        buildShaders(w.toFloat(), h.toFloat())
    }

    private fun buildShaders(w: Float, h: Float) {
        if (w <= 0 || h <= 0) return
        fillPaint.shader = LinearGradient(
            0f, dp(14f), 0f, h,
            0x5522D3EE, 0x0022D3EE, Shader.TileMode.CLAMP
        )
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()
        if (w <= 0 || h <= 0) return

        val top = dp(16f)
        val bottom = h - dp(14f)
        val chartH = bottom - top
        if (chartH <= dp(4f)) return

        val data = Economy.history()
        if (data.size < 2) {
            canvas.drawText("grafik verisi bekleniyor...", w / 2f, h / 2f, emptyPaint)
            return
        }

        val minV = data.min()
        val maxV = data.max()
        val pad = max((maxV - minV) * 0.12, maxV * 0.005)
        val lo = minV - pad
        val hi = maxV + pad
        val range = max(hi - lo, 1.0)

        repeat(3) { i ->
            val y = top + chartH * (i + 1) / 4f
            canvas.drawLine(dp(4f), y, w - dp(4f), y, gridPaint)
        }

        fun yOf(v: Double): Float = (bottom - ((v - lo) / range * chartH)).toFloat()

        path.reset()
        area.reset()
        data.forEachIndexed { i, v ->
            val x = dp(4f) + (w - dp(8f)) * i / (data.size - 1)
            val y = yOf(v)
            if (i == 0) {
                path.moveTo(x, y)
                area.moveTo(x, bottom)
                area.lineTo(x, y)
            } else {
                path.lineTo(x, y)
                area.lineTo(x, y)
            }
        }
        area.lineTo(dp(4f) + (w - dp(8f)), bottom)
        area.close()

        val rising = data.last() >= data.first()
        val trend = context.getColor(if (rising) R.color.neon_green else R.color.neon_red)
        linePaint.color = trend
        dotPaint.color = trend
        lastPaint.color = trend
        buildShaders(w, h)

        canvas.drawPath(area, fillPaint)
        canvas.drawPath(path, linePaint)

        val lastX = dp(4f) + (w - dp(8f))
        val lastY = yOf(data.last())
        canvas.drawCircle(lastX, lastY, dp(3f), dotPaint)

        canvas.drawText(Fmt.price(minV), dp(6f), bottom + dp(10f), labelPaint)
        val maxLabel = Fmt.price(maxV)
        canvas.drawText(maxLabel, dp(6f), top - dp(4f), labelPaint)

        val lastLabel = Fmt.price(data.last())
        val labelW = lastPaint.measureText(lastLabel)
        canvas.drawText(lastLabel, (w - labelW - dp(6f)).coerceAtLeast(dp(6f)), (lastY - dp(8f)).coerceAtLeast(top + dp(10f)), lastPaint)
    }

    private fun dp(v: Float): Float = v * resources.displayMetrics.density
}
