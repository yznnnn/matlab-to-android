package com.example.dspdemo

object NativeBridge {
    init {
        System.loadLibrary("native-lib")
    }

    external fun fitLine(x: DoubleArray, y: DoubleArray): String
    external fun movingAverage(x: DoubleArray, win: Double): String
    external fun detectOutliers(x: DoubleArray, k: Double): String
}
