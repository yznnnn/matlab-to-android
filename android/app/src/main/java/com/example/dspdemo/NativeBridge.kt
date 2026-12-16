package com.example.dspdemo

import org.json.JSONObject

object NativeBridge {
    init {
        try {
            System.loadLibrary("native-lib")
        } catch (t: Throwable) {
            // 加载失败不在单例初始化时抛出，调用时由 safeCall 转成错误 JSON
        }
    }

    private external fun nativeFitLine(x: DoubleArray, y: DoubleArray): String
    private external fun nativeMovingAverage(x: DoubleArray, win: Double): String
    private external fun nativeDetectOutliers(x: DoubleArray, k: Double): String

    fun fitLine(x: DoubleArray, y: DoubleArray): String = safeCall { nativeFitLine(x, y) }
    fun movingAverage(x: DoubleArray, win: Double): String = safeCall { nativeMovingAverage(x, win) }
    fun detectOutliers(x: DoubleArray, k: Double): String = safeCall { nativeDetectOutliers(x, k) }

    private inline fun safeCall(block: () -> String): String =
        try {
            block()
        } catch (t: Throwable) {
            JSONObject()
                .put("ok", false)
                .put("error", t.message ?: t.javaClass.simpleName)
                .toString()
        }
}
