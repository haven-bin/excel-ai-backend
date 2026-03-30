package com.excel.ai.service;

import com.excel.ai.model.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 通用动态分析服务
 * 支持任意字段结构的数据分析，自动生成适配的分析报告
 */
@Service
@Slf4j
public class DynamicAnalysisService {

    private static final Set<String> INCOME_HINTS = Set.of("income", "revenue", "sale", "sales", "receive", "receivable", "receipt", "refund");
    private static final Set<String> EXPENSE_HINTS = Set.of("expense", "cost", "pay", "payment", "支出", "成本", "费用");
    private static final Set<String> AMOUNT_HINTS = Set.of("amount", "total", "money", "value", "price", "amount_cny", "amt");
    private static final Set<String> USER_HINTS = Set.of("user", "user_id", "userid", "客户", "member", "member_id", "client");
    private static final Set<String> OPERATOR_HINTS = Set.of("operator", "op", "operator_id", "employee", "staff", "admin");

    /**
     * 根据数据和模板进行分析
     */
    public Map<String, Object> analyzeData(
            List<DynamicDataRecord> dataRecords,
            DataTemplate template) {

        Map<String, Object> analysisResult = new LinkedHashMap<>();

        if (dataRecords == null || dataRecords.isEmpty()) {
            return analysisResult;
        }

        // 基础统计
        analysisResult.put("totalRecords", dataRecords.size());
        analysisResult.put("analysisTime", System.currentTimeMillis());

        // 提取所有字段
        Set<String> allFields = dataRecords.stream()
                .flatMap(r -> r.getFields().keySet().stream())
                .collect(Collectors.toSet());

        analysisResult.put("fields", allFields);

        // 执行动态分析
        for (String field : allFields) {
            try {
                Map<String, Object> fieldAnalysis = analyzeField(dataRecords, field);
                analysisResult.put("field_" + field, fieldAnalysis);
            } catch (Exception e) {
                log.warn("字段 {} 分析失败: {}", field, e.getMessage());
            }
        }

        // 执行数值统计
        Map<String, Object> numericStats = analyzeNumericFields(dataRecords, allFields);
        analysisResult.putAll(numericStats);

        // 执行文本统计
        Map<String, Object> textStats = analyzeTextFields(dataRecords, allFields);
        analysisResult.putAll(textStats);

        // 执行业务语义统计（财务、用户、操作员）
        Map<String, Object> semanticStats = analyzeSemanticDimensions(dataRecords, template);
        analysisResult.putAll(semanticStats);

        return analysisResult;
    }

    /**
     * 分析单个字段
     */
    private Map<String, Object> analyzeField(
            List<DynamicDataRecord> dataRecords,
            String fieldName) {

        Map<String, Object> fieldAnalysis = new LinkedHashMap<>();
        fieldAnalysis.put("fieldName", fieldName);

        List<Object> values = dataRecords.stream()
                .map(r -> r.get(fieldName))
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        if (values.isEmpty()) {
            fieldAnalysis.put("type", "empty");
            return fieldAnalysis;
        }

        // 判断字段类型
        Object firstValue = values.get(0);
        if (firstValue instanceof Number) {
            fieldAnalysis.put("type", "numeric");
            fieldAnalysis.putAll(analyzeNumericValues(fieldName, values));
        } else if (firstValue instanceof String) {
            fieldAnalysis.put("type", "text");
            fieldAnalysis.putAll(analyzeTextValues(fieldName, values));
        } else if (firstValue instanceof Date) {
            fieldAnalysis.put("type", "date");
            fieldAnalysis.putAll(analyzeDateValues(fieldName, values));
        } else {
            fieldAnalysis.put("type", "unknown");
        }

        fieldAnalysis.put("nonNullCount", values.size());
        fieldAnalysis.put("nullCount", dataRecords.size() - values.size());

        return fieldAnalysis;
    }

    /**
     * 分析数值字段
     */
    private Map<String, Object> analyzeNumericValues(String fieldName, List<Object> values) {
        Map<String, Object> stats = new LinkedHashMap<>();

        List<BigDecimal> numbers = values.stream()
                .map(v -> {
                    if (v instanceof BigDecimal)
                        return (BigDecimal) v;
                    if (v instanceof Number)
                        return new BigDecimal(((Number) v).doubleValue());
                    try {
                        return new BigDecimal(v.toString());
                    } catch (Exception e) {
                        return null;
                    }
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        if (numbers.isEmpty())
            return stats;

        BigDecimal sum = numbers.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal avg = sum.divide(new BigDecimal(numbers.size()), 2, BigDecimal.ROUND_HALF_UP);
        BigDecimal max = numbers.stream().max(Comparator.naturalOrder()).orElse(BigDecimal.ZERO);
        BigDecimal min = numbers.stream().min(Comparator.naturalOrder()).orElse(BigDecimal.ZERO);

        stats.put("sum", sum);
        stats.put("average", avg);
        stats.put("max", max);
        stats.put("min", min);
        stats.put("count", numbers.size());

        return stats;
    }

    /**
     * 分析文本字段
     */
    private Map<String, Object> analyzeTextValues(String fieldName, List<Object> values) {
        Map<String, Object> stats = new LinkedHashMap<>();

        List<String> texts = values.stream()
                .map(Object::toString)
                .collect(Collectors.toList());

        // 出现频率最高的值
        Map<String, Long> frequency = texts.stream()
                .collect(Collectors.groupingBy(
                        String::toLowerCase,
                        Collectors.counting()));

        // 获取Top 5
        List<Map.Entry<String, Long>> topValues = frequency.entrySet().stream()
                .sorted((e1, e2) -> e2.getValue().compareTo(e1.getValue()))
                .limit(5)
                .collect(Collectors.toList());

        stats.put("uniqueCount", frequency.size());
        stats.put("topValues", topValues.stream()
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue)));

        // 文本长度统计
        DoubleSummaryStatistics lengthStats = texts.stream()
                .mapToDouble(String::length)
                .summaryStatistics();

        stats.put("avgLength", lengthStats.getAverage());
        stats.put("maxLength", lengthStats.getMax());
        stats.put("minLength", lengthStats.getMin());

        return stats;
    }

    /**
     * 业务语义（财务+维度）统计
     */
    private Map<String, Object> analyzeSemanticDimensions(
            List<DynamicDataRecord> dataRecords,
            DataTemplate template) {

        Set<String> allFields = dataRecords.stream()
                .flatMap(r -> r.getFields().keySet().stream())
                .collect(Collectors.toSet());

        // 识别金额字段、收入字段、支出字段
        List<String> incomeFields = findFieldsByHints(allFields, INCOME_HINTS);
        List<String> expenseFields = findFieldsByHints(allFields, EXPENSE_HINTS);
        List<String> amountFields = findFieldsByHints(allFields, AMOUNT_HINTS);

        // 判断金额补充规则
        if (incomeFields.isEmpty() && !amountFields.isEmpty()) {
            incomeFields = amountFields;
        }
        if (expenseFields.isEmpty() && !amountFields.isEmpty()) {
            expenseFields = amountFields;
        }

        Map<String, Object> result = new LinkedHashMap<>();

        result.put("incomeFields", incomeFields);
        result.put("expenseFields", expenseFields);
        result.put("amountFields", amountFields);

        Map<String, Object> financial = analyzeFinancial(dataRecords, incomeFields, expenseFields, amountFields);
        result.put("financial", financial);

        // 用户/操作员维度统计
        List<String> userFields = findFieldsByHints(allFields, USER_HINTS);
        List<String> operatorFields = findFieldsByHints(allFields, OPERATOR_HINTS);

        if (!userFields.isEmpty()) {
            result.put("userDimension", analyzeDimension(dataRecords, userFields, amountFields));
        }

        if (!operatorFields.isEmpty()) {
            result.put("operatorDimension", analyzeDimension(dataRecords, operatorFields, amountFields));
        }

        return result;
    }

    private List<String> findFieldsByHints(Set<String> allFields, Set<String> hints) {
        return allFields.stream()
                .filter(f -> {
                    String key = f.toLowerCase();
                    return hints.stream().anyMatch(key::contains);
                })
                .collect(Collectors.toList());
    }

    private Map<String, Object> analyzeFinancial(
            List<DynamicDataRecord> dataRecords,
            List<String> incomeFields,
            List<String> expenseFields,
            List<String> amountFields) {

        Map<String, Object> result = new LinkedHashMap<>();

        BigDecimal incomeSum = sumFields(dataRecords, incomeFields);
        BigDecimal expenseSum = sumFields(dataRecords, expenseFields);

        if (!incomeFields.isEmpty()) {
            result.put("incomeSum", incomeSum);
            result.put("incomeAvg", averageFields(dataRecords, incomeFields));
        }

        if (!expenseFields.isEmpty()) {
            result.put("expenseSum", expenseSum);
            result.put("expenseAvg", averageFields(dataRecords, expenseFields));
        }

        if (!incomeFields.isEmpty() || !expenseFields.isEmpty()) {
            result.put("balance", incomeSum.subtract(expenseSum));
        } else if (!amountFields.isEmpty()) {
            BigDecimal amountSum = sumFields(dataRecords, amountFields);
            result.put("amountSum", amountSum);
            result.put("amountAvg", averageFields(dataRecords, amountFields));
        }

        return result;
    }

    private BigDecimal sumFields(List<DynamicDataRecord> dataRecords, List<String> fields) {
        if (fields == null || fields.isEmpty()) {
            return BigDecimal.ZERO;
        }
        return dataRecords.stream()
                .flatMap(r -> fields.stream().map(r::get))
                .filter(Objects::nonNull)
                .map(this::toBigDecimal)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal averageFields(List<DynamicDataRecord> dataRecords, List<String> fields) {
        if (fields == null || fields.isEmpty()) {
            return BigDecimal.ZERO;
        }

        List<BigDecimal> values = dataRecords.stream()
                .flatMap(r -> fields.stream().map(r::get))
                .filter(Objects::nonNull)
                .map(this::toBigDecimal)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        if (values.isEmpty()) {
            return BigDecimal.ZERO;
        }
        BigDecimal sum = values.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        return sum.divide(new BigDecimal(values.size()), 2, BigDecimal.ROUND_HALF_UP);
    }

    private BigDecimal toBigDecimal(Object o) {
        if (o == null) {
            return null;
        }
        if (o instanceof BigDecimal) {
            return (BigDecimal) o;
        }
        if (o instanceof Number) {
            return new BigDecimal(((Number) o).doubleValue());
        }
        try {
            return new BigDecimal(o.toString());
        } catch (Exception e) {
            return null;
        }
    }

    private Map<String, Object> analyzeDimension(
            List<DynamicDataRecord> dataRecords,
            List<String> dimensionKeys,
            List<String> amountFields) {

        Map<String, Object> result = new LinkedHashMap<>();

        for (String dimension : dimensionKeys) {
            Map<String, List<DynamicDataRecord>> grouped = dataRecords.stream()
                    .filter(r -> r.get(dimension) != null)
                    .collect(Collectors.groupingBy(r -> r.get(dimension).toString()));

            Map<String, Object> dimensionStats = new LinkedHashMap<>();
            for (Map.Entry<String, List<DynamicDataRecord>> entry : grouped.entrySet()) {
                String key = entry.getKey();
                List<DynamicDataRecord> slice = entry.getValue();

                Map<String, Object> item = new LinkedHashMap<>();
                item.put("recordCount", slice.size());
                if (!amountFields.isEmpty()) {
                    item.put("amountSum", sumFields(slice, amountFields));
                    item.put("amountAvg", averageFields(slice, amountFields));
                }
                dimensionStats.put(key, item);
            }

            result.put(dimension, dimensionStats);
        }

        return result;
    }

    /**
     * 分析日期字段
     */
    private Map<String, Object> analyzeDateValues(String fieldName, List<Object> values) {
        Map<String, Object> stats = new LinkedHashMap<>();

        List<Date> dates = values.stream()
                .map(v -> (Date) v)
                .sorted()
                .collect(Collectors.toList());

        if (!dates.isEmpty()) {
            stats.put("earliest", dates.get(0));
            stats.put("latest", dates.get(dates.size() - 1));
            stats.put("span_days", (dates.get(dates.size() - 1).getTime() -
                    dates.get(0).getTime()) / (1000 * 60 * 60 * 24));
        }

        return stats;
    }

    /**
     * 分析所有数值字段
     */
    private Map<String, Object> analyzeNumericFields(
            List<DynamicDataRecord> dataRecords,
            Set<String> allFields) {

        Map<String, Object> result = new LinkedHashMap<>();

        for (String field : allFields) {
            List<BigDecimal> values = dataRecords.stream()
                    .map(r -> {
                        Object val = r.get(field);
                        if (val instanceof Number) {
                            return new BigDecimal(((Number) val).doubleValue());
                        }
                        if (val instanceof String) {
                            try {
                                return new BigDecimal((String) val);
                            } catch (Exception e) {
                                return null;
                            }
                        }
                        return null;
                    })
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList());

            if (!values.isEmpty()) {
                BigDecimal sum = values.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
                result.put("total_" + field, sum);
            }
        }

        return result;
    }

    /**
     * 分析所有文本字段
     */
    private Map<String, Object> analyzeTextFields(
            List<DynamicDataRecord> dataRecords,
            Set<String> allFields) {

        Map<String, Object> result = new LinkedHashMap<>();

        for (String field : allFields) {
            Set<String> uniqueValues = dataRecords.stream()
                    .map(r -> r.get(field))
                    .filter(Objects::nonNull)
                    .map(Object::toString)
                    .collect(Collectors.toSet());

            if (!uniqueValues.isEmpty()) {
                result.put("unique_" + field, uniqueValues.size());
            }
        }

        return result;
    }
}
