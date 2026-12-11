% 生成三个算法的 C++ 源码到 Android 工程
cd(fileparts(mfilename('fullpath')));

cfg = coder.config('lib');
cfg.TargetLang = 'C++';
cfg.GenCodeOnly = true;
cfg.GenerateMakefile = false;
cfg.EnableAutoParallelization = false;

argsTwoVec = {coder.typeof(0, [Inf 1]), coder.typeof(0, [Inf 1])};
argsVecScalar = {coder.typeof(0, [Inf 1]), 0};

codegen fit_line        -args argsTwoVec    -config cfg -d ../android/app/src/main/cpp/algorithm/fit_line
codegen moving_average  -args argsVecScalar -config cfg -d ../android/app/src/main/cpp/algorithm/moving_average
codegen detect_outliers -args argsVecScalar -config cfg -d ../android/app/src/main/cpp/algorithm/detect_outliers
