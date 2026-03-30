package com.excel.ai.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.Map;

/**
 * 动态数据记录 - 支持任意字段组合
 * 用于存储解析后的通用业务数据
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DynamicDataRecord {

    /** 字段名 -> 字段值的映射 */
    private Map<String, Object> fields;

    /** 原始行号（用于错误追踪） */
    private int rowNumber;

    /** 原始数据（用于调试） */
    private String rawData;

    /**
     * 获取字段值
     */
    public Object get(String fieldName) {
        return fields.get(fieldName);
    }

    /**
     * 设置字段值
     */
    public void set(String fieldName, Object value) {
        fields.put(fieldName, value);
    }

    /**
     * 检查字段是否存在
     */
    public boolean hasField(String fieldName) {
        return fields.containsKey(fieldName);
    }
}
