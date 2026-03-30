package com.excel.ai.util;

import com.excel.ai.model.AnalysisResult;
import org.apache.poi.xwpf.usermodel.*;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

/**
 * Word文档生成工具类
 */
public class WordUtils {

    public static byte[] generateAnalysisReport(AnalysisResult result) throws IOException {
        XWPFDocument document = new XWPFDocument();

        // 添加标题
        addTitle(document, "电商数据分析报告");
        addSubtitle(document,
                "生成时间: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));

        // 添加主要统计
        addSection(document, "一、总体概览");
        addParagraph(document, "总订单数: " + result.getTotalOrders() + " 笔");
        addParagraph(document, "总销售额: " + formatCurrency(result.getTotalAmount()));
        addParagraph(document, "平均订单金额: " + formatCurrency(result.getAverageOrderValue()));
        addParagraph(document, "活跃用户数: " + result.getActiveUsers() + " 人");
        addParagraph(document, "总折扣金额: " + formatCurrency(result.getTotalDiscount()));

        // 用户分析
        addSection(document, "二、用户分析");
        addParagraph(document, "用户分层统计:");
        if (result.getUserSegmentation() != null) {
            for (Map.Entry<String, Integer> entry : result.getUserSegmentation().entrySet()) {
                addParagraph(document, "  • " + entry.getKey() + ": " + entry.getValue() + " 人");
            }
        }
        addParagraph(document, "用户留存率: " + String.format("%.2f%%", result.getUserRetentionRate() * 100));
        addParagraph(document, "用户总消费: " + formatCurrency(result.getTotalUserSpending()));

        // 销售分析
        addSection(document, "三、销售分析");
        addParagraph(document, "分类销售统计:");
        if (result.getCategorySales() != null) {
            for (Map.Entry<String, BigDecimal> entry : result.getCategorySales().entrySet()) {
                int orders = result.getCategoryOrderCount().getOrDefault(entry.getKey(), 0);
                addParagraph(document,
                        "  • " + entry.getKey() + ": " + formatCurrency(entry.getValue()) + " (订单数: " + orders + ")");
            }
        }

        addParagraph(document, "支付方式分布:");
        if (result.getPaymentMethodCount() != null) {
            for (Map.Entry<String, Integer> entry : result.getPaymentMethodCount().entrySet()) {
                addParagraph(document, "  • " + entry.getKey() + ": " + entry.getValue() + " 次");
            }
        }

        // 地域分析
        addSection(document, "四、地域分析");
        addParagraph(document, "地区销售分布:");
        if (result.getRegionalSales() != null) {
            for (Map.Entry<String, BigDecimal> entry : result.getRegionalSales().entrySet()) {
                addParagraph(document, "  • " + entry.getKey() + ": " + formatCurrency(entry.getValue()));
            }
        }

        // 增长分析
        addSection(document, "五、增长分析");
        addParagraph(document, "周环比增长: " + String.format("%.2f%%", result.getWeekOverWeekGrowth() * 100));
        addParagraph(document, "月环比增长: " + String.format("%.2f%%", result.getMonthOverMonthGrowth() * 100));

        // AI洞察
        addSection(document, "六、AI分析洞察");
        if (result.getAiInsights() != null) {
            addParagraph(document, result.getAiInsights());
        }

        // 优化建议
        addSection(document, "七、优化建议");
        if (result.getRecommendations() != null) {
            for (String rec : result.getRecommendations()) {
                addParagraph(document, "• " + rec);
            }
        }

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        document.write(outputStream);
        document.close();

        return outputStream.toByteArray();
    }

    private static void addTitle(XWPFDocument document, String title) {
        XWPFParagraph paragraph = document.createParagraph();
        XWPFRun run = paragraph.createRun();
        run.setText(title);
        run.setFontSize(18);
        run.setBold(true);
        paragraph.setAlignment(ParagraphAlignment.CENTER);
    }

    private static void addSubtitle(XWPFDocument document, String subtitle) {
        XWPFParagraph paragraph = document.createParagraph();
        XWPFRun run = paragraph.createRun();
        run.setText(subtitle);
        run.setFontSize(11);
        paragraph.setAlignment(ParagraphAlignment.CENTER);
    }

    private static void addSection(XWPFDocument document, String title) {
        XWPFParagraph paragraph = document.createParagraph();
        XWPFRun run = paragraph.createRun();
        run.setText(title);
        run.setFontSize(14);
        run.setBold(true);
    }

    private static void addParagraph(XWPFDocument document, String text) {
        XWPFParagraph paragraph = document.createParagraph();
        XWPFRun run = paragraph.createRun();
        run.setText(text);
        run.setFontSize(11);
    }

    private static String formatCurrency(BigDecimal value) {
        if (value == null)
            return "¥0.00";
        return "¥" + String.format("%.2f", value);
    }
}
