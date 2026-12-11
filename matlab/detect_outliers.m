function [outIdx, outVal] = detect_outliers(x, k)
% 基于中位数与 MAD 的异常点检测：|x - median| > k * MAD
% x : 输入向量
% k : 阈值系数（越大越严格）
x = x(:);
n = numel(x);
med = median(x);
madVal = median(abs(x - med));
outIdx = zeros(n, 1);
outVal = zeros(n, 1);
count = 0;
for i = 1:n
    if madVal > 0 && abs(x(i) - med) > k * madVal
        count = count + 1;
        outIdx(count) = i;
        outVal(count) = x(i);
    end
end
outIdx = outIdx(1:count);
outVal = outVal(1:count);
end
