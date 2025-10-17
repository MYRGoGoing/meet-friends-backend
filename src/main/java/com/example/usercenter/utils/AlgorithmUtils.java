package com.example.usercenter.utils;

import java.util.List;

/**
 * 算法工具类测试
 */
public class AlgorithmUtils {
    /**
     * 编辑距离算法 用于计算两个最相似的两个字符串
     * @param tagList1
     * @param tagList2
     * @return
     */
    public static int computeLevenshteinDistance(List<String> tagList1, List<String> tagList2) {
        int len1 = tagList1.size();
        int len2 = tagList2.size();

        // 创建一个二维数组来存储中间结果
        int[][] dp = new int[len1 + 1][len2 + 1];

        // 初始化边界条件
        for (int i = 0; i <= len1; i++) {
            dp[i][0] = i; // 将str1转换为空字符串需要i次删除操作
        }
        for (int j = 0; j <= len2; j++) {
            dp[0][j] = j; // 将空字符串转换为str2需要j次插入操作
        }

        // 填充dp表
        for (int i = 1; i <= len1; i++) {
            for (int j = 1; j <= len2; j++) {
                int cost = (tagList1.get(i - 1).equals(tagList2.get(j - 1))) ? 0 : 1;
                dp[i][j] = Math.min(dp[i - 1][j] + 1,       // 删除操作
                        Math.min(dp[i][j - 1] + 1, // 插入操作
                                dp[i - 1][j - 1] + cost)); // 替换操作
            }
        }

        // 返回str1转换为str2所需的编辑距离
        return dp[len1][len2];
    }
}
