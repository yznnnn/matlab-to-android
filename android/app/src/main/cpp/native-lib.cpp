#include <jni.h>
#include <cmath>
#include <string>
#include <vector>
#include <exception>
#include <nlohmann/json.hpp>

#include "fit_line.h"
#include "moving_average.h"
#include "detect_outliers.h"

static double sane(double v) {
    return std::isfinite(v) ? v : 0.0;
}

static coder::array<double, 1U> toCoderArray(JNIEnv* env, jdoubleArray arr) {
    jsize len = env->GetArrayLength(arr);
    std::vector<double> v(len);
    env->GetDoubleArrayRegion(arr, 0, len, v.data());
    return coder::array<double, 1U>(v);
}

static nlohmann::json toJsonArray(const coder::array<double, 1U>& a) {
    nlohmann::json j = nlohmann::json::array();
    for (int i = 0; i < a.size(0); i++) j.push_back(sane(a[i]));
    return j;
}

static jstring errorJson(JNIEnv* env, const std::string& msg) {
    nlohmann::json j;
    j["ok"] = false;
    j["error"] = msg;
    return env->NewStringUTF(j.dump().c_str());
}

extern "C" {

JNIEXPORT jstring JNICALL
Java_com_example_dspdemo_NativeBridge_nativeFitLine(JNIEnv* env, jobject, jdoubleArray x, jdoubleArray y) {
    try {
        jsize nx = env->GetArrayLength(x);
        jsize ny = env->GetArrayLength(y);
        if (nx < 2 || nx != ny) {
            return errorJson(env, "x and y must have the same length and at least 2 points");
        }
        auto cx = toCoderArray(env, x);
        auto cy = toCoderArray(env, y);
        double slope = 0.0, intercept = 0.0, r2 = 0.0;
        fit_line(cx, cy, &slope, &intercept, &r2);
        if (!std::isfinite(slope) || !std::isfinite(intercept) || !std::isfinite(r2)) {
            return errorJson(env, "fit failed: x must contain at least two distinct values");
        }
        nlohmann::json j;
        j["ok"] = true;
        j["slope"] = slope;
        j["intercept"] = intercept;
        j["r2"] = r2;
        return env->NewStringUTF(j.dump().c_str());
    } catch (const std::exception& e) {
        return errorJson(env, e.what());
    } catch (...) {
        return errorJson(env, "unknown native exception");
    }
}

JNIEXPORT jstring JNICALL
Java_com_example_dspdemo_NativeBridge_nativeMovingAverage(JNIEnv* env, jobject, jdoubleArray x, jdouble win) {
    try {
        if (env->GetArrayLength(x) == 0) {
            return errorJson(env, "x is empty");
        }
        if (!std::isfinite(win) || win < 1.0) {
            return errorJson(env, "win must be >= 1");
        }
        auto cx = toCoderArray(env, x);
        coder::array<double, 1U> y;
        moving_average(cx, win, y);
        nlohmann::json j;
        j["ok"] = true;
        j["y"] = toJsonArray(y);
        return env->NewStringUTF(j.dump().c_str());
    } catch (const std::exception& e) {
        return errorJson(env, e.what());
    } catch (...) {
        return errorJson(env, "unknown native exception");
    }
}

JNIEXPORT jstring JNICALL
Java_com_example_dspdemo_NativeBridge_nativeDetectOutliers(JNIEnv* env, jobject, jdoubleArray x, jdouble k) {
    try {
        if (env->GetArrayLength(x) == 0) {
            return errorJson(env, "x is empty");
        }
        if (!std::isfinite(k) || k < 0.0) {
            return errorJson(env, "k must be non-negative");
        }
        auto cx = toCoderArray(env, x);
        coder::array<double, 1U> idx, val;
        detect_outliers(cx, k, idx, val);
        nlohmann::json j;
        j["ok"] = true;
        j["idx"] = toJsonArray(idx);
        j["val"] = toJsonArray(val);
        return env->NewStringUTF(j.dump().c_str());
    } catch (const std::exception& e) {
        return errorJson(env, e.what());
    } catch (...) {
        return errorJson(env, "unknown native exception");
    }
}

}
