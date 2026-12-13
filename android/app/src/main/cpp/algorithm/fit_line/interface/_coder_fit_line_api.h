//
// File: _coder_fit_line_api.h
//
// MATLAB Coder version            : 23.2
// C/C++ source code generated on  : 16-Dec-2026 12:14:07
//

#ifndef _CODER_FIT_LINE_API_H
#define _CODER_FIT_LINE_API_H

// Include Files
#include "coder_array_mex.h"
#include "emlrt.h"
#include "mex.h"
#include "tmwtypes.h"
#include <algorithm>
#include <cstring>

// Variable Declarations
extern emlrtCTX emlrtRootTLSGlobal;
extern emlrtContext emlrtContextGlobal;

// Function Declarations
void fit_line(coder::array<real_T, 1U> *x, coder::array<real_T, 1U> *y,
              real_T *slope, real_T *intercept, real_T *r2);

void fit_line_api(const mxArray *const prhs[2], int32_T nlhs,
                  const mxArray *plhs[3]);

void fit_line_atexit();

void fit_line_initialize();

void fit_line_terminate();

void fit_line_xil_shutdown();

void fit_line_xil_terminate();

#endif
//
// File trailer for _coder_fit_line_api.h
//
// [EOF]
//
