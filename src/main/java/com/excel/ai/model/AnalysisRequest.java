package com.excel.ai.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 分析请求模型
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AnalysisRequest {
    private String fileName;
    private String fileType; // excel, word, csv
    private String businessType; // ecommerce, retail, saas等
    private String analysisType; // user, sales, regional等；如果为空则分析全部
    private String responseFormat; // excel, word, json
}
