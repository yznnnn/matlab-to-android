% 数值验证脚本
cd(fileparts(mfilename('fullpath')));

rng(42);
n = 60;
x = (1:n)';
y = 2.5 * x + 1.2 + 3.0 * randn(n, 1);

[slope, intercept, r2] = fit_line(x, y);
fprintf('fit_line   : slope=%.4f intercept=%.4f r2=%.4f\n', slope, intercept, r2);

ys = moving_average(y, 5);
fprintf('moving_avg : y(20)=%.3f ys(20)=%.3f, y(30)=%.3f ys(30)=%.3f\n', ...
    y(20), ys(20), y(30), ys(30));

z = 50 + 2 * randn(n, 1);
z(15) = z(15) + 25;
z(45) = z(45) - 30;
[idx, val] = detect_outliers(z, 5);
fprintf('outliers   : count=%d\n', numel(idx));
for j = 1:numel(idx)
    fprintf('  idx=%d val=%.3f\n', idx(j), val(j));
end
