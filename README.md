# matlab-to-android

MATLAB Coder → NDK/JNI Android 示例工程

用三个小的数据分析算法演示完整链路：MATLAB 函数 → MATLAB Coder 生成 C++ 源码 → Android NDK/CMake 编译为静态库并链接进 `libnative-lib.so` → JNI 桥接 → Kotlin 调用并绘图展示。

## 运行效果

<img src="docs/screenshot.png" alt="真机运行效果" width="340">

## 目录结构

```
matlab/                     MATLAB 函数与验证/代码生成脚本
  fit_line.m                最小二乘直线拟合
  moving_average.m          居中滑动平均
  detect_outliers.m         基于中位数与 MAD 的异常点检测
  check_toolbox.m           数值验证脚本
  codegen_toolbox.m         代码生成脚本（输出到 android 工程）
android/                    最小 Android 工程
  app/src/main/cpp/algorithm/   MATLAB Coder 生成的 C++ 源码（生成产物，勿手改）
  app/src/main/cpp/native-lib.cpp  JNI 桥接层
  app/src/main/java/com/example/dspdemo/NativeBridge.kt  Kotlin JNI 声明
  app/src/main/java/com/example/dspdemo/MainActivity.kt  单页演示界面
  app/src/main/java/com/example/dspdemo/ChartView.kt     自绘折线图控件
docs/screenshot.png         真机运行截图
```

## 环境要求

- MATLAB R2023b（MATLAB Coder 23.2），需要许可证
- Android SDK（compileSdk 36.1）、NDK 28.2.13676358、CMake 3.22.1
- JDK 21（Gradle 9.3.1，AGP 9.1.0）

## 构建与运行

1. 若本机 MATLAB 不在默认路径，修改 `android/app/src/main/cpp/CMakeLists.txt` 中的 `MATLAB_ROOT`（CMake 缓存变量，也可通过 `-DMATLAB_ROOT=<路径>` 覆盖）。
   生成的 `rtwtypes.h` 会 `#include "tmwtypes.h"`，构建 Android 工程时需要 MATLAB 安装目录下的 `extern/include/tmwtypes.h`（仓库不包含 MathWorks 专有头文件）。
2. 编译 Debug APK：

   ```bash
   cd android
   ./gradlew assembleDebug
   ```

3. 安装到已连接的 Android 设备（`arm64-v8a`）：

   ```bash
   adb install -r app/build/outputs/apk/debug/app-debug.apk
   ```

> 部分国产 ROM（如小米 HyperOS）需要在开发者选项中打开「USB 安装」并确认弹窗。

## 重新生成 C++ 源码

如果修改了 `matlab/` 下的函数，用 MATLAB 打开该目录后运行：

```matlab
run('check_toolbox.m')     % 数值验证
run('codegen_toolbox.m')   % 重新生成 C++ 到你 android/app/src/main/cpp/algorithm/
```

需要 MATLAB Coder 许可证，并确保本机已配置好 MATLAB 和对应工具箱。

## 说明

- `app/src/main/cpp/third_party/nlohmann/json.hpp` 为 [nlohmann/json](https://github.com/nlohmann/json) 单头文件库（MIT License），用于 JNI 层返回 JSON 字符串。
- App 与 `check_toolbox.m` 使用同一组确定性公式构造输入数据，界面上的拟合参数、平滑示例值和异常点与 MATLAB 输出一致（按显示精度）。
