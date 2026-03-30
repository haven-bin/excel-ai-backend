package com.excel.ai.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * 字段类型定义 - 智能识别字段的业务含义
 * 根据字段名和数据类型自动推断字段的角色
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FieldType {

    /** 字段名 */
    private String fieldName;

    /** 字段的业务分类 */
    private BusinessCategory category;

    /** 字段的统计方式 */
    private AnalysisType analysisType;

    /** 是否为维度字段（用于分组） */
    private boolean isDimension = false;

    /** 是否为指标字段（用于聚合） */
    private boolean isMetric = false;

    /**
     * 业务分类枚举
     */
    public enum BusinessCategory {
        /** 货币金额 - 需要聚合计算 */
        AMOUNT("amount",
                Arrays.asList("金额", "amount", "price", "费用", "cost", "revenue", "salary", "income", "expense",
                        "payment")),

        /** 用户维度 - 用于分组 */
        USER("user", Arrays.asList("user", "用户", "customer", "客户", "userId", "用户id", "用户ID")),

        /** 操作员/员工维度 - 用于分组 */
        OPERATOR("operator",
                Arrays.asList("operator", "操作员", "employee", "员工", "staff", "handler", "审核人", "operatorId")),

        /** 时间维度 - 用于时间序列分析 */
        TIME("time", Arrays.asList("time", "date", "日期", "时间", "timestamp", "created_at", "updated_at")),

        /** 分类维度 - 用于分类统计 */
        CATEGORY("category", Arrays.asList("category", "分类", "type", "类型", "kind", "status", "状态")),

        /** 地区维度 - 用于地域分布 */
        LOCATION("location", Arrays.asList("region", "地区", "city", "城市", "province", "省份", "area", "location")),

        /** 数量计数 */
        QUANTITY("quantity", Arrays.asList("quantity", "数量", "count", "计数", "num", "amount_count", "order_count")),

        /** 百分比/比例 */
        PERCENTAGE("percentage", Arrays.asList("percentage", "percent", "比例", "rate", "ratio", "conversion")),

        /** 其他 */
        OTHER("other", new HashSet<>());

        private final String code;
        private final java.util.Collection<String> keywords;

        BusinessCategory(String code, java.util.Collection<String> keywords) {
            this.code = code;
            this.keywords = keywords;
        }

        /**
         * 通过字段名智能识别分类
         */
        public static BusinessCategory detect(String fieldName) {
            if (fieldName == null)
                return OTHER;
            String lower = fieldName.toLowerCase();

            for (BusinessCategory category : BusinessCategory.values()) {
                if (category == OTHER)
                    continue;
                for (String keyword : category.keywords) {
                    if (lower.contains(keyword.toLowerCase())) {
                        return category;
                    }
                }
            }
            return OTHER;
        }
    }

    /**
     * 分析方式枚举
     */
    public enum AnalysisType {
        /** 求和 - 用于金额、数量类字段 */
        SUM("sum", "求和"),

        /** 平均值 - 用于金额、数量类字段 */
        AVERAGE("average", "平均值"),

        /** 计数 - 用于统计出现次数 */
        COUNT("count", "计数"),

        /** 去重计数 */
        DISTINCT_COUNT("distinct_count", "唯一计数"),

        /** 最大值 */
        MAX("max", "最大值"),

        /** 最小值 */
        MIN("min", "最小值"),

        /** 分组统计 - 用于维度字段 */
        GROUP_BY("group_by", "分组统计"),

        /** 时间序列 - 用于时间维度 */
        TIME_SERIES("time_series", "时间趋势"),

        /** 占比分析 - 用于百分比类字段 */
        PERCENTAGE("percentage", "占比分析");

        private final String code;
        private final String description;

        AnalysisType(String code, String description) {
            this.code = code;
            this.description = description;
        }

        public String getCode() {
            return code;
        }

        public String getDescription() {
            return description;
        }
    }

    /**
     * 根据字段名和类型自动创建字段类型定义
     */
    public static FieldType autoDetect(String fieldName, Object sampleValue) {
        FieldType fieldType = new FieldType();
        fieldType.setFieldName(fieldName);

        // 识别业务分类
        BusinessCategory category = BusinessCategory.detect(fieldName);
        fieldType.setCategory(category);

        // 根据分类决定分析方式和维度
        switch (category) {
            case AMOUNT:
                fieldType.setAnalysisType(AnalysisType.SUM);
                fieldType.setMetric(true);
                break;
            case QUANTITY:
                fieldType.setAnalysisType(AnalysisType.SUM);
                fieldType.setMetric(true);
                break;
            case USER:
            case OPERATOR:
            case CATEGORY:
            case LOCATION:
                fieldType.setAnalysisType(AnalysisType.GROUP_BY);
                fieldType.setDimension(true);
                break;
            case TIME:
                fieldType.setAnalysisType(AnalysisType.TIME_SERIES);
                fieldType.setDimension(true);
                break;
            case PERCENTAGE:
                fieldType.setAnalysisType(AnalysisType.PERCENTAGE);
                fieldType.setMetric(true);
                break;
            default:
                fieldType.setAnalysisType(AnalysisType.DISTINCT_COUNT);
                break;
        }

        return fieldType;
    }
}
