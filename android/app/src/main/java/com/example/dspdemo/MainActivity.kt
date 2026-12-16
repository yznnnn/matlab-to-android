package com.example.dspdemo

import android.app.Activity
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.WindowInsets
import android.view.WindowInsetsController
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin

class MainActivity : Activity() {

    // ── 设计令牌 ──
    private val bgCanvas = Color.parseColor("#F4F6FB")
    private val cardBg = Color.parseColor("#FFFFFF")
    private val cardBorder = Color.parseColor("#E7EAF2")
    private val ink = Color.parseColor("#1B2233")
    private val muted = Color.parseColor("#556070")
    private val faint = Color.parseColor("#6B7385")
    private val chipBg = Color.parseColor("#F1F3F8")
    private val primary = Color.parseColor("#4D6BFE")
    private val primarySoft = Color.parseColor("#EDF1FF")
    private val teal = Color.parseColor("#0E9F9A")
    private val tealSoft = Color.parseColor("#E3F5F3")
    private val red = Color.parseColor("#D92D20")
    private val redSoft = Color.parseColor("#FDECEC")
    private val slate = Color.parseColor("#A3AEC2")

    private val sans by lazy { Typeface.create("sans-serif", Typeface.NORMAL) }
    private val sansMedium by lazy { Typeface.create("sans-serif-medium", Typeface.NORMAL) }
    private val mono by lazy { Typeface.create("monospace", Typeface.NORMAL) }

    private val density by lazy { resources.displayMetrics.density }
    private fun dp(v: Int): Int = (v * density).toInt()
    private fun dpf(v: Float): Float = v * density

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val scroll = ScrollView(this).apply {
            setBackgroundColor(bgCanvas)
            isVerticalScrollBarEnabled = false
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                setOnApplyWindowInsetsListener { v, insets ->
                    val bars = insets.getInsets(WindowInsets.Type.systemBars())
                    v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
                    insets
                }
            }
        }

        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(12), dp(18), dp(14))
        }
        scroll.addView(
            container,
            ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        )

        buildHeader(container)

        // 与 matlab/check_toolbox.m 共用同一组确定性输入数据
        val n = 60
        val t = DoubleArray(n) { (it + 1).toDouble() }
        val x = t
        val y = DoubleArray(n) {
            2.5 * x[it] + 1.2 + 3.0 * sin(1.7 * t[it] + 0.5) + 1.5 * cos(0.63 * t[it])
        }

        // 1) 最小二乘直线拟合
        val fitChart = ChartView(this)
        var fitFooter: View = buildStatRow(
            listOf("SLOPE" to "—", "INTERCEPT" to "—", "R²" to "—")
        )
        val fitJson = JSONObject(NativeBridge.fitLine(x, y))
        if (fitJson.optBoolean("ok")) {
            val slope = fitJson.getDouble("slope")
            val intercept = fitJson.getDouble("intercept")
            val r2 = fitJson.getDouble("r2")
            val line = DoubleArray(n) { slope * x[it] + intercept }
            fitChart.setSeries(
                listOf(
                    Series(y = y, color = slate, dotRadius = 3f),
                    Series(y = line, color = primary, strokeWidth = 2.8f),
                )
            )
            fitFooter = buildStatRow(
                listOf(
                    "SLOPE" to String.format(Locale.US, "%.4f", slope),
                    "INTERCEPT" to String.format(Locale.US, "%.4f", intercept),
                    "R²" to String.format(Locale.US, "%.4f", r2),
                )
            )
        } else {
            fitFooter = buildCaption("调用失败：" + fitJson.optString("error"))
        }
        addAlgorithmCard(
            container,
            index = "01",
            title = "最小二乘直线拟合",
            fileTag = "fit_line.m",
            accent = primary,
            accentSoft = primarySoft,
            legends = listOf(slate to "散点", primary to "拟合直线"),
            chart = fitChart,
            footer = fitFooter,
        )

        // 2) 滑动平均
        val movChart = ChartView(this)
        var movFooter: View = buildCaption("—")
        val movJson = JSONObject(NativeBridge.movingAverage(y, 5.0))
        if (movJson.optBoolean("ok")) {
            val ys = toDoubleArray(movJson.getJSONArray("y"))
            movChart.setSeries(
                listOf(
                    Series(y = y, color = slate, strokeWidth = 1.2f),
                    Series(y = ys, color = teal, strokeWidth = 2.8f),
                )
            )
            movFooter = buildCaption(
                String.format(
                    Locale.US,
                    "窗口 win = 5 · y(20) = %.3f → ys(20) = %.3f",
                    y[19], ys[19]
                )
            )
        } else {
            movFooter = buildCaption("调用失败：" + movJson.optString("error"))
        }
        addAlgorithmCard(
            container,
            index = "02",
            title = "滑动平均平滑",
            fileTag = "moving_average.m",
            accent = teal,
            accentSoft = tealSoft,
            legends = listOf(slate to "原始序列", teal to "平滑结果"),
            chart = movChart,
            footer = movFooter,
        )

        // 3) 异常点检测
        val z = DoubleArray(n) { 50.0 + 2.0 * sin(2.3 * t[it]) + 1.2 * cos(0.9 * t[it]) }
        z[14] += 25.0
        z[44] -= 30.0
        val outChart = ChartView(this)
        var outFooter: View = buildCaption("—")
        val outJson = JSONObject(NativeBridge.detectOutliers(z, 5.0))
        if (outJson.optBoolean("ok")) {
            val idx = toDoubleArray(outJson.getJSONArray("idx"))
            val outVal = toDoubleArray(outJson.getJSONArray("val"))
            outChart.setSeries(
                listOf(
                    Series(y = z, color = slate, strokeWidth = 1.8f, dotRadius = 2.4f)
                )
            )
            val markers = ArrayList<Pair<Double, Double>>()
            for (i in idx.indices) {
                markers.add((idx[i] - 1.0) to outVal[i])
            }
            outChart.setMarkers(markers)
            outFooter = buildOutlierFooter(idx, outVal)
        } else {
            outFooter = buildCaption("调用失败：" + outJson.optString("error"))
        }
        addAlgorithmCard(
            container,
            index = "03",
            title = "MAD 异常点检测",
            fileTag = "detect_outliers.m",
            accent = red,
            accentSoft = redSoft,
            legends = listOf(slate to "序列", Color.parseColor("#EF4444") to "异常点"),
            chart = outChart,
            footer = outFooter,
        )

        setContentView(scroll)
        setupSystemBars()
    }

    private fun buildHeader(parent: LinearLayout) {
        val titleRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val title = TextView(this).apply {
            text = "MATLAB Coder → Android"
            textSize = 21f
            setTextColor(ink)
            typeface = sansMedium
        }
        titleRow.addView(
            title,
            LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        )
        val badge = TextView(this).apply {
            text = "NDK · JNI"
            textSize = 10.5f
            setTextColor(primary)
            typeface = Typeface.create("monospace", Typeface.BOLD)
            background = roundedBg(primarySoft, 100f)
            setPadding(dp(9), dp(4), dp(9), dp(4))
        }
        titleRow.addView(badge)
        parent.addView(titleRow)

        val subtitle = TextView(this).apply {
            text = "MATLAB Coder R2023b 生成 C++，经 NDK 编译为 libnative-lib.so，Kotlin 通过 JNI 调用"
            textSize = 12f
            setTextColor(muted)
            typeface = sans
            setLineSpacing(0f, 1.3f)
        }
        parent.addView(
            subtitle,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dp(6) }
        )
    }

    private fun addAlgorithmCard(
        parent: LinearLayout,
        index: String,
        title: String,
        fileTag: String,
        accent: Int,
        accentSoft: Int,
        legends: List<Pair<Int, String>>,
        chart: ChartView,
        footer: View,
    ) {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = roundedBg(cardBg, 18f, cardBorder)
            setPadding(dp(18), dp(12), dp(18), dp(12))
        }
        val cardLp = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply { topMargin = dp(10) }
        parent.addView(card, cardLp)

        // 卡片头：序号 + 标题 + 文件名
        val head = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val idxBadge = TextView(this).apply {
            text = index
            textSize = 11f
            setTextColor(accent)
            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
            gravity = Gravity.CENTER
            background = roundedBg(accentSoft, 8f)
        }
        head.addView(idxBadge, LinearLayout.LayoutParams(dp(28), dp(28)))
        val titleView = TextView(this).apply {
            text = title
            textSize = 16f
            setTextColor(ink)
            typeface = sansMedium
        }
        head.addView(
            titleView,
            LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                leftMargin = dp(10)
            }
        )
        val tag = TextView(this).apply {
            text = fileTag
            textSize = 11f
            setTextColor(muted)
            typeface = mono
            background = roundedBg(chipBg, 6f)
            setPadding(dp(8), dp(3), dp(8), dp(3))
        }
        head.addView(tag)
        card.addView(head)

        // 图例行
        val legendRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        for ((color, label) in legends) {
            val dot = View(this).apply {
                background = GradientDrawable().apply {
                    shape = GradientDrawable.OVAL
                    setColor(color)
                }
            }
            legendRow.addView(
                dot,
                LinearLayout.LayoutParams(dp(7), dp(7)).apply { rightMargin = dp(5) }
            )
            val legendText = TextView(this).apply {
                text = label
                textSize = 11.5f
                setTextColor(muted)
                typeface = sans
            }
            legendRow.addView(
                legendText,
                LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply { rightMargin = dp(14) }
            )
        }
        card.addView(
            legendRow,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dp(8) }
        )

        chart.contentDescription = "$title 图表"
        card.addView(
            chart,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dp(96)
            ).apply { topMargin = dp(4) }
        )
        card.addView(
            footer,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dp(6) }
        )
    }

    private fun buildStatRow(items: List<Pair<String, String>>): View {
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        for ((label, value) in items) {
            val col = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
            val labelView = TextView(this).apply {
                text = label
                textSize = 10f
                setTextColor(faint)
                typeface = sansMedium
                letterSpacing = 0.08f
            }
            val valueView = TextView(this).apply {
                text = value
                textSize = 17f
                setTextColor(ink)
                typeface = sansMedium
            }
            col.addView(labelView)
            col.addView(
                valueView,
                LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply { topMargin = dp(2) }
            )
            row.addView(
                col,
                LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            )
        }
        return row
    }

    private fun buildCaption(text: String): View =
        TextView(this).apply {
            this.text = text
            textSize = 12f
            setTextColor(muted)
            typeface = sans
        }

    private fun buildOutlierFooter(idx: DoubleArray, outVal: DoubleArray): View {
        val wrap = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        wrap.addView(buildCaption("MAD 阈值 k = 5 · 检出 ${idx.size} 个异常点"))
        val chipRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        for (i in idx.indices) {
            val chip = TextView(this).apply {
                text = String.format(
                    Locale.US,
                    "idx %d · %.3f",
                    idx[i].toInt(),
                    outVal[i]
                )
                textSize = 11f
                setTextColor(red)
                typeface = Typeface.create("monospace", Typeface.NORMAL)
                background = roundedBg(redSoft, 100f)
                setPadding(dp(9), dp(4), dp(9), dp(4))
            }
            chipRow.addView(
                chip,
                LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply { rightMargin = dp(8) }
            )
        }
        wrap.addView(
            chipRow,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dp(8) }
        )
        return wrap
    }

    private fun roundedBg(
        color: Int,
        radiusDp: Float,
        strokeColor: Int? = null,
    ): GradientDrawable = GradientDrawable().apply {
        shape = GradientDrawable.RECTANGLE
        cornerRadius = dpf(radiusDp)
        setColor(color)
        if (strokeColor != null) {
            setStroke(dp(1), strokeColor)
        }
    }

    private fun toDoubleArray(arr: JSONArray): DoubleArray =
        DoubleArray(arr.length()) { arr.getDouble(it) }

    private fun setupSystemBars() {
        if (Build.VERSION.SDK_INT < 35) {
            @Suppress("DEPRECATION")
            window.statusBarColor = bgCanvas
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val lightBars = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS or
                WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS
            window.insetsController?.setSystemBarsAppearance(lightBars, lightBars)
        } else {
            @Suppress("DEPRECATION")
            window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
        }
    }
}
