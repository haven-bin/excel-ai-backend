package com.excel.ai.service;

import com.excel.ai.model.*;
import com.excel.ai.model.IntelligentAnalysisResult.DimensionAnalysis;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 智能分析服务 - 精细化、多维度的商业数据分析
 * 自动识别字段类型，生成最合适的分析报告
 */
@Service
@Slf4j
public class IntelligentAnalysisService {

    /**
     * 执行智能分析
     */
    public IntelligentAnalysisResult analyzeIntelligently(
            List<DynamicDataRecord> records,
            DataTemplate template) {

        IntelligentAnalysisResult result = new IntelligentAnalysisResult();
        result.setTotalRecords(records.size());
        result.setAnalysisTime(System.currentTimeMillis());
        result.setDimensionAnalyses(new HashMap<>());
        result.setCategoryAnalyses(new HashMap<>());
        result.setInsights(new ArrayList<>());

        if (records.isEmpty()) {
            return result;
        }

        // 1. 提取所有字段
        Set<String> allFields = records.stream()
                .flatMap(r -> r.getFields().keySet().stream())
                .collect(Collectors.toSet());

        // 2. 自动检测字段类型
        Map<String, FieldType> fieldTypes = new HashMap<>();
        for (String field : allFields) {
            Object sampleValue = records.stream()
                    .map(r -> r.get(field))
                    .filter(Objects::nonNull)
                    .findFirst()
                    .orElse(null);

            FieldType fieldType = FieldType.autoDetect(field, sampleValue);
            fieldTypes.put(field, fieldType);
            log.debug("字段 {} 识别为: {} ({})", field,
                    fieldType.getCategory(), fieldType.getAnalysisType());
        }

        // 3. 基础统计
        result.setBasicStatistics(buildBasicStatistics(records, allFields, fieldTypes));

        // 4. 金额分析（如果存在金额字段）
        List<String> amountFields = fieldTypes.entrySet().stream()
                .filter(e -> e.getValue().getCategory() == FieldType.BusinessCategory.AMOUNT)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());

        if (!amountFields.isEmpty()) {
            result.setAmountAnalysis(buildAmountAnalysis(records, amountFields, fieldTypes));
        }

        // 5. 维度分析（用户、操作员等）
        for (Map.Entry<String, FieldType> entry : fieldTypes.entrySet()) {
            if (entry.getValue().isDimension()) {
                String dimensionField = entry.getKey();
                DimensionAnalysis dimAnalysis = buildDimensionAnalysis(
                        records, dimensionField, amountFields);
                result.getDimensionAnalyses().put(dimensionField, dimAnalysis);
            }
        }

        // 6. 时间序列分析
        String timeField = fieldTypes.entrySet().stream()
                .filter(e -> e.getValue().getCategory() == FieldType.BusinessCategory.TIME)
                .map(Map.Entry::getKey)
                .findFirst()
                .orElse(null);

        if (timeField != null) {
            result.setTimeSeriesAnalysis(buildTimeSeriesAnalysis(records, timeField, amountFields));
        }

        // 7. 分类统计
        for (Map.Entry<String, FieldType> entry : fieldTypes.entrySet()) {
            if (entry.getValue().getCategory() == FieldType.BusinessCategory.CATEGORY) {
                IntelligentAnalysisResult.CategoryAnalysis catAnalysis = buildCategoryAnalysis(records, entry.getKey(),
                        amountFields);
                result.getCategoryAnalyses().put(entry.getKey(), catAnalysis);
            }
        }

        // 8. 生成洞察
        result.setInsights(generateInsights(result, records));

        return result;
    }

    /**
     * 构建基础统计
     */
    private IntelligentAnalysisResult.BasicStatistics buildBasicStatistics(
            List<DynamicDataRecord> records,
            Set<String> allFields,
            Map<String, FieldType> fieldTypes) {

        IntelligentAnalysisResult.BasicStatistics stats = new IntelligentAnalysisResult.BasicStatistics();
        stats.setTotalRecords(records.size());
        stats.setAllFields(allFields);

        Map<String, String> types = new HashMap<>();
        for (Map.Entry<String, FieldType> entry : fieldTypes.entrySet()) {
            types.put(entry.getKey(), entry.getValue().getCategory().name());
        }
        stats.setFieldTypes(types);

        return stats;
    }

    /**
     * 构建金额分析
     */
    private IntelligentAnalysisResult.AmountAnalysis buildAmountAnalysis(
            List<DynamicDataRecord> records,
            List<String> amountFields,
            Map<String, FieldType> fieldTypes) {

        IntelligentAnalysisResult.AmountAnalysis analysis = new IntelligentAnalysisResult.AmountAnalysis();
        analysis.setAmountFields(amountFields);

        // 提取所有金额值
        List<BigDecimal> allAmounts = new ArrayList<>();
        for (String field : amountFields) {
            for (DynamicDataRecord record : records) {
                Object value = record.get(field);
                if (value != null) {
                    BigDecimal amount = parseAmount(value);
                    if (amount != null) {
                        allAmounts.add(amount);
                    }
                }
            }
        }

        if (!allAmounts.isEmpty()) {
            BigDecimal sum = allAmounts.stream()
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            analysis.setTotalAmount(sum);
            analysis.setAverageAmount(sum.divide(
                    new BigDecimal(allAmounts.size()), 2, RoundingMode.HALF_UP));
            analysis.setMaxAmount(allAmounts.stream().max(Comparator.naturalOrder()).orElse(BigDecimal.ZERO));
            analysis.setMinAmount(allAmounts.stream().min(Comparator.naturalOrder()).orElse(BigDecimal.ZERO));

            // 计算标准差
            BigDecimal avg = analysis.getAverageAmount();
            BigDecimal variance = allAmounts.stream()
                    .map(x -> x.subtract(avg).multiply(x.subtract(avg)))
                    .reduce(BigDecimal.ZERO, BigDecimal::add)
                    .divide(new BigDecimal(allAmounts.size()), 2, RoundingMode.HALF_UP);
            analysis.setStandardDeviation(
                    new BigDecimal(Math.sqrt(variance.doubleValue())).setScale(2, RoundingMode.HALF_UP));
        }

        // 支收分析
        analysis.setIncomeExpenseAnalysis(analyzeIncomeExpense(records, amountFields));

        // 按维度统计
        String userField = fieldTypes.entrySet().stream()
                .filter(e -> e.getValue().getCategory() == FieldType.BusinessCategory.USER)
                .map(Map.Entry::getKey)
                .findFirst()
                .orElse(null);

        if (userField != null) {
            analysis.setAmountByUser(sumAmountByDimension(records, amountFields, userField));
        }

        String operatorField = fieldTypes.entrySet().stream()
                .filter(e -> e.getValue().getCategory() == FieldType.BusinessCategory.OPERATOR)
                .map(Map.Entry::getKey)
                .findFirst()
                .orElse(null);

        if (operatorField != null) {
            analysis.setAmountByOperator(sumAmountByDimension(records, amountFields, operatorField));
        }

        return analysis;
    }

    /**
     * 分析支收情况
     */
    private IntelligentAnalysisResult.IncomeExpenseAnalysis analyzeIncomeExpense(
            List<DynamicDataRecord> records,
            List<String> amountFields) {

        IntelligentAnalysisResult.IncomeExpenseAnalysis analysis = new IntelligentAnalysisResult.IncomeExpenseAnalysis();

        BigDecimal totalIncome = BigDecimal.ZERO;
        BigDecimal totalExpense = BigDecimal.ZERO;
        List<BigDecimal> incomeAmounts = new ArrayList<>();
        List<BigDecimal> expenseAmounts = new ArrayList<>();

        for (String field : amountFields) {
            AmountField.AmountType amountType = AmountField.AmountType.detect(field);

            for (DynamicDataRecord record : records) {
                Object value = record.get(field);
                if (value != null) {
                    BigDecimal amount = parseAmount(value);
                    if (amount != null) {
                        if (amountType == AmountField.AmountType.INCOME ||
                                amountType == AmountField.AmountType.UNCLASSIFIED) {
                            totalIncome = totalIncome.add(amount);
                            incomeAmounts.add(amount);
                        } else if (amountType == AmountField.AmountType.EXPENSE) {
                            totalExpense = totalExpense.add(amount);
                            expenseAmounts.add(amount);
                        }
                    }
                }
            }
        }

        analysis.setTotalIncome(totalIncome);
        analysis.setTotalExpense(totalExpense);
        analysis.setNetAmount(totalIncome.subtract(totalExpense));

        // 判断收支平衡状态
        if (totalIncome.compareTo(totalExpense) > 0) {
            analysis.setBalanceStatus("盈利 ✓");
        } else if (totalIncome.compareTo(totalExpense) < 0) {
            analysis.setBalanceStatus("亏损 ✗");
        } else {
            analysis.setBalanceStatus("平衡 =");
        }

        if (!incomeAmounts.isEmpty()) {
            analysis.setIncomeAverageAmount(
                    totalIncome.divide(new BigDecimal(incomeAmounts.size()), 2, RoundingMode.HALF_UP));
        }

        if (!expenseAmounts.isEmpty()) {
            analysis.setExpenseAverageAmount(
                    totalExpense.divide(new BigDecimal(expenseAmounts.size()), 2, RoundingMode.HALF_UP));
        }

        return analysis;
    }

    /**
     * 构建维度分析（按用户、操作员等分组）
     */
    private IntelligentAnalysisResult.DimensionAnalysis buildDimensionAnalysis(
            List<DynamicDataRecord> records,
            String dimensionField,
            List<String> amountFields) {

        IntelligentAnalysisResult.DimensionAnalysis analysis = new IntelligentAnalysisResult.DimensionAnalysis();
        analysis.setDimensionName(dimensionField);
        analysis.setValues(new LinkedHashMap<>());

        // 按维度字段分组
        Map<String, List<DynamicDataRecord>> grouped = records.stream()
                .collect(Collectors.groupingBy(r -> String.valueOf(r.get(dimensionField))));

        analysis.setUniqueCount(grouped.size());
        int totalCount = 0;

        // 计算每个维度值的统计
        for (Map.Entry<String, List<DynamicDataRecord>> entry : grouped.entrySet()) {
            String dimensionValue = entry.getKey();
            List<DynamicDataRecord> dimensionRecords = entry.getValue();

            IntelligentAnalysisResult.DimensionValue value = new IntelligentAnalysisResult.DimensionValue();
            value.setValue(dimensionValue);
            value.setCount(dimensionRecords.size());
            totalCount += dimensionRecords.size();

            // 计算金额统计
            if (!amountFields.isEmpty()) {
                BigDecimal totalAmount = BigDecimal.ZERO;
                int count = 0;
                for (String amountField : amountFields) {
                    for (DynamicDataRecord record : dimensionRecords) {
                        Object v = record.get(amountField);
                        if (v != null) {
                            BigDecimal amount = parseAmount(v);
                            if (amount != null) {
                                totalAmount = totalAmount.add(amount);
                                count++;
                            }
                        }
                    }
                }
                if (count > 0) {
                    value.setTotalAmount(totalAmount);
                    value.setAverageAmount(totalAmount.divide(new BigDecimal(count), 2, RoundingMode.HALF_UP));
                }
            }

            analysis.getValues().put(dimensionValue, value);
        }

        analysis.setTotalCount(totalCount);

        // 计算百分比
        BigDecimal total = new BigDecimal(totalCount);
        for (IntelligentAnalysisResult.DimensionValue v : analysis.getValues().values()) {
            BigDecimal percentage = new BigDecimal(v.getCount())
                    .divide(total, 4, RoundingMode.HALF_UP)
                    .multiply(new BigDecimal(100));
            v.setPercentage(percentage.setScale(2, RoundingMode.HALF_UP));
        }

        return analysis;
    }

    /**
     * 构建时间序列分析
     */
    private IntelligentAnalysisResult.TimeSeriesAnalysis buildTimeSeriesAnalysis(
            List<DynamicDataRecord> records,
            String timeField,
            List<String> amountFields) {

        IntelligentAnalysisResult.TimeSeriesAnalysis analysis = new IntelligentAnalysisResult.TimeSeriesAnalysis();
        analysis.setTimeField(timeField);
        analysis.setSeriesData(new LinkedHashMap<>());

        // 按日期分组
        Map<String, List<DynamicDataRecord>> grouped = records.stream()
                .collect(Collectors.groupingBy(r -> formatDate(r.get(timeField))));

        List<String> sortedDates = grouped.keySet().stream().sorted().collect(Collectors.toList());
        if (!sortedDates.isEmpty()) {
            analysis.setEarliestDate(sortedDates.get(0));
            analysis.setLatestDate(sortedDates.get(sortedDates.size() - 1));
        }

        // 计算每个时间段的统计
        for (String date : sortedDates) {
            IntelligentAnalysisResult.TimeSeriesValue tsValue = new IntelligentAnalysisResult.TimeSeriesValue();
            tsValue.setPeriod(date);

            List<DynamicDataRecord> dateRecords = grouped.get(date);
            tsValue.setRecordCount(dateRecords.size());

            // 计算该时间段的总金额
            BigDecimal totalAmount = BigDecimal.ZERO;
            int count = 0;
            for (String amountField : amountFields) {
                for (DynamicDataRecord record : dateRecords) {
                    Object v = record.get(amountField);
                    if (v != null) {
                        BigDecimal amount = parseAmount(v);
                        if (amount != null) {
                            totalAmount = totalAmount.add(amount);
                            count++;
                        }
                    }
                }
            }

            if (count > 0) {
                tsValue.setTotalAmount(totalAmount);
                tsValue.setAverageAmount(totalAmount.divide(new BigDecimal(count), 2, RoundingMode.HALF_UP));
            }

            analysis.getSeriesData().put(date, tsValue);
        }

        return analysis;
    }

    /**
     * 构建分类统计
     */
    private IntelligentAnalysisResult.CategoryAnalysis buildCategoryAnalysis(
            List<DynamicDataRecord> records,
            String categoryField,
            List<String> amountFields) {

        IntelligentAnalysisResult.CategoryAnalysis analysis = new IntelligentAnalysisResult.CategoryAnalysis();
        analysis.setCategoryField(categoryField);
        analysis.setCategories(new LinkedHashMap<>());

        Map<String, List<DynamicDataRecord>> grouped = records.stream()
                .collect(Collectors.groupingBy(r -> String.valueOf(r.get(categoryField))));

        analysis.setTotalCategories(grouped.size());

        int maxCount = 0;
        String topCategory = null;

        for (Map.Entry<String, List<DynamicDataRecord>> entry : grouped.entrySet()) {
            String category = entry.getKey();
            List<DynamicDataRecord> categoryRecords = entry.getValue();

            IntelligentAnalysisResult.CategoryValue catValue = new IntelligentAnalysisResult.CategoryValue();
            catValue.setCategory(category);
            catValue.setCount(categoryRecords.size());

            if (categoryRecords.size() > maxCount) {
                maxCount = categoryRecords.size();
                topCategory = category;
            }

            analysis.getCategories().put(category, catValue);
        }

        analysis.setTopCategory(topCategory);

        // 计算百分比和金额
        int total = records.size();
        for (IntelligentAnalysisResult.CategoryValue v : analysis.getCategories().values()) {
            BigDecimal percentage = new BigDecimal(v.getCount())
                    .divide(new BigDecimal(total), 4, RoundingMode.HALF_UP)
                    .multiply(new BigDecimal(100));
            v.setPercentage(percentage.setScale(2, RoundingMode.HALF_UP));
        }

        return analysis;
    }

    /**
     * 按维度字段求和金额
     */
    private Map<String, BigDecimal> sumAmountByDimension(
            List<DynamicDataRecord> records,
            List<String> amountFields,
            String dimensionField) {

        Map<String, BigDecimal> result = new LinkedHashMap<>();

        Map<String, List<DynamicDataRecord>> grouped = records.stream()
                .collect(Collectors.groupingBy(r -> String.valueOf(r.get(dimensionField))));

        for (Map.Entry<String, List<DynamicDataRecord>> entry : grouped.entrySet()) {
            String dimensionValue = entry.getKey();
            BigDecimal sum = BigDecimal.ZERO;

            for (String amountField : amountFields) {
                for (DynamicDataRecord record : entry.getValue()) {
                    Object v = record.get(amountField);
                    if (v != null) {
                        BigDecimal amount = parseAmount(v);
                        if (amount != null) {
                            sum = sum.add(amount);
                        }
                    }
                }
            }

            result.put(dimensionValue, sum);
        }

        return result;
    }

    /**
     * 生成分析洞察
     */
    private List<IntelligentAnalysisResult.AnalysisInsight> generateInsights(
            IntelligentAnalysisResult result,
            List<DynamicDataRecord> records) {

        List<IntelligentAnalysisResult.AnalysisInsight> insights = new ArrayList<>();

        // 检查收支情况
        if (result.getAmountAnalysis() != null) {
            IntelligentAnalysisResult.IncomeExpenseAnalysis ie = result.getAmountAnalysis().getIncomeExpenseAnalysis();

            if (ie != null && ie.getTotalExpense().compareTo(ie.getTotalIncome().multiply(new BigDecimal("0.8"))) > 0) {
                IntelligentAnalysisResult.AnalysisInsight insight = new IntelligentAnalysisResult.AnalysisInsight();
                insight.setType("warning");
                insight.setTitle("支出比例过高");
                insight.setDescription(String.format("支出占收入的%.1f%%",
                        ie.getTotalExpense().divide(ie.getTotalIncome(), 2, RoundingMode.HALF_UP)
                                .multiply(new BigDecimal(100))));
                insight.setRecommendation("建议检查支出情况，优化成本结构");
                insights.add(insight);
            }
        }

        // 检查数据质量
        int nullCount = (int) records.stream()
                .flatMap(r -> r.getFields().values().stream())
                .filter(Objects::isNull)
                .count();

        if (nullCount > records.size() * 0.2) {
            IntelligentAnalysisResult.AnalysisInsight insight = new IntelligentAnalysisResult.AnalysisInsight();
            insight.setType("warning");
            insight.setTitle("数据缺失率过高");
            insight.setDescription(String.format("发现%.1f%%的数据缺失",
                    (double) nullCount / (records.size() * 10) * 100));
            insight.setRecommendation("建议检查数据源，补全缺失数据");
            insights.add(insight);
        }

        // 检查数据分布
        if (result.getDimensionAnalyses().containsKey("user")) {
            IntelligentAnalysisResult.DimensionAnalysis userAnalysis = result.getDimensionAnalyses().get("user");

            Optional<IntelligentAnalysisResult.DimensionValue> topUser = userAnalysis.getValues().values()
                    .stream()
                    .max(Comparator.comparingInt(IntelligentAnalysisResult.DimensionValue::getCount));

            if (topUser.isPresent() && topUser.get().getPercentage().compareTo(new BigDecimal("50")) > 0) {
                IntelligentAnalysisResult.AnalysisInsight insight = new IntelligentAnalysisResult.AnalysisInsight();
                insight.setType("insight");
                insight.setTitle("用户分布不均");
                insight.setDescription(String.format("用户 %s 的成交量达到%.1f%%",
                        topUser.get().getValue(), topUser.get().getPercentage()));
                insight.setRecommendation("建议开发新用户或优化平衡策略");
                insights.add(insight);
            }
        }

        return insights;
    }

    /**
     * 解析金额值
     */
    private BigDecimal parseAmount(Object value) {
        try {
            if (value instanceof BigDecimal) {
                return (BigDecimal) value;
            } else if (value instanceof Number) {
                return new BigDecimal(((Number) value).doubleValue());
            } else if (value instanceof String) {
                return new BigDecimal((String) value);
            }
        } catch (Exception e) {
            log.warn("无法解析金额: {}", value);
        }
        return null;
    }

    /**
     * 格式化日期
     */
    private String formatDate(Object value) {
        if (value == null) {
            return "未知";
        }

        if (value instanceof String) {
            return (String) value;
        }

        if (value instanceof Date) {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            return sdf.format((Date) value);
        }

        return value.toString();
    }
}
