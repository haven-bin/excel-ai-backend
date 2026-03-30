package com.excel.ai.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.util.*;

/**
 * 分析结果模型
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AnalysisResult {
    // 基本统计
    private Integer totalOrders;
    private BigDecimal totalAmount;
    private BigDecimal averageOrderValue;
    private Integer totalUsers;
    private BigDecimal totalDiscount;

    // 用户分析
    private Integer activeUsers;
    private Map<String, Integer> userSegmentation; // 用户分层：高价值、中等、低价值
    private Double userRetentionRate;
    private BigDecimal totalUserSpending;

    // 销售统计
    private Map<String, BigDecimal> categorySales;
    private Map<String, Integer> categoryOrderCount;
    private String topCategory;
    private BigDecimal topCategorySales;

    // 地域分析
    private Map<String, BigDecimal> regionalSales;
    private String topRegion;

    // 支付方式分析
    private Map<String, Integer> paymentMethodCount;
    private String preferredPaymentMethod;

    // 时间分析
    private Map<String, Integer> dailyOrderTrend; // 日期 -> 订单数
    private Map<String, BigDecimal> dailySalesTrend; // 日期 -> 销售额

    // 增长率分析
    private Double weekOverWeekGrowth;
    private Double monthOverMonthGrowth;

    // AI生成的分析建议
    private String aiInsights;
    private List<String> recommendations;
}
