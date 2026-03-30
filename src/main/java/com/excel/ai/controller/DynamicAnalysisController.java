package com.excel.ai.controller;

import com.excel.ai.model.*;
import com.excel.ai.service.DynamicFileProcessingService;
import com.excel.ai.service.DynamicAnalysisService;
import com.excel.ai.service.IntelligentAnalysisService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;

/**
 * 通用动态分析API控制器
 * 支持任意Excel/CSV格式的数据分析
 */
@RestController
@RequestMapping("/api/dynamic")
@CrossOrigin(origins = "*")
@Slf4j
public class DynamicAnalysisController {

    private final DynamicFileProcessingService fileProcessingService;
    private final DynamicAnalysisService analysisService;
    private final IntelligentAnalysisService intelligentAnalysisService;

    // 内存模板存储（实际应使用数据库）
    private final Map<String, DataTemplate> templateStore = new HashMap<>();

    public DynamicAnalysisController(
            DynamicFileProcessingService fileProcessingService,
            DynamicAnalysisService analysisService,
            IntelligentAnalysisService intelligentAnalysisService) {
        this.fileProcessingService = fileProcessingService;
        this.analysisService = analysisService;
        this.intelligentAnalysisService = intelligentAnalysisService;

        // 初始化预置模板
        initializeBuiltInTemplates();
    }

    /**
     * 上传文件并进行分析（使用预置模板）
     * POST /api/dynamic/analyze
     */
    @PostMapping("/analyze")
    public ResponseEntity<?> analyzeFile(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "templateId", defaultValue = "generic") String templateId) {

        try {
            // 获取模板
            DataTemplate template = templateStore.getOrDefault(templateId,
                    templateStore.get("generic"));

            // 处理文件
            List<DynamicDataRecord> records;
            if (file.getOriginalFilename().endsWith(".csv")) {
                records = fileProcessingService.processCsvFile(file, template);
            } else {
                records = fileProcessingService.processExcelFile(file, template);
            }

            // 进行分析
            Map<String, Object> analysis = analysisService.analyzeData(records, template);

            return ResponseEntity.ok(Map.of(
                    "status", "success",
                    "records_count", records.size(),
                    "template_id", templateId,
                    "analysis", analysis,
                    "sample_data", records.size() > 0 ? records.get(0) : null));

        } catch (Exception e) {
            log.error("分析失败", e);
            return ResponseEntity.badRequest().body(Map.of(
                    "status", "error",
                    "message", e.getMessage()));
        }
    }

    /**
     * 上传文件并使用自定义列映射进行分析
     * POST /api/dynamic/analyze-with-mapping
     */
    @PostMapping("/analyze-with-mapping")
    public ResponseEntity<?> analyzeFileWithCustomMapping(
            @RequestParam("file") MultipartFile file,
            @RequestBody DataTemplate customTemplate) {

        try {
            // 处理文件
            List<DynamicDataRecord> records;
            if (file.getOriginalFilename().endsWith(".csv")) {
                records = fileProcessingService.processCsvFile(file, customTemplate);
            } else {
                records = fileProcessingService.processExcelFile(file, customTemplate);
            }

            // 进行分析
            Map<String, Object> analysis = analysisService.analyzeData(records, customTemplate);

            return ResponseEntity.ok(Map.of(
                    "status", "success",
                    "records_count", records.size(),
                    "analysis", analysis,
                    "sample_data", records.size() > 0 ? records.get(0) : null));

        } catch (Exception e) {
            log.error("自定义映射分析失败", e);
            return ResponseEntity.badRequest().body(Map.of(
                    "status", "error",
                    "message", e.getMessage()));
        }
    }

    /**
     * 获取所有可用的模板列表
     * GET /api/dynamic/templates
     */
    @GetMapping("/templates")
    public ResponseEntity<?> listTemplates() {
        List<Map<String, Object>> templates = new ArrayList<>();

        for (DataTemplate template : templateStore.values()) {
            Map<String, Object> item = new HashMap<>();
            item.put("id", template.getTemplateId());
            item.put("name", template.getTemplateName());
            item.put("businessType", template.getBusinessType());
            item.put("description", template.getDescription());
            item.put("fieldCount", template.getFields().size());
            item.put("isBuiltIn", template.isBuiltIn());

            templates.add(item);
        }

        return ResponseEntity.ok(Map.of(
                "status", "success",
                "templates", templates,
                "total", templates.size()));
    }

    /**
     * 获取模板详情
     * GET /api/dynamic/templates/{templateId}
     */
    @GetMapping("/templates/{templateId}")
    public ResponseEntity<?> getTemplate(@PathVariable String templateId) {
        DataTemplate template = templateStore.get(templateId);

        if (template == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(Map.of(
                "status", "success",
                "template", template));
    }

    /**
     * 创建或更新自定义模板
     * POST /api/dynamic/templates
     */
    @PostMapping("/templates")
    public ResponseEntity<?> createTemplate(@RequestBody DataTemplate template) {
        try {
            if (template.getTemplateId() == null || template.getTemplateId().isEmpty()) {
                template.setTemplateId("custom_" + UUID.randomUUID().toString().substring(0, 8));
            }

            template.setBuiltIn(false);
            templateStore.put(template.getTemplateId(), template);

            return ResponseEntity.ok(Map.of(
                    "status", "success",
                    "templateId", template.getTemplateId(),
                    "message", "模板创建成功"));

        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "status", "error",
                    "message", e.getMessage()));
        }
    }

    /**
     * 健康检查
     * GET /api/dynamic/health
     */
    @GetMapping("/health")
    public ResponseEntity<?> health() {
        return ResponseEntity.ok(Map.of(
                "status", "UP",
                "message", "动态分析服务运行中",
                "templates_count", templateStore.size()));
    }

    /**
     * 初始化预置模板
     */
    private void initializeBuiltInTemplates() {
        // 通用模板
        DataTemplate genericTemplate = new DataTemplate();
        genericTemplate.setTemplateId("generic");
        genericTemplate.setTemplateName("通用模板");
        genericTemplate.setBusinessType("generic");
        genericTemplate.setDescription("支持任意字段结构的通用模板");
        genericTemplate.setBuiltIn(true);
        genericTemplate.setFields(new ArrayList<>());
        genericTemplate.setColumnMappings(new ArrayList<>());
        templateStore.put("generic", genericTemplate);

        // 电商模板
        DataTemplate ecommerceTemplate = createECommerceTemplate();
        templateStore.put("ecommerce", ecommerceTemplate);

        log.info("预置模板初始化完成，共 {} 个模板", templateStore.size());
    }

    /**
     * 创建电商模板
     */
    private DataTemplate createECommerceTemplate() {
        DataTemplate template = new DataTemplate();
        template.setTemplateId("ecommerce");
        template.setTemplateName("电商数据模板");
        template.setBusinessType("ecommerce");
        template.setDescription("适用于电商订单、销售数据分析");
        template.setBuiltIn(true);

        // 定义字段
        List<DataTemplate.FieldDefinition> fields = Arrays.asList(
                new DataTemplate.FieldDefinition("orderId", "String", "订单ID", true, null, null),
                new DataTemplate.FieldDefinition("userId", "String", "用户ID", true, null, "user"),
                new DataTemplate.FieldDefinition("amount", "BigDecimal", "订单金额", true, null, "amount"),
                new DataTemplate.FieldDefinition("productCategory", "String", "商品分类", false, null, "category"),
                new DataTemplate.FieldDefinition("orderTime", "Date", "订单时间", false, null, "date"),
                new DataTemplate.FieldDefinition("region", "String", "地区", false, null, "dimension"));
        template.setFields(fields);

        // 定义列映射
        List<ColumnMapping> mappings = Arrays.asList(
                new ColumnMapping("orderId", "orderId", "String", true, null, "订单ID"),
                new ColumnMapping("userId", "userId", "String", true, null, "用户ID"),
                new ColumnMapping("amount", "amount", "BigDecimal", true, null, "订单金额"),
                new ColumnMapping("category", "productCategory", "String", false, null, "商品分类"),
                new ColumnMapping("time", "orderTime", "Date", false, null, "订单时间"),
                new ColumnMapping("region", "region", "String", false, null, "地区"));
        template.setColumnMappings(mappings);

        return template;
    }
}
