% 数值验证脚本（与 App 侧使用同一组确定性输入数据）
cd(fileparts(mfilename('fullpath')));

n = 60;
t = (1:n)';
x = t;
y = 2.5 * x + 1.2 + 3.0 * sin(1.7 * t + 0.5) + 1.5 * cos(0.63 * t);

[slope, intercept, r2] = fit_line(x, y);
fprintf('fit_line   : slope=%.4f intercept=%.4f r2=%.4f\n', slope, intercept, r2);

ys = moving_average(y, 5);
fprintf('moving_avg : y(20)=%.3f ys(20)=%.3f, y(30)=%.3f ys(30)=%.3f\n', ...
    y(20), ys(20), y(30), ys(30));

z = 50 + 2.0 * sin(2.3 * t) + 1.2 * cos(0.9 * t);
z(15) = z(15) + 25;
z(45) = z(45) - 30;
[idx, val] = detect_outliers(z, 5);
fprintf('outliers   : count=%d\n', numel(idx));
for j = 1:numel(idx)
    fprintf('  idx=%d val=%.3f\n', idx(j), val(j));
end
