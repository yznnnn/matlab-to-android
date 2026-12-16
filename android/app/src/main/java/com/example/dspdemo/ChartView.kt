package com.example.dspdemo

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.util.AttributeSet
import android.view.View

data class Series(
    val y: DoubleArray,
    val color: Int,
    val strokeWidth: Float = 0f,
    val dotRadius: Float = 0f,
)

class ChartView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
) : View(context, attrs) {

    private var series: List<Series> = emptyList()
    private val markers = ArrayList<Pair<Double, Double>>()
    private val path = Path()
    private val density = resources.displayMetrics.density

    private val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }
    private val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 1f * density
        color = Color.parseColor("#ECEFF6")
    }
    private val baselinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 1f * density
        color = Color.parseColor("#DDE2EE")
    }
    private val haloPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = Color.parseColor("#22EF4444")
    }
    private val markerRingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 1.8f * density
        color = Color.parseColor("#EF4444")
    }
    private val markerDotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = Color.parseColor("#EF4444")
    }

    fun setSeries(list: List<Series>) {
        series = list
        invalidate()
    }

    fun setMarkers(list: List<Pair<Double, Double>>) {
        markers.clear()
        markers.addAll(list)
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (series.isEmpty()) return

        val padL = 6f * density
        val padR = 6f * density
        val padT = 10f * density
        val padB = 8f * density
        val w = width - padL - padR
        val h = height - padT - padB
        val maxLen = series.maxOf { it.y.size }
        if (maxLen < 2 || w <= 0f || h <= 0f) return

        var minY = Double.MAX_VALUE
        var maxY = -Double.MAX_VALUE
        for (s in series) {
            for (v in s.y) {
                if (v < minY) minY = v
                if (v > maxY) maxY = v
            }
        }
        if (maxY - minY < 1e-9) {
            maxY += 1.0
            minY -= 1.0
        }
        val span = maxY - minY
        val lo = minY - span * 0.12
        val hi = maxY + span * 0.12

        fun px(i: Int, n: Int): Float = padL + w * i / (n - 1).toFloat()
        fun py(v: Double): Float = padT + h * (1.0 - (v - lo) / (hi - lo)).toFloat()

        // 横向参考网格与基线
        for (k in 0..3) {
            val y = padT + h * k / 3f
            canvas.drawLine(padL, y, padL + w, y, if (k == 3) baselinePaint else gridPaint)
        }

        for (s in series) {
            val n = s.y.size
            if (s.strokeWidth > 0f && n >= 2) {
                linePaint.color = s.color
                linePaint.strokeWidth = s.strokeWidth * density
                path.reset()
                for (i in 0 until n) {
                    val xpx = px(i, n)
                    val ypx = py(s.y[i])
                    if (i == 0) path.moveTo(xpx, ypx) else path.lineTo(xpx, ypx)
                }
                canvas.drawPath(path, linePaint)
            }
            if (s.dotRadius > 0f) {
                dotPaint.color = s.color
                val r = s.dotRadius * density
                for (i in 0 until n) {
                    canvas.drawCircle(px(i, n), py(s.y[i]), r, dotPaint)
                }
            }
        }

        for ((mx, my) in markers) {
            val cx = padL + w * (mx.toFloat() / (maxLen - 1).toFloat())
            val cy = py(my)
            canvas.drawCircle(cx, cy, 11f * density, haloPaint)
            canvas.drawCircle(cx, cy, 7f * density, markerRingPaint)
            canvas.drawCircle(cx, cy, 2.6f * density, markerDotPaint)
        }
    }
}
