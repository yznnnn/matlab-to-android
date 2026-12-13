#include <jni.h>
#include <string>
#include <vector>
#include <exception>
#include <nlohmann/json.hpp>

#include "fit_line.h"
#include "moving_average.h"
#include "detect_outliers.h"

static coder::array<double, 1U> toCoderArray(JNIEnv* env, jdoubleArray arr) {
    jsize len = env->GetArrayLength(arr);
    std::vector<double> v(len);
    env->GetDoubleArrayRegion(arr, 0, len, v.data());
    return coder::array<double, 1U>(v);
}

static nlohmann::json toJsonArray(const coder::array<double, 1U>& a) {
    nlohmann::json j = nlohmann::json::array();
    for (int i = 0; i < a.size(0); i++) j.push_back(a[i]);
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
Java_com_example_dspdemo_NativeBridge_fitLine(JNIEnv* env, jobject, jdoubleArray x, jdoubleArray y) {
    try {
        jsize nx = env->GetArrayLength(x);
        jsize ny = env->GetArrayLength(y);
        if (nx == 0 || nx != ny) {
            return errorJson(env, "x and y must be non-empty and have the same length");
        }
        auto cx = toCoderArray(env, x);
        auto cy = toCoderArray(env, y);
        double slope = 0.0, intercept = 0.0, r2 = 0.0;
        fit_line(cx, cy, &slope, &intercept, &r2);
        nlohmann::json j;
        j["ok"] = true;
        j["slope"] = slope;
        j["intercept"] = intercept;
        j["r2"] = r2;
        return env->NewStringUTF(j.dump().c_str());
    } catch (const std::exception& e) {
        return errorJson(env, e.what());
    }
}

JNIEXPORT jstring JNICALL
Java_com_example_dspdemo_NativeBridge_movingAverage(JNIEnv* env, jobject, jdoubleArray x, jdouble win) {
    try {
        if (env->GetArrayLength(x) == 0) {
            return errorJson(env, "x is empty");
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
    }
}

JNIEXPORT jstring JNICALL
Java_com_example_dspdemo_NativeBridge_detectOutliers(JNIEnv* env, jobject, jdoubleArray x, jdouble k) {
    try {
        if (env->GetArrayLength(x) == 0) {
            return errorJson(env, "x is empty");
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
    }
}

}
