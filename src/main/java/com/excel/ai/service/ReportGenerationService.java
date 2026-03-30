package com.excel.ai.service;

import com.excel.ai.model.AnalysisResult;
import com.excel.ai.util.ExcelUtils;
import com.excel.ai.util.WordUtils;
import org.springframework.stereotype.Service;

import java.io.IOException;

/**
 * 报告生成服务
 */
@Service
public class ReportGenerationService {

    private final AIAnalysisService aiAnalysisService;

    public ReportGenerationService(AIAnalysisService aiAnalysisService) {
        this.aiAnalysisService = aiAnalysisService;
    }

    /**
     * 生成Excel格式的分析报告
     */
    public byte[] generateExcelReport(AnalysisResult result) throws IOException {
        // 先通过AI增强分析结果
        aiAnalysisService.enrichWithAIInsights(result);

        // 生成Excel
        return ExcelUtils.generateAnalysisReport(result);
    }

    /**
     * 生成Word格式的分析报告
     */
    public byte[] generateWordReport(AnalysisResult result) throws IOException {
        // 先通过AI增强分析结果
        aiAnalysisService.enrichWithAIInsights(result);

        // 生成Word
        return WordUtils.generateAnalysisReport(result);
    }

    /**
     * 根据指定格式生成报告
     */
    public byte[] generateReport(AnalysisResult result, String format) throws IOException {
        if ("word".equalsIgnoreCase(format)) {
            return generateWordReport(result);
        } else {
            return generateExcelReport(result);
        }
    }
}
