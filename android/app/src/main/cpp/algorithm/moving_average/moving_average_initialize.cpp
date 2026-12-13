//
// File: moving_average_initialize.cpp
//
// MATLAB Coder version            : 23.2
// C/C++ source code generated on  : 16-Dec-2026 12:14:18
//

// Include Files
#include "moving_average_initialize.h"
#include "moving_average_data.h"
#include "rt_nonfinite.h"

// Function Definitions
//
// Arguments    : void
// Return Type  : void
//
void moving_average_initialize()
{
  rt_InitInfAndNaN();
  isInitialized_moving_average = true;
}

//
// File trailer for moving_average_initialize.cpp
//
// [EOF]
//
