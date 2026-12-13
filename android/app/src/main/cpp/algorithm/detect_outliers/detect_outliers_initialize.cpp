//
// File: detect_outliers_initialize.cpp
//
// MATLAB Coder version            : 23.2
// C/C++ source code generated on  : 16-Dec-2026 12:14:21
//

// Include Files
#include "detect_outliers_initialize.h"
#include "detect_outliers_data.h"
#include "rt_nonfinite.h"

// Function Definitions
//
// Arguments    : void
// Return Type  : void
//
void detect_outliers_initialize()
{
  rt_InitInfAndNaN();
  isInitialized_detect_outliers = true;
}

//
// File trailer for detect_outliers_initialize.cpp
//
// [EOF]
//
