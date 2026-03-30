package com.excel.ai.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;
import java.util.Map;

/**
 * 数据模板 - 预定义的业务类型和字段配置
 * 用户可以选择现有模板或创建自定义模板
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DataTemplate {

    /** 模板ID */
    private String templateId;

    /** 模板名称 */
    private String templateName;

    /** 模板类型：电商、SaaS、制造业、医疗等 */
    private String businessType;

    /** 模板描述 */
    private String description;

    /** 支持的字段列表 */
    private List<FieldDefinition> fields;

    /** 列映射规则 */
    private List<ColumnMapping> columnMappings;

    /** 数据预处理规则 */
    private Map<String, DataTransformRule> transformRules;

    /** 是否是预置模板 */
    private boolean isBuiltIn = false;

    /** 使用次数 */
    private int usageCount = 0;

    /** 创建时间 */
    private long createdTime = System.currentTimeMillis();

    /**
     * 字段定义
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FieldDefinition {
        private String fieldName;
        private String fieldType;
        private String description;
        private boolean required;
        private Object defaultValue;
        private String fieldRole; // 角色: amount, income, expense, user, operator, date
    }
}
