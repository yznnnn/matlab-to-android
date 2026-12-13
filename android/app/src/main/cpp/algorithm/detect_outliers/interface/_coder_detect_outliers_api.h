//
// File: _coder_detect_outliers_api.h
//
// MATLAB Coder version            : 23.2
// C/C++ source code generated on  : 16-Dec-2026 12:14:21
//

#ifndef _CODER_DETECT_OUTLIERS_API_H
#define _CODER_DETECT_OUTLIERS_API_H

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
void detect_outliers(coder::array<real_T, 1U> *x, real_T k,
                     coder::array<real_T, 1U> *outIdx,
                     coder::array<real_T, 1U> *outVal);

void detect_outliers_api(const mxArray *const prhs[2], int32_T nlhs,
                         const mxArray *plhs[2]);

void detect_outliers_atexit();

void detect_outliers_initialize();

void detect_outliers_terminate();

void detect_outliers_xil_shutdown();

void detect_outliers_xil_terminate();

#endif
//
// File trailer for _coder_detect_outliers_api.h
//
// [EOF]
//
