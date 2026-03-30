package com.excel.ai.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 列映射配置 - 用户自定义Excel列与系统字段的映射
 * 用于支持不同格式的Excel文件
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ColumnMapping {

    /** Excel中的列名或列号 */
    private String sourceColumn;

    /** 映射到的系统字段名 */
    private String targetField;

    /** 字段数据类型 */
    private String dataType; // String, BigDecimal, Integer, Date

    /** 是否为必需字段 */
    private boolean required = false;

    /** 默认值 */
    private String defaultValue;

    /** 字段描述 */
    private String description;
}
