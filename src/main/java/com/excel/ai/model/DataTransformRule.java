package com.excel.ai.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.Map;

/**
 * 数据转换规则 - 定义如何将原始数据转换为标准格式
 * 支持清洗、转换、计算等操作
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DataTransformRule {

    /** 规则ID */
    private String ruleId;

    /** 源字段 */
    private String sourceField;

    /** 目标字段 */
    private String targetField;

    /** 转换类型 */
    private String transformType; // trim, uppercase, lowercase, parse_date, parse_number, regex, custom

    /** 转换参数 */
    private Map<String, Object> parameters;

    /** 是否可选 */
    private boolean optional = true;

    /** 转换失败的处理方式 */
    private String errorHandling; // skip, useDefault, throwError

    /** 默认值 */
    private Object defaultValue;
}
