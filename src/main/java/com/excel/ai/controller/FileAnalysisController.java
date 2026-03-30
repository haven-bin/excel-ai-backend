package com.excel.ai.controller;

import com.excel.ai.model.AnalysisResult;
import com.excel.ai.model.ECommerceData;
import com.excel.ai.service.ECommerceAnalysisService;
import com.excel.ai.service.FileProcessingService;
import com.excel.ai.service.ReportGenerationService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

/**
 * 文件分析API控制器
 */
@RestController
@RequestMapping("/api/analysis")
@CrossOrigin(origins = "*")
public class FileAnalysisController {

    private final FileProcessingService fileProcessingService;
    private final ECommerceAnalysisService eCommerceAnalysisService;
    private final ReportGenerationService reportGenerationService;

    public FileAnalysisController(
            FileProcessingService fileProcessingService,
            ECommerceAnalysisService eCommerceAnalysisService,
            ReportGenerationService reportGenerationService) {
        this.fileProcessingService = fileProcessingService;
        this.eCommerceAnalysisService = eCommerceAnalysisService;
        this.reportGenerationService = reportGenerationService;
    }

    /**
     * 上传Excel文件进行分析
     * 端点: POST /api/analysis/excel
     */
    @PostMapping(value = "/excel", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> analyzeExcelFile(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "outputFormat", defaultValue = "json") String outputFormat) {
        try {
            // 1. 处理上传的文件
            List<ECommerceData> dataList = fileProcessingService.processExcelFile(file);

            // 2. 进行分析
            AnalysisResult result = eCommerceAnalysisService.analyze(dataList);

            // 3. 根据返回格式生成报告
            if ("excel".equalsIgnoreCase(outputFormat)) {
                return generateExcelResponse(result);
            } else if ("word".equalsIgnoreCase(outputFormat)) {
                return generateWordResponse(result);
            } else {
                return ResponseEntity.ok(result);
            }

        } catch (IOException e) {
            return ResponseEntity.badRequest().body("文件处理失败: " + e.getMessage());
        }
    }

    /**
     * 上传CSV文件进行分析
     * 端点: POST /api/analysis/csv
     */
    @PostMapping(value = "/csv", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> analyzeCsvFile(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "outputFormat", defaultValue = "json") String outputFormat) {
        try {
            // 1. 处理上传的文件
            List<ECommerceData> dataList = fileProcessingService.processCsvFile(file);

            // 2. 进行分析
            AnalysisResult result = eCommerceAnalysisService.analyze(dataList);

            // 3. 根据返回格式生成报告
            if ("excel".equalsIgnoreCase(outputFormat)) {
                return generateExcelResponse(result);
            } else if ("word".equalsIgnoreCase(outputFormat)) {
                return generateWordResponse(result);
            } else {
                return ResponseEntity.ok(result);
            }

        } catch (IOException e) {
            return ResponseEntity.badRequest().body("文件处理失败: " + e.getMessage());
        }
    }

    /**
     * 获取数据分析结果（JSON格式）
     * 端点: POST /api/analysis/json
     */
    @PostMapping(value = "/json", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> analyzeAsJson(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "fileType", defaultValue = "excel") String fileType) {
        try {
            List<ECommerceData> dataList;

            if ("csv".equalsIgnoreCase(fileType)) {
                dataList = fileProcessingService.processCsvFile(file);
            } else {
                dataList = fileProcessingService.processExcelFile(file);
            }

            AnalysisResult result = eCommerceAnalysisService.analyze(dataList);
            return ResponseEntity.ok(result);

        } catch (IOException e) {
            return ResponseEntity.badRequest().body("分析失败: " + e.getMessage());
        }
    }

    /**
     * 生成Excel报告
     * 端点: POST /api/analysis/report/excel
     */
    @PostMapping(value = "/report/excel", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> generateExcelReport(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "fileType", defaultValue = "excel") String fileType) {
        try {
            List<ECommerceData> dataList;

            if ("csv".equalsIgnoreCase(fileType)) {
                dataList = fileProcessingService.processCsvFile(file);
            } else {
                dataList = fileProcessingService.processExcelFile(file);
            }

            AnalysisResult result = eCommerceAnalysisService.analyze(dataList);
            return generateExcelResponse(result);

        } catch (IOException e) {
            return ResponseEntity.badRequest().body("生成报告失败: " + e.getMessage());
        }
    }

    /**
     * 生成Word报告
     * 端点: POST /api/analysis/report/word
     */
    @PostMapping(value = "/report/word", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> generateWordReport(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "fileType", defaultValue = "excel") String fileType) {
        try {
            List<ECommerceData> dataList;

            if ("csv".equalsIgnoreCase(fileType)) {
                dataList = fileProcessingService.processCsvFile(file);
            } else {
                dataList = fileProcessingService.processExcelFile(file);
            }

            AnalysisResult result = eCommerceAnalysisService.analyze(dataList);
            return generateWordResponse(result);

        } catch (IOException e) {
            return ResponseEntity.badRequest().body("生成报告失败: " + e.getMessage());
        }
    }

    /**
     * 健康检查
     * 端点: GET /api/analysis/health
     */
    @GetMapping("/health")
    public ResponseEntity<?> health() {
        return ResponseEntity.ok("{\"status\": \"UP\", \"message\": \"电商数据分析服务正常运行\"}");
    }

    private ResponseEntity<?> generateExcelResponse(AnalysisResult result) throws IOException {
        byte[] excelBytes = reportGenerationService.generateExcelReport(result);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=analysis_report.xlsx")
                .contentType(
                        MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(excelBytes);
    }

    private ResponseEntity<?> generateWordResponse(AnalysisResult result) throws IOException {
        byte[] wordBytes = reportGenerationService.generateWordReport(result);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=analysis_report.docx")
                .contentType(MediaType
                        .parseMediaType("application/vnd.openxmlformats-officedocument.wordprocessingml.document"))
                .body(wordBytes);
    }
}
