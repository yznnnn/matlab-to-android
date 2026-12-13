//
// File: moving_average.cpp
//
// MATLAB Coder version            : 23.2
// C/C++ source code generated on  : 16-Dec-2026 12:14:18
//

// Include Files
#include "moving_average.h"
#include "moving_average_data.h"
#include "moving_average_initialize.h"
#include "rt_nonfinite.h"
#include "coder_array.h"
#include "rt_nonfinite.h"
#include <math.h>

// Function Definitions
//
// 居中滑动平均，win 为窗口长度，边界处自动收缩
//  x   : 输入向量
//  win : 窗口长度（正整数）
//
// Arguments    : const coder::array<double, 1U> &x
//                double win
//                coder::array<double, 1U> &y
// Return Type  : void
//
void moving_average(const coder::array<double, 1U> &x, double win,
                    coder::array<double, 1U> &y)
{
  double half;
  int i;
  int n;
  if (!isInitialized_moving_average) {
    moving_average_initialize();
  }
  n = x.size(0);
  y.set_size(x.size(0));
  half = floor(win / 2.0);
  i = x.size(0);
  for (int b_i = 0; b_i < i; b_i++) {
    double hi;
    double lo;
    int i1;
    int i2;
    hi = (static_cast<double>(b_i) + 1.0) - half;
    if ((hi <= 1.0) || rtIsNaN(hi)) {
      lo = 1.0;
    } else {
      lo = hi;
    }
    hi = (static_cast<double>(b_i) + 1.0) + half;
    if ((n <= hi) || rtIsNaN(hi)) {
      hi = n;
    }
    if (lo > hi) {
      i1 = 0;
      i2 = 0;
    } else {
      i1 = static_cast<int>(lo) - 1;
      i2 = static_cast<int>(hi);
    }
    i2 -= i1;
    if (i2 == 0) {
      hi = 0.0;
    } else {
      int firstBlockLength;
      int lastBlockLength;
      int nblocks;
      if (i2 <= 1024) {
        firstBlockLength = i2;
        lastBlockLength = 0;
        nblocks = 1;
      } else {
        firstBlockLength = 1024;
        nblocks = static_cast<int>(static_cast<unsigned int>(i2) >> 10);
        lastBlockLength = i2 - (nblocks << 10);
        if (lastBlockLength > 0) {
          nblocks++;
        } else {
          lastBlockLength = 1024;
        }
      }
      hi = x[i1];
      for (int k = 2; k <= firstBlockLength; k++) {
        hi += x[(i1 + k) - 1];
      }
      for (int ib = 2; ib <= nblocks; ib++) {
        int b_hi;
        firstBlockLength = i1 + ((ib - 1) << 10);
        lo = x[firstBlockLength];
        if (ib == nblocks) {
          b_hi = lastBlockLength;
        } else {
          b_hi = 1024;
        }
        for (int k = 2; k <= b_hi; k++) {
          lo += x[(firstBlockLength + k) - 1];
        }
        hi += lo;
      }
    }
    y[b_i] = hi / (static_cast<double>(i2 - 1) + 1.0);
  }
}

//
// File trailer for moving_average.cpp
//
// [EOF]
//
