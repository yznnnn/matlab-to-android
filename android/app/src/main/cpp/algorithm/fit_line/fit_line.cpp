//
// File: fit_line.cpp
//
// MATLAB Coder version            : 23.2
// C/C++ source code generated on  : 16-Dec-2026 12:14:07
//

// Include Files
#include "fit_line.h"
#include "combineVectorElements.h"
#include "coder_array.h"

// Function Declarations
static double binary_expand_op(const coder::array<double, 1U> &in2, double in3,
                               const coder::array<double, 1U> &in4, double in5,
                               const coder::array<double, 1U> &in6);

static double binary_expand_op_1(const coder::array<double, 1U> &in1,
                                 double in2,
                                 const coder::array<double, 1U> &in3);

// Function Definitions
//
// Arguments    : const coder::array<double, 1U> &in2
//                double in3
//                const coder::array<double, 1U> &in4
//                double in5
//                const coder::array<double, 1U> &in6
// Return Type  : double
//
static double binary_expand_op(const coder::array<double, 1U> &in2, double in3,
                               const coder::array<double, 1U> &in4, double in5,
                               const coder::array<double, 1U> &in6)
{
  coder::array<double, 1U> b_in2;
  coder::array<double, 1U> r;
  double varargin_1;
  int loop_ub;
  int stride_0_0;
  int stride_1_0;
  if (in4.size(0) == 1) {
    loop_ub = in2.size(0);
  } else {
    loop_ub = in4.size(0);
  }
  b_in2.set_size(loop_ub);
  stride_0_0 = (in2.size(0) != 1);
  stride_1_0 = (in4.size(0) != 1);
  for (int i = 0; i < loop_ub; i++) {
    b_in2[i] = in2[i * stride_0_0] - (in3 * in4[i * stride_1_0] + in5);
  }
  loop_ub = b_in2.size(0);
  for (int i = 0; i < loop_ub; i++) {
    varargin_1 = b_in2[i];
    b_in2[i] = varargin_1 * varargin_1;
  }
  r.set_size(in6.size(0));
  loop_ub = in6.size(0);
  for (int i = 0; i < loop_ub; i++) {
    varargin_1 = in6[i];
    r[i] = varargin_1 * varargin_1;
  }
  return 1.0 -
         coder::combineVectorElements(b_in2) / coder::combineVectorElements(r);
}

//
// Arguments    : const coder::array<double, 1U> &in1
//                double in2
//                const coder::array<double, 1U> &in3
// Return Type  : double
//
static double binary_expand_op_1(const coder::array<double, 1U> &in1,
                                 double in2,
                                 const coder::array<double, 1U> &in3)
{
  coder::array<double, 1U> b_in1;
  coder::array<double, 1U> r;
  int loop_ub;
  int stride_0_0;
  int stride_1_0;
  if (in3.size(0) == 1) {
    loop_ub = in1.size(0);
  } else {
    loop_ub = in3.size(0);
  }
  b_in1.set_size(loop_ub);
  stride_0_0 = (in1.size(0) != 1);
  stride_1_0 = (in3.size(0) != 1);
  for (int i = 0; i < loop_ub; i++) {
    b_in1[i] = (in1[i * stride_0_0] - in2) * in3[i * stride_1_0];
  }
  r.set_size(in1.size(0));
  loop_ub = in1.size(0);
  for (int i = 0; i < loop_ub; i++) {
    double varargin_1;
    varargin_1 = in1[i] - in2;
    r[i] = varargin_1 * varargin_1;
  }
  return coder::combineVectorElements(b_in1) / coder::combineVectorElements(r);
}

//
// 最小二乘直线拟合 y = slope * x + intercept
//  x, y : 等长数值向量
//
// Arguments    : const coder::array<double, 1U> &x
//                const coder::array<double, 1U> &y
//                double *slope
//                double *intercept
//                double *r2
// Return Type  : void
//
void fit_line(const coder::array<double, 1U> &x,
              const coder::array<double, 1U> &y, double *slope,
              double *intercept, double *r2)
{
  coder::array<double, 1U> b_x;
  coder::array<double, 1U> r;
  coder::array<double, 1U> x_tmp;
  double b_x_tmp;
  double mx;
  double my;
  int loop_ub;
  mx = coder::combineVectorElements(x) / static_cast<double>(x.size(0));
  my = coder::combineVectorElements(y) / static_cast<double>(y.size(0));
  x_tmp.set_size(y.size(0));
  loop_ub = y.size(0);
  for (int i = 0; i < loop_ub; i++) {
    x_tmp[i] = y[i] - my;
  }
  if (x.size(0) == x_tmp.size(0)) {
    b_x.set_size(x.size(0));
    loop_ub = x.size(0);
    r.set_size(x.size(0));
    for (int i = 0; i < loop_ub; i++) {
      b_x_tmp = x[i] - mx;
      b_x[i] = b_x_tmp * x_tmp[i];
      r[i] = b_x_tmp * b_x_tmp;
    }
    *slope =
        coder::combineVectorElements(b_x) / coder::combineVectorElements(r);
  } else {
    *slope = binary_expand_op_1(x, mx, x_tmp);
  }
  *intercept = my - *slope * mx;
  if (y.size(0) == x.size(0)) {
    r.set_size(y.size(0));
    loop_ub = y.size(0);
    for (int i = 0; i < loop_ub; i++) {
      b_x_tmp = y[i] - (*slope * x[i] + *intercept);
      r[i] = b_x_tmp * b_x_tmp;
    }
    loop_ub = x_tmp.size(0);
    for (int i = 0; i < loop_ub; i++) {
      b_x_tmp = x_tmp[i];
      x_tmp[i] = b_x_tmp * b_x_tmp;
    }
    *r2 = 1.0 -
          coder::combineVectorElements(r) / coder::combineVectorElements(x_tmp);
  } else {
    *r2 = binary_expand_op(y, *slope, x, *intercept, x_tmp);
  }
}

//
// File trailer for fit_line.cpp
//
// [EOF]
//
