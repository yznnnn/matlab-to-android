function y = moving_average(x, win)
% 居中滑动平均，win 为窗口长度，边界处自动收缩
% x   : 输入向量
% win : 窗口长度（正整数）
x = x(:);
n = numel(x);
y = zeros(n, 1);
half = floor(win / 2);
for i = 1:n
    lo = max(1, i - half);
    hi = min(n, i + half);
    y(i) = mean(x(lo:hi));
end
end
