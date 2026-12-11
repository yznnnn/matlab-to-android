function [slope, intercept, r2] = fit_line(x, y)
% 最小二乘直线拟合 y = slope * x + intercept
% x, y : 等长数值向量
x = x(:);
y = y(:);
mx = mean(x);
my = mean(y);
sxx = sum((x - mx).^2);
sxy = sum((x - mx) .* (y - my));
slope = sxy / sxx;
intercept = my - slope * mx;
res = y - (slope * x + intercept);
ssRes = sum(res.^2);
ssTot = sum((y - my).^2);
r2 = 1 - ssRes / ssTot;
end
