package com.example.dspdemo

import android.app.Activity
import android.graphics.Color
import android.graphics.Typeface
import android.os.Build
import android.os.Bundle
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
import java.util.Random

class MainActivity : Activity() {

    private val density by lazy { resources.displayMetrics.density }
    private fun dp(v: Int): Int = (v * density).toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val scroll = ScrollView(this).apply {
            setBackgroundColor(Color.WHITE)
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
            setPadding(dp(20), dp(20), dp(20), dp(28))
        }
        scroll.addView(
            container,
            ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        )

        container.addView(TextView(this).apply {
            text = "MATLAB Coder → NDK / JNI Demo"
            textSize = 20f
            setTextColor(Color.parseColor("#1B1B1B"))
            setTypeface(typeface, Typeface.BOLD)
        })
        container.addView(TextView(this).apply {
            text = "三个算法由 MATLAB Coder R2023b 生成 C++，经 NDK 编译进 libnative-lib.so，由 Kotlin 通过 JNI 调用"
            textSize = 12f
            setTextColor(Color.parseColor("#666666"))
            setPadding(0, dp(4), 0, dp(8))
        })

        val rng = Random(42)
        val n = 60
        val x = DoubleArray(n) { (it + 1).toDouble() }
        val y = DoubleArray(n) { 2.5 * x[it] + 1.2 + 3.0 * rng.nextGaussian() }

        // 1) 最小二乘直线拟合
        val fitChart = ChartView(this)
        var fitText = ""
        val fitJson = JSONObject(NativeBridge.fitLine(x, y))
        if (fitJson.optBoolean("ok")) {
            val slope = fitJson.getDouble("slope")
            val intercept = fitJson.getDouble("intercept")
            val r2 = fitJson.getDouble("r2")
            val line = DoubleArray(n) { slope * x[it] + intercept }
            fitChart.setSeries(
                listOf(
                    Series(y = y, color = Color.parseColor("#90A4AE"), dotRadius = 3.5f),
                    Series(y = line, color = Color.parseColor("#1976D2"), strokeWidth = 3f),
                )
            )
            fitText = String.format(Locale.US, "slope = %.4f   intercept = %.4f   R² = %.4f", slope, intercept, r2)
        } else {
            fitText = "error: " + fitJson.optString("error")
        }
        addSection(container, "最小二乘直线拟合", fitChart, fitText)

        // 2) 滑动平均
        val movChart = ChartView(this)
        var movText = ""
        val movJson = JSONObject(NativeBridge.movingAverage(y, 5.0))
        if (movJson.optBoolean("ok")) {
            val ys = toDoubleArray(movJson.getJSONArray("y"))
            movChart.setSeries(
                listOf(
                    Series(y = y, color = Color.parseColor("#B0BEC5"), strokeWidth = 1.5f),
                    Series(y = ys, color = Color.parseColor("#EF6C00"), strokeWidth = 3f),
                )
            )
            movText = String.format(
                Locale.US,
                "窗口 win = 5，共 %d 个点；y(20) = %.3f → ys(20) = %.3f",
                ys.size, y[19], ys[19]
            )
        } else {
            movText = "error: " + movJson.optString("error")
        }
        addSection(container, "滑动平均平滑", movChart, movText)

        // 3) 异常点检测
        val z = DoubleArray(n) { 50.0 + 2.0 * rng.nextGaussian() }
        z[14] += 25.0
        z[44] -= 30.0
        val outChart = ChartView(this)
        var outText = ""
        val outJson = JSONObject(NativeBridge.detectOutliers(z, 5.0))
        if (outJson.optBoolean("ok")) {
            val idx = toDoubleArray(outJson.getJSONArray("idx"))
            val outVal = toDoubleArray(outJson.getJSONArray("val"))
            outChart.setSeries(
                listOf(
                    Series(
                        y = z,
                        color = Color.parseColor("#78909C"),
                        strokeWidth = 2f,
                        dotRadius = 2.5f,
                    )
                )
            )
            val markers = ArrayList<Pair<Double, Double>>()
            val sb = StringBuilder("MAD 阈值 k = 5，检测到 ${idx.size} 个异常点：")
            for (i in idx.indices) {
                markers.add((idx[i] - 1.0) to outVal[i])
                sb.append(
                    String.format(Locale.US, " (idx=%d, val=%.2f)", idx[i].toInt(), outVal[i])
                )
            }
            outChart.setMarkers(markers)
            outText = sb.toString()
        } else {
            outText = "error: " + outJson.optString("error")
        }
        addSection(container, "MAD 异常点检测", outChart, outText)

        setContentView(scroll)
        setupSystemBars()
    }

    private fun addSection(parent: LinearLayout, title: String, chart: ChartView, result: String) {
        parent.addView(TextView(this).apply {
            text = title
            textSize = 15f
            setTextColor(Color.parseColor("#222222"))
            setTypeface(typeface, Typeface.BOLD)
            setPadding(0, dp(12), 0, dp(4))
        })
        chart.layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(140))
        parent.addView(chart)
        parent.addView(TextView(this).apply {
            text = result
            textSize = 12f
            setTextColor(Color.parseColor("#444444"))
            setPadding(0, dp(6), 0, 0)
        })
    }

    private fun toDoubleArray(arr: JSONArray): DoubleArray =
        DoubleArray(arr.length()) { arr.getDouble(it) }

    private fun setupSystemBars() {
        window.statusBarColor = Color.WHITE
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.insetsController?.setSystemBarsAppearance(
                WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS,
                WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
            )
        } else {
            @Suppress("DEPRECATION")
            window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
        }
    }
}
