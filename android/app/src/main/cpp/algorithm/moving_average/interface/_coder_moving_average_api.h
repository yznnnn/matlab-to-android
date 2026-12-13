//
// File: _coder_moving_average_api.h
//
// MATLAB Coder version            : 23.2
// C/C++ source code generated on  : 16-Dec-2026 12:14:18
//

#ifndef _CODER_MOVING_AVERAGE_API_H
#define _CODER_MOVING_AVERAGE_API_H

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
void moving_average(coder::array<real_T, 1U> *x, real_T win,
                    coder::array<real_T, 1U> *y);

void moving_average_api(const mxArray *const prhs[2], const mxArray **plhs);

void moving_average_atexit();

void moving_average_initialize();

void moving_average_terminate();

void moving_average_xil_shutdown();

void moving_average_xil_terminate();

#endif
//
// File trailer for _coder_moving_average_api.h
//
// [EOF]
//
