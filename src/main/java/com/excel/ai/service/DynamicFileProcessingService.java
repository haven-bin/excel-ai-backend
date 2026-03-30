package com.excel.ai.service;

import com.excel.ai.model.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 通用动态文件处理服务
 * 支持自定义列映射和数据转换，适配任意格式的Excel/CSV文件
 */
@Service
@Slf4j
public class DynamicFileProcessingService {

    /**
     * 处理Excel文件 - 支持自定义列映射
     */
    public List<DynamicDataRecord> processExcelFile(
            MultipartFile file,
            DataTemplate template) throws IOException {

        List<DynamicDataRecord> records = new ArrayList<>();

        try (InputStream inputStream = file.getInputStream();
                Workbook workbook = new XSSFWorkbook(inputStream)) {

            Sheet sheet = workbook.getSheetAt(0);
            Row headerRow = sheet.getRow(0);

            if (headerRow == null) {
                throw new IllegalArgumentException("Excel文件没有标题行");
            }

            // 获取实际的列映射（自动检测或使用用户提供的）
            Map<Integer, ColumnMapping> columnMappings = buildColumnMappings(headerRow, template);

            // 处理数据行
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null || isEmptyRow(row)) {
                    continue;
                }

                try {
                    DynamicDataRecord record = parseRow(row, columnMappings, template, i);
                    records.add(record);
                } catch (Exception e) {
                    log.warn("第 {} 行数据解析失败: {}", i + 1, e.getMessage());
                    // 根据配置决定是否继续处理
                }
            }
        }

        return records;
    }

    /**
     * 处理CSV文件 - 支持自定义列映射
     */
    public List<DynamicDataRecord> processCsvFile(
            MultipartFile file,
            DataTemplate template) throws IOException {

        List<DynamicDataRecord> records = new ArrayList<>();
        String content = new String(file.getBytes(), "UTF-8");
        String[] lines = content.split("\n");

        if (lines.length < 1) {
            throw new IllegalArgumentException("CSV文件为空");
        }

        // 解析标题行
        String[] headers = parseCSVLine(lines[0]);

        // 构建列映射
        Map<Integer, ColumnMapping> columnMappings = buildColumnMappingsFromHeaders(headers, template);

        // 处理数据行
        for (int i = 1; i < lines.length; i++) {
            if (lines[i].trim().isEmpty()) {
                continue;
            }

            try {
                String[] fields = parseCSVLine(lines[i]);
                DynamicDataRecord record = parseCSVRow(fields, columnMappings, template, i);
                records.add(record);
            } catch (Exception e) {
                log.warn("第 {} 行CSV数据解析失败: {}", i + 1, e.getMessage());
            }
        }

        return records;
    }

    /**
     * 自动检测并构建列映射（智能列匹配）
     */
    private Map<Integer, ColumnMapping> buildColumnMappings(
            Row headerRow,
            DataTemplate template) {

        Map<Integer, ColumnMapping> mappings = new HashMap<>();
        Map<String, ColumnMapping> templateMappings = template.getColumnMappings().stream()
                .collect(Collectors.toMap(ColumnMapping::getSourceColumn, m -> m));

        for (int col = 0; col < headerRow.getLastCellNum(); col++) {
            Cell cell = headerRow.getCell(col);
            if (cell == null)
                continue;

            String columnName = cell.getStringCellValue().trim().toLowerCase();

            // 尝试精确匹配
            ColumnMapping mapping = templateMappings.get(columnName);

            // 如果没有精确匹配，尝试模糊匹配
            if (mapping == null) {
                mapping = templateMappings.values().stream()
                        .filter(m -> m.getSourceColumn().toLowerCase().contains(columnName) ||
                                columnName.contains(m.getSourceColumn().toLowerCase()))
                        .findFirst()
                        .orElse(null);
            }

            // 如果仍无匹配，创建动态映射
            if (mapping == null) {
                mapping = new ColumnMapping();
                mapping.setSourceColumn(columnName);
                mapping.setTargetField(columnName);
                mapping.setDataType("String");
            }

            mappings.put(col, mapping);
        }

        return mappings;
    }

    /**
     * 从CSV标题行构建列映射
     */
    private Map<Integer, ColumnMapping> buildColumnMappingsFromHeaders(
            String[] headers,
            DataTemplate template) {

        Map<Integer, ColumnMapping> mappings = new HashMap<>();
        Map<String, ColumnMapping> templateMappings = template.getColumnMappings().stream()
                .collect(Collectors.toMap(ColumnMapping::getSourceColumn, m -> m));

        for (int i = 0; i < headers.length; i++) {
            String columnName = headers[i].trim().toLowerCase();

            ColumnMapping mapping = templateMappings.getOrDefault(columnName,
                    templateMappings.values().stream()
                            .filter(m -> m.getSourceColumn().toLowerCase().contains(columnName))
                            .findFirst()
                            .orElse(createDynamicMapping(columnName)));

            mappings.put(i, mapping);
        }

        return mappings;
    }

    /**
     * 创建动态映射
     */
    private ColumnMapping createDynamicMapping(String columnName) {
        ColumnMapping mapping = new ColumnMapping();
        mapping.setSourceColumn(columnName);
        mapping.setTargetField(columnName);
        mapping.setDataType("String");
        return mapping;
    }

    /**
     * 解析Excel行
     */
    private DynamicDataRecord parseRow(
            Row row,
            Map<Integer, ColumnMapping> columnMappings,
            DataTemplate template,
            int rowNumber) {

        Map<String, Object> fields = new HashMap<>();

        for (Map.Entry<Integer, ColumnMapping> entry : columnMappings.entrySet()) {
            int colIndex = entry.getKey();
            ColumnMapping mapping = entry.getValue();

            Cell cell = row.getCell(colIndex);
            Object value = getCellValue(cell, mapping.getDataType());

            // 应用数据转换规则
            if (template.getTransformRules() != null &&
                    template.getTransformRules().containsKey(mapping.getTargetField())) {
                value = applyTransformRule(value,
                        template.getTransformRules().get(mapping.getTargetField()));
            }

            // 处理空值
            if (value == null && mapping.getDefaultValue() != null) {
                value = mapping.getDefaultValue();
            }

            fields.put(mapping.getTargetField(), value);
        }

        DynamicDataRecord record = new DynamicDataRecord();
        record.setFields(fields);
        record.setRowNumber(rowNumber);
        return record;
    }

    /**
     * 解析CSV行
     */
    private DynamicDataRecord parseCSVRow(
            String[] fields,
            Map<Integer, ColumnMapping> columnMappings,
            DataTemplate template,
            int rowNumber) {

        Map<String, Object> data = new HashMap<>();

        for (Map.Entry<Integer, ColumnMapping> entry : columnMappings.entrySet()) {
            int colIndex = entry.getKey();
            ColumnMapping mapping = entry.getValue();

            if (colIndex >= fields.length) {
                continue;
            }

            String value = fields[colIndex].trim();
            Object parsedValue = parseValue(value, mapping.getDataType());

            // 应用数据转换规则
            if (template.getTransformRules() != null &&
                    template.getTransformRules().containsKey(mapping.getTargetField())) {
                parsedValue = applyTransformRule(parsedValue,
                        template.getTransformRules().get(mapping.getTargetField()));
            }

            if (parsedValue == null && mapping.getDefaultValue() != null) {
                parsedValue = mapping.getDefaultValue();
            }

            data.put(mapping.getTargetField(), parsedValue);
        }

        DynamicDataRecord record = new DynamicDataRecord();
        record.setFields(data);
        record.setRowNumber(rowNumber);
        return record;
    }

    /**
     * 应用数据转换规则
     */
    private Object applyTransformRule(Object value, DataTransformRule rule) {
        if (value == null) {
            return rule.getDefaultValue();
        }

        try {
            switch (rule.getTransformType()) {
                case "trim":
                    return value.toString().trim();
                case "uppercase":
                    return value.toString().toUpperCase();
                case "lowercase":
                    return value.toString().toLowerCase();
                case "parse_date":
                    return parseDate(value.toString(), (String) rule.getParameters().get("format"));
                case "parse_number":
                    return new BigDecimal(value.toString());
                default:
                    return value;
            }
        } catch (Exception e) {
            if ("throwError".equals(rule.getErrorHandling())) {
                throw new RuntimeException("数据转换失败: " + e.getMessage());
            }
            return rule.getDefaultValue();
        }
    }

    /**
     * 获取Excel单元格值
     */
    private Object getCellValue(Cell cell, String dataType) {
        if (cell == null) {
            return null;
        }

        if (cell.getCellType() == CellType.NUMERIC) {
            if ("Integer".equals(dataType)) {
                return (int) cell.getNumericCellValue();
            } else if ("BigDecimal".equals(dataType)) {
                return new BigDecimal(cell.getNumericCellValue());
            }
            return cell.getNumericCellValue();
        } else if (cell.getCellType() == CellType.STRING) {
            return cell.getStringCellValue();
        } else if (cell.getCellType() == CellType.BOOLEAN) {
            return cell.getBooleanCellValue();
        }

        return null;
    }

    /**
     * 解析字符串值为指定类型
     */
    private Object parseValue(String value, String dataType) {
        if (value == null || value.isEmpty()) {
            return null;
        }

        try {
            if ("Integer".equals(dataType)) {
                return Integer.parseInt(value);
            } else if ("BigDecimal".equals(dataType)) {
                return new BigDecimal(value);
            } else if ("Date".equals(dataType)) {
                return parseDate(value, "yyyy-MM-dd");
            }
        } catch (Exception e) {
            log.warn("值 '{}' 无法转换为 {}: {}", value, dataType, e.getMessage());
        }

        return value;
    }

    /**
     * 解析日期
     */
    private Object parseDate(String dateStr, String format) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat(format != null ? format : "yyyy-MM-dd");
            return sdf.parse(dateStr);
        } catch (Exception e) {
            log.warn("日期解析失败: {} (格式: {})", dateStr, format);
            return null;
        }
    }

    /**
     * 检查行是否为空
     */
    private boolean isEmptyRow(Row row) {
        for (int i = row.getFirstCellNum(); i < row.getLastCellNum(); i++) {
            Cell cell = row.getCell(i);
            if (cell != null && cell.getCellType() != CellType.BLANK) {
                return false;
            }
        }
        return true;
    }

    /**
     * 解析CSV行
     */
    private String[] parseCSVLine(String line) {
        return line.split(",");
    }
}
