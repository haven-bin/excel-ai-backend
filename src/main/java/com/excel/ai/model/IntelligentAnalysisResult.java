package com.excel.ai.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.util.*;

/**
 * 智能分析结果 - 精细化、结构化的分析报告
 * 根据数据类型自动生成最合适的分析维度和统计方式
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class IntelligentAnalysisResult {

    /** 总记录数 */
    private int totalRecords;

    /** 分析时间 */
    private long analysisTime;

    /** 基础统计 */
    private BasicStatistics basicStatistics;

    /** 金额分析（如果存在金额字段） */
    private AmountAnalysis amountAnalysis;

    /** 维度分析集合（按用户、操作员等分组） */
    private Map<String, DimensionAnalysis> dimensionAnalyses;

    /** 时间趋势分析 */
    private TimeSeriesAnalysis timeSeriesAnalysis;

    /** 分类统计 */
    private Map<String, CategoryAnalysis> categoryAnalyses;

    /** 异常和建议 */
    private List<AnalysisInsight> insights;

    /**
     * 基础统计
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BasicStatistics {
        private int totalRecords;
        private int nullRecords;
        private Set<String> allFields;
        private Map<String, String> fieldTypes;
        private long recordsPerSecond; // 处理速度
    }

    /**
     * 金额分析
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AmountAnalysis {
        /** 该分析涉及的字段 */
        private List<String> amountFields;

        /** 全部金额汇总 */
        private BigDecimal totalAmount;

        /** 平均金额 */
        private BigDecimal averageAmount;

        /** 最大单笔 */
        private BigDecimal maxAmount;

        /** 最小单笔 */
        private BigDecimal minAmount;

        /** 金额标准差 */
        private BigDecimal standardDeviation;

        /** 支收分析 */
        private IncomeExpenseAnalysis incomeExpenseAnalysis;

        /** 按用户维度的金额统计 */
        private Map<String, BigDecimal> amountByUser;

        /** 按操作员维度的金额统计 */
        private Map<String, BigDecimal> amountByOperator;

        /** 按分类的金额统计 */
        private Map<String, BigDecimal> amountByCategory;
    }

    /**
     * 收支分析
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class IncomeExpenseAnalysis {
        private BigDecimal totalIncome; // 总收入
        private BigDecimal totalExpense; // 总支出
        private BigDecimal netAmount; // 净额（收入-支出）
        private String balanceStatus; // 状态：盈利/亏损
        private BigDecimal incomeAverageAmount; // 收入平均值
        private BigDecimal expenseAverageAmount; // 支出平均值
    }

    /**
     * 维度分析（按用户、操作员等分组）
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DimensionAnalysis {
        /** 维度名称（user/operator/category等） */
        private String dimensionName;

        /** 维度的不同值及其统计 */
        private Map<String, DimensionValue> values;

        /** 该维度下的总数 */
        private int totalCount;

        /** 该维度下的唯一值数量 */
        private int uniqueCount;
    }

    /**
     * 维度值统计
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DimensionValue {
        private String value; // 维度值
        private int count; // 出现次数
        private BigDecimal percentage; // 百分比
        private BigDecimal totalAmount; // 如果存在金额字段，则统计总额
        private BigDecimal averageAmount;
    }

    /**
     * 时间序列分析
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TimeSeriesAnalysis {
        /** 时间维度字段 */
        private String timeField;

        /** 时间序列数据（日期 -> 统计值） */
        private Map<String, TimeSeriesValue> seriesData;

        /** 最早日期 */
        private String earliestDate;

        /** 最晚日期 */
        private String latestDate;

        /** 数据跨度（天） */
        private long spanDays;

        /** 增长率（当前周期vs上一周期） */
        private BigDecimal growthRate;
    }

    /**
     * 时间序列值
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TimeSeriesValue {
        private String period;
        private int recordCount;
        private BigDecimal totalAmount;
        private BigDecimal averageAmount;
    }

    /**
     * 分类统计
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CategoryAnalysis {
        private String categoryField;
        private Map<String, CategoryValue> categories;
        private int totalCategories;
        private String topCategory;
    }

    /**
     * 分类值
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CategoryValue {
        private String category;
        private int count;
        private BigDecimal percentage;
        private BigDecimal totalAmount;
    }

    /**
     * 分析洞察 - 自动生成的业务建议
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AnalysisInsight {
        private String type; // insight/warning/error
        private String title;
        private String description;
        private String recommendation;
    }
}
