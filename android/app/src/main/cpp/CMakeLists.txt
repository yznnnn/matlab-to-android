cmake_minimum_required(VERSION 3.22.1)
project(dsp_demo CXX)

set(CMAKE_CXX_STANDARD 17)
set(CODEGEN ${CMAKE_CURRENT_SOURCE_DIR}/algorithm)

# MATLAB Coder 生成的 rtwtypes.h 会 include tmwtypes.h，需要 MATLAB 的 extern/include
set(MATLAB_ROOT "C:/Program Files/MATLAB/R2023b" CACHE PATH "MATLAB installation root")

add_library(fit_line STATIC
    ${CODEGEN}/fit_line/fit_line.cpp
    ${CODEGEN}/fit_line/combineVectorElements.cpp
    ${CODEGEN}/fit_line/fit_line_initialize.cpp
    ${CODEGEN}/fit_line/fit_line_terminate.cpp)
target_include_directories(fit_line PUBLIC ${CODEGEN}/fit_line ${MATLAB_ROOT}/extern/include)
set_target_properties(fit_line PROPERTIES POSITION_INDEPENDENT_CODE ON)

add_library(moving_average STATIC
    ${CODEGEN}/moving_average/moving_average.cpp
    ${CODEGEN}/moving_average/moving_average_data.cpp
    ${CODEGEN}/moving_average/moving_average_initialize.cpp
    ${CODEGEN}/moving_average/moving_average_terminate.cpp
    ${CODEGEN}/moving_average/rt_nonfinite.cpp
    ${CODEGEN}/moving_average/rtGetInf.cpp
    ${CODEGEN}/moving_average/rtGetNaN.cpp)
target_include_directories(moving_average PUBLIC ${CODEGEN}/moving_average ${MATLAB_ROOT}/extern/include)
set_target_properties(moving_average PROPERTIES POSITION_INDEPENDENT_CODE ON)

add_library(detect_outliers STATIC
    ${CODEGEN}/detect_outliers/detect_outliers.cpp
    ${CODEGEN}/detect_outliers/detect_outliers_data.cpp
    ${CODEGEN}/detect_outliers/detect_outliers_initialize.cpp
    ${CODEGEN}/detect_outliers/detect_outliers_terminate.cpp
    ${CODEGEN}/detect_outliers/median.cpp
    ${CODEGEN}/detect_outliers/quickselect.cpp
    ${CODEGEN}/detect_outliers/rt_nonfinite.cpp
    ${CODEGEN}/detect_outliers/rtGetInf.cpp
    ${CODEGEN}/detect_outliers/rtGetNaN.cpp)
target_include_directories(detect_outliers PUBLIC ${CODEGEN}/detect_outliers ${MATLAB_ROOT}/extern/include)
set_target_properties(detect_outliers PROPERTIES POSITION_INDEPENDENT_CODE ON)

add_library(native-lib SHARED native-lib.cpp)
target_include_directories(native-lib PRIVATE ${CMAKE_CURRENT_SOURCE_DIR}/third_party)
target_link_libraries(native-lib fit_line moving_average detect_outliers log)
