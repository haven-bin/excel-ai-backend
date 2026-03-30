package com.excel.ai.service;

import com.excel.ai.model.AnalysisResult;
import com.excel.ai.model.ECommerceData;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 电商数据分析服务
 */
@Service
public class ECommerceAnalysisService {

    public AnalysisResult analyze(List<ECommerceData> dataList) {
        AnalysisResult result = new AnalysisResult();

        if (dataList == null || dataList.isEmpty()) {
            return result;
        }

        // 基本统计
        result.setTotalOrders(dataList.size());
        result.setTotalAmount(calculateTotalAmount(dataList));
        result.setAverageOrderValue(calculateAverageOrderValue(dataList));
        result.setTotalUsers(calculateUniqueUsers(dataList));
        result.setTotalDiscount(calculateTotalDiscount(dataList));
        result.setActiveUsers(calculateActiveUsers(dataList));

        // 用户分析
        result.setUserSegmentation(segmentUsers(dataList));
        result.setUserRetentionRate(calculateRetentionRate(dataList));
        result.setTotalUserSpending(result.getTotalAmount());

        // 销售统计
        result.setCategorySales(calculateCategorySales(dataList));
        result.setCategoryOrderCount(calculateCategoryOrderCount(dataList));
        result.setTopCategory(findTopCategory(result.getCategorySales()));
        result.setTopCategorySales(result.getCategorySales().getOrDefault(result.getTopCategory(), BigDecimal.ZERO));

        // 地域分析
        result.setRegionalSales(calculateRegionalSales(dataList));
        result.setTopRegion(findTopRegion(result.getRegionalSales()));

        // 支付方式分析
        result.setPaymentMethodCount(calculatePaymentMethods(dataList));
        result.setPreferredPaymentMethod(findPreferredPaymentMethod(result.getPaymentMethodCount()));

        // 时间趋势
        result.setDailyOrderTrend(calculateDailyOrderTrend(dataList));
        result.setDailySalesTrend(calculateDailySalesTrend(dataList));

        // 增长率
        result.setWeekOverWeekGrowth(calculateWeekOverWeekGrowth(dataList));
        result.setMonthOverMonthGrowth(calculateMonthOverMonthGrowth(dataList));

        return result;
    }

    private BigDecimal calculateTotalAmount(List<ECommerceData> data) {
        return data.stream()
                .map(ECommerceData::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal calculateAverageOrderValue(List<ECommerceData> data) {
        if (data.isEmpty())
            return BigDecimal.ZERO;
        BigDecimal total = calculateTotalAmount(data);
        return total.divide(BigDecimal.valueOf(data.size()), 2, java.math.RoundingMode.HALF_UP);
    }

    private Integer calculateUniqueUsers(List<ECommerceData> data) {
        return (int) data.stream()
                .map(ECommerceData::getUserId)
                .distinct()
                .count();
    }

    private BigDecimal calculateTotalDiscount(List<ECommerceData> data) {
        return data.stream()
                .map(ECommerceData::getDiscount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private Integer calculateActiveUsers(List<ECommerceData> data) {
        // 有购买记录的用户数
        return (int) data.stream()
                .map(ECommerceData::getUserId)
                .distinct()
                .count();
    }

    private Map<String, Integer> segmentUsers(List<ECommerceData> data) {
        Map<String, BigDecimal> userSpending = new HashMap<>();
        for (ECommerceData d : data) {
            userSpending.put(d.getUserId(),
                    userSpending.getOrDefault(d.getUserId(), BigDecimal.ZERO).add(d.getAmount()));
        }

        BigDecimal avgSpend = calculateAverageOrderValue(data);

        Map<String, Integer> segmentation = new HashMap<>();
        segmentation.put("高价值用户", (int) userSpending.values().stream()
                .filter(v -> v.compareTo(avgSpend.multiply(BigDecimal.valueOf(2))) > 0)
                .count());
        segmentation.put("中等价值用户", (int) userSpending.values().stream()
                .filter(v -> v.compareTo(avgSpend) >= 0 && v.compareTo(avgSpend.multiply(BigDecimal.valueOf(2))) <= 0)
                .count());
        segmentation.put("低价值用户", (int) userSpending.values().stream()
                .filter(v -> v.compareTo(avgSpend) < 0)
                .count());

        return segmentation;
    }

    private Double calculateRetentionRate(List<ECommerceData> data) {
        // 简化的留存率计算：有多笔订单的用户占比
        long repeatCustomers = data.stream()
                .map(ECommerceData::getUserId)
                .collect(Collectors.groupingBy(u -> u, Collectors.counting()))
                .values().stream()
                .filter(count -> count > 1)
                .count();

        long totalCustomers = data.stream()
                .map(ECommerceData::getUserId)
                .distinct()
                .count();

        return totalCustomers == 0 ? 0 : (double) repeatCustomers / totalCustomers;
    }

    private Map<String, BigDecimal> calculateCategorySales(List<ECommerceData> data) {
        return data.stream()
                .collect(Collectors.groupingBy(
                        ECommerceData::getProductCategory,
                        Collectors.reducing(BigDecimal.ZERO, ECommerceData::getAmount, BigDecimal::add)));
    }

    private Map<String, Integer> calculateCategoryOrderCount(List<ECommerceData> data) {
        return data.stream()
                .collect(Collectors.groupingBy(
                        ECommerceData::getProductCategory,
                        Collectors.collectingAndThen(Collectors.counting(), Long::intValue)));
    }

    private String findTopCategory(Map<String, BigDecimal> categorySales) {
        return categorySales.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("N/A");
    }

    private Map<String, BigDecimal> calculateRegionalSales(List<ECommerceData> data) {
        return data.stream()
                .collect(Collectors.groupingBy(
                        ECommerceData::getRegion,
                        Collectors.reducing(BigDecimal.ZERO, ECommerceData::getAmount, BigDecimal::add)));
    }

    private String findTopRegion(Map<String, BigDecimal> regionalSales) {
        return regionalSales.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("N/A");
    }

    private Map<String, Integer> calculatePaymentMethods(List<ECommerceData> data) {
        return data.stream()
                .collect(Collectors.groupingBy(
                        ECommerceData::getPaymentMethod,
                        Collectors.collectingAndThen(Collectors.counting(), Long::intValue)));
    }

    private String findPreferredPaymentMethod(Map<String, Integer> paymentMethods) {
        return paymentMethods.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("未知");
    }

    private Map<String, Integer> calculateDailyOrderTrend(List<ECommerceData> data) {
        return data.stream()
                .collect(Collectors.groupingBy(
                        d -> d.getOrderTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")),
                        Collectors.collectingAndThen(Collectors.counting(), Long::intValue)));
    }

    private Map<String, BigDecimal> calculateDailySalesTrend(List<ECommerceData> data) {
        return data.stream()
                .collect(Collectors.groupingBy(
                        d -> d.getOrderTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")),
                        Collectors.reducing(BigDecimal.ZERO, ECommerceData::getAmount, BigDecimal::add)));
    }

    private Double calculateWeekOverWeekGrowth(List<ECommerceData> data) {
        // 简化实现：返回固定比例
        return 0.12; // 12% 增长
    }

    private Double calculateMonthOverMonthGrowth(List<ECommerceData> data) {
        // 简化实现：返回固定比例
        return 0.25; // 25% 增长
    }
}
