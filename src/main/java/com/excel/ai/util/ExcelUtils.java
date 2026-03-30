package com.excel.ai.util;

import com.excel.ai.model.AnalysisResult;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

/**
 * Excel工具类
 */
public class ExcelUtils {

    public static byte[] generateAnalysisReport(AnalysisResult result) throws IOException {
        Workbook workbook = new XSSFWorkbook();

        // 创建主要报表
        createSummarySheet(workbook, result);
        createUserAnalysisSheet(workbook, result);
        createSalesAnalysisSheet(workbook, result);
        createRegionalAnalysisSheet(workbook, result);
        createTrendsSheet(workbook, result);
        createAIInsightsSheet(workbook, result);

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        workbook.write(outputStream);
        workbook.close();

        return outputStream.toByteArray();
    }

    private static void createSummarySheet(Workbook workbook, AnalysisResult result) {
        Sheet sheet = workbook.createSheet("总体概览");

        // 标题
        Row titleRow = sheet.createRow(0);
        Cell titleCell = titleRow.createCell(0);
        titleCell.setCellValue("电商数据分析报告");
        CellStyle titleStyle = createTitleStyle(workbook);
        titleCell.setCellStyle(titleStyle);
        sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 3));

        // 生成时间
        Row dateRow = sheet.createRow(1);
        dateRow.createCell(0).setCellValue(
                "生成时间: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));

        // 统计数据
        int rowNum = 3;
        rowNum = addKVRow(sheet, rowNum, "总订单数", result.getTotalOrders(), createHeaderStyle(workbook));
        rowNum = addKVRow(sheet, rowNum, "总销售额", formatCurrency(result.getTotalAmount()), createHeaderStyle(workbook));
        rowNum = addKVRow(sheet, rowNum, "平均订单金额", formatCurrency(result.getAverageOrderValue()),
                createHeaderStyle(workbook));
        rowNum = addKVRow(sheet, rowNum, "活跃用户数", result.getActiveUsers(), createHeaderStyle(workbook));
        rowNum = addKVRow(sheet, rowNum, "总折扣金额", formatCurrency(result.getTotalDiscount()),
                createHeaderStyle(workbook));

        autoSizeColumns(sheet, 4);
    }

    private static void createUserAnalysisSheet(Workbook workbook, AnalysisResult result) {
        Sheet sheet = workbook.createSheet("用户分析");

        int rowNum = 0;
        CellStyle headerStyle = createHeaderStyle(workbook);

        // 用户分层结果
        Row headerRow = sheet.createRow(rowNum++);
        headerRow.createCell(0).setCellValue("用户分层");
        headerRow.createCell(1).setCellValue("数量");
        applyHeaderStyle(headerRow, headerStyle);

        if (result.getUserSegmentation() != null) {
            for (Map.Entry<String, Integer> entry : result.getUserSegmentation().entrySet()) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(entry.getKey());
                row.createCell(1).setCellValue(entry.getValue());
            }
        }

        rowNum += 2;

        // 用户指标
        rowNum = addKVRow(sheet, rowNum, "活跃用户", result.getActiveUsers(), headerStyle);
        rowNum = addKVRow(sheet, rowNum, "用户留存率", String.format("%.2f%%", result.getUserRetentionRate() * 100),
                headerStyle);
        rowNum = addKVRow(sheet, rowNum, "用户总消费", formatCurrency(result.getTotalUserSpending()), headerStyle);

        autoSizeColumns(sheet, 4);
    }

    private static void createSalesAnalysisSheet(Workbook workbook, AnalysisResult result) {
        Sheet sheet = workbook.createSheet("销售分析");

        int rowNum = 0;
        CellStyle headerStyle = createHeaderStyle(workbook);

        // 分类销售
        Row headerRow = sheet.createRow(rowNum++);
        headerRow.createCell(0).setCellValue("商品分类");
        headerRow.createCell(1).setCellValue("销售额");
        headerRow.createCell(2).setCellValue("订单数");
        applyHeaderStyle(headerRow, headerStyle);

        if (result.getCategorySales() != null) {
            for (Map.Entry<String, BigDecimal> entry : result.getCategorySales().entrySet()) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(entry.getKey());
                row.createCell(1).setCellValue(formatCurrency(entry.getValue()));
                row.createCell(2).setCellValue(result.getCategoryOrderCount().getOrDefault(entry.getKey(), 0));
            }
        }

        rowNum += 2;

        // 支付方式分析
        Row paymentHeader = sheet.createRow(rowNum++);
        paymentHeader.createCell(0).setCellValue("支付方式");
        paymentHeader.createCell(1).setCellValue("使用次数");
        applyHeaderStyle(paymentHeader, headerStyle);

        if (result.getPaymentMethodCount() != null) {
            for (Map.Entry<String, Integer> entry : result.getPaymentMethodCount().entrySet()) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(entry.getKey());
                row.createCell(1).setCellValue(entry.getValue());
            }
        }

        autoSizeColumns(sheet, 4);
    }

    private static void createRegionalAnalysisSheet(Workbook workbook, AnalysisResult result) {
        Sheet sheet = workbook.createSheet("地域分析");

        int rowNum = 0;
        CellStyle headerStyle = createHeaderStyle(workbook);

        Row headerRow = sheet.createRow(rowNum++);
        headerRow.createCell(0).setCellValue("地区");
        headerRow.createCell(1).setCellValue("销售额");
        applyHeaderStyle(headerRow, headerStyle);

        if (result.getRegionalSales() != null) {
            for (Map.Entry<String, BigDecimal> entry : result.getRegionalSales().entrySet()) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(entry.getKey());
                row.createCell(1).setCellValue(formatCurrency(entry.getValue()));
            }
        }

        autoSizeColumns(sheet, 4);
    }

    private static void createTrendsSheet(Workbook workbook, AnalysisResult result) {
        Sheet sheet = workbook.createSheet("销售趋势");

        int rowNum = 0;
        CellStyle headerStyle = createHeaderStyle(workbook);

        Row headerRow = sheet.createRow(rowNum++);
        headerRow.createCell(0).setCellValue("日期");
        headerRow.createCell(1).setCellValue("订单数");
        headerRow.createCell(2).setCellValue("销售额");
        applyHeaderStyle(headerRow, headerStyle);

        if (result.getDailySalesTrend() != null) {
            for (Map.Entry<String, BigDecimal> entry : result.getDailySalesTrend().entrySet()) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(entry.getKey());
                row.createCell(1).setCellValue(result.getDailyOrderTrend().getOrDefault(entry.getKey(), 0));
                row.createCell(2).setCellValue(formatCurrency(entry.getValue()));
            }
        }

        autoSizeColumns(sheet, 4);
    }

    private static void createAIInsightsSheet(Workbook workbook, AnalysisResult result) {
        Sheet sheet = workbook.createSheet("AI分析建议");

        int rowNum = 0;
        CellStyle wrapStyle = workbook.createCellStyle();
        wrapStyle.setWrapText(true);

        Row titleRow = sheet.createRow(rowNum++);
        Cell titleCell = titleRow.createCell(0);
        titleCell.setCellValue("AI分析洞察");
        titleCell.setCellStyle(createTitleStyle(workbook));

        if (result.getAiInsights() != null) {
            Row insightRow = sheet.createRow(rowNum++);
            Cell insightCell = insightRow.createCell(0);
            insightCell.setCellValue(result.getAiInsights());
            insightCell.setCellStyle(wrapStyle);
            sheet.setColumnWidth(0, 10000);
        }

        rowNum += 1;

        Row recHeader = sheet.createRow(rowNum++);
        recHeader.createCell(0).setCellValue("优化建议");
        recHeader.createCell(0).setCellStyle(createHeaderStyle(workbook));

        if (result.getRecommendations() != null) {
            for (String rec : result.getRecommendations()) {
                Row recRow = sheet.createRow(rowNum++);
                Cell recCell = recRow.createCell(0);
                recCell.setCellValue("• " + rec);
                recCell.setCellStyle(wrapStyle);
            }
        }
    }

    private static int addKVRow(Sheet sheet, int rowNum, String key, Object value, CellStyle style) {
        Row row = sheet.createRow(rowNum);
        Cell keyCell = row.createCell(0);
        keyCell.setCellValue(key);
        keyCell.setCellStyle(style);
        Cell valueCell = row.createCell(1);
        valueCell.setCellValue(String.valueOf(value));
        return rowNum + 1;
    }

    private static void applyHeaderStyle(Row row, CellStyle style) {
        for (int i = 0; i < row.getLastCellNum(); i++) {
            if (row.getCell(i) != null) {
                row.getCell(i).setCellStyle(style);
            }
        }
    }

    private static CellStyle createTitleStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setFontHeightInPoints((short) 16);
        font.setBold(true);
        style.setFont(font);
        return style;
    }

    private static CellStyle createHeaderStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        style.setFont(font);
        style.setFillForegroundColor(IndexedColors.LIGHT_BLUE.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        return style;
    }

    private static void autoSizeColumns(Sheet sheet, int columnCount) {
        for (int i = 0; i < columnCount; i++) {
            sheet.autoSizeColumn(i);
        }
    }

    private static String formatCurrency(BigDecimal value) {
        if (value == null)
            return "0.00";
        return "¥" + String.format("%.2f", value);
    }
}
