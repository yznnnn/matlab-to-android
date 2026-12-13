//
// File: detect_outliers.cpp
//
// MATLAB Coder version            : 23.2
// C/C++ source code generated on  : 16-Dec-2026 12:14:21
//

// Include Files
#include "detect_outliers.h"
#include "detect_outliers_data.h"
#include "detect_outliers_initialize.h"
#include "median.h"
#include "rt_nonfinite.h"
#include "coder_array.h"
#include <math.h>

// Function Definitions
//
// 基于中位数与 MAD 的异常点检测：|x - median| > k * MAD
//  x : 输入向量
//  k : 阈值系数（越大越严格）
//
// Arguments    : const coder::array<double, 1U> &x
//                double k
//                coder::array<double, 1U> &outIdx
//                coder::array<double, 1U> &outVal
// Return Type  : void
//
void detect_outliers(const coder::array<double, 1U> &x, double k,
                     coder::array<double, 1U> &outIdx,
                     coder::array<double, 1U> &outVal)
{
  coder::array<double, 1U> b_x;
  coder::array<double, 1U> y;
  double madVal;
  double med;
  int b_k;
  unsigned int count;
  int nx;
  if (!isInitialized_detect_outliers) {
    detect_outliers_initialize();
  }
  med = coder::median(x);
  b_x.set_size(x.size(0));
  nx = x.size(0);
  for (b_k = 0; b_k < nx; b_k++) {
    b_x[b_k] = x[b_k] - med;
  }
  nx = b_x.size(0);
  y.set_size(b_x.size(0));
  for (b_k = 0; b_k < nx; b_k++) {
    y[b_k] = fabs(b_x[b_k]);
  }
  madVal = coder::median(y);
  outIdx.set_size(x.size(0));
  nx = x.size(0);
  outVal.set_size(x.size(0));
  for (b_k = 0; b_k < nx; b_k++) {
    outIdx[b_k] = 0.0;
    outVal[b_k] = 0.0;
  }
  count = 0U;
  b_k = x.size(0);
  for (nx = 0; nx < b_k; nx++) {
    if ((madVal > 0.0) && (fabs(x[nx] - med) > k * madVal)) {
      count++;
      outIdx[static_cast<int>(count) - 1] = static_cast<double>(nx) + 1.0;
      outVal[static_cast<int>(count) - 1] = x[nx];
    }
  }
  if (static_cast<int>(count) < 1) {
    b_k = 0;
  } else {
    b_k = static_cast<int>(count);
  }
  outIdx.set_size(b_k);
  outVal.set_size(b_k);
}

//
// File trailer for detect_outliers.cpp
//
// [EOF]
//
