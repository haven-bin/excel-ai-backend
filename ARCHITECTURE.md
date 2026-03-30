# Excel AI Backend - 项目结构说明

## 📁 完整项目结构

```
excel-ai-backend/
│
├── src/
│   ├── main/
│   │   ├── java/com/excel/ai/
│   │   │   ├── Application.java                    # 主应用启动类
│   │   │   │
│   │   │   ├── controller/
│   │   │   │   └── FileAnalysisController.java    # API控制器 - 6个端点
│   │   │   │
│   │   │   ├── service/
│   │   │   │   ├── FileProcessingService.java      # 文件处理（Excel/CSV解析）
│   │   │   │   ├── ECommerceAnalysisService.java  # 电商数据分析引擎
│   │   │   │   ├── AIAnalysisService.java          # AI洞察和建议生成
│   │   │   │   └── ReportGenerationService.java   # 报告生成（Excel/Word）
│   │   │   │
│   │   │   ├── model/
│   │   │   │   ├── ECommerceData.java              # 电商数据模型
│   │   │   │   ├── AnalysisResult.java             # 分析结果模型
│   │   │   │   └── AnalysisRequest.java            # 分析请求模型
│   │   │   │
│   │   │   └── util/
│   │   │       ├── ExcelUtils.java                 # Excel报告生成工具
│   │   │       └── WordUtils.java                  # Word报告生成工具
│   │   │
│   │   └── resources/
│   │       └── application.yaml                    # 应用配置文件
│   │
│   └── test/
│       └── java/com/excel/ai/
│           └── ApplicationTests.java               # 应用测试
│
├── pom.xml                                         # Maven项目配置
├── mvnw / mvnw.cmd                                # Maven包装脚本
│
├── README.md                                       # 完整使用说明
├── ARCHITECTURE.md                                # 本文件
└── sample_data.csv                               # 示例测试数据
```

## 🔧 核心模块详解

### 1. FileProcessingService（文件处理服务）
**职责**: 将上传的Excel/CSV文件转换为ECommerceData对象列表

**关键方法**:
- `processExcelFile(MultipartFile)` - 处理Excel文件
- `processCsvFile(MultipartFile)` - 处理CSV文件
- `parseRow(Row)` - 解析Excel行
- `parseFields(String[])` - 解析CSV字段

**支持的字段**（12个）:
```java
orderId, userId, userName, amount, quantity,
productCategory, productName, orderStatus,
paymentMethod, region, discount, shippingFee
```

### 2. ECommerceAnalysisService（分析引擎）
**职责**: 对电商数据进行多维度分析

**分析维度** (10个):

#### 基本统计（5个指标）
- totalOrders: 订单总数
- totalAmount: 销售总额
- averageOrderValue: 平均订单金额
- totalUsers: 用户总数
- activeUsers: 活跃用户数

#### 用户分析（3个指标）
- userSegmentation: 用户分层（高/中/低价值）
- userRetentionRate: 用户留存率
- totalUserSpending: 用户总消费

#### 销售分析（3个指标）
- categorySales: 分类销售额
- categoryOrderCount: 分类订单数
- topCategory: 销售最好的分类

#### 地域分析（2个指标）
- regionalSales: 地区销售分布
- topRegion: 销售最好的地区

#### 支付分析（2个指标）
- paymentMethodCount: 支付方式统计
- preferredPaymentMethod: 首选支付方式

#### 时间趋势（2个指标）
- dailyOrderTrend: 日均订单数
- dailySalesTrend: 日均销售额

#### 增长分析（2个指标）
- weekOverWeekGrowth: 周环比增长
- monthOverMonthGrowth: 月环比增长

### 3. AIAnalysisService（AI分析服务）
**职责**: 基于分析结果生成智能洞察和优化建议

**生成内容**:
- **AI洞察文本** - 根据数据自动生成的分析摘要
- **8条优化建议** - 针对性的业务改进建议

**分析逻辑**:
- 销售趋势评价（增长>20%、下降、稳定）
- 用户质量评估（高价值用户占比）
- 地域重点识别
- 支付方式优化建议
- 分类销售推荐
- 用户复购激励
- 系统建议

### 4. ReportGenerationService（报告生成服务）
**职责**: 生成Excel或Word格式的分析报告

**生成流程**:
1. 调用AIAnalysisService增强分析结果
2. 调用ExcelUtils或WordUtils生成报告
3. 返回二进制文件

### 5. ExcelUtils（Excel工具类）
**功能**: 生成多Sheet的Excel报告

**包含的Sheet**（6个）:
1. **总体概览** - 5个关键指标
2. **用户分析** - 用户分层统计
3. **销售分析** - 分类销售和支付方式
4. **地域分析** - 地区销售分布
5. **销售趋势** - 日均数据趋势
6. **AI分析建议** - AI洞察和优化建议

**样式处理**:
- 标题样式（16号粗体）
- 表头样式（蓝色背景、粗体）
- 自动列宽调整
- 文本换行处理

### 6. WordUtils（Word工具类）
**功能**: 生成结构化的Word文档报告

**包含的章节**（7个）:
1. 总体概览
2. 用户分析
3. 销售分析
4. 地域分析
5. 增长分析
6. AI分析洞察
7. 优化建议

**格式化**:
- 居中标题（18号粗体）
- 小标题（14号粗体）
- 项目符号列表
- 文本换行

### 7. FileAnalysisController（REST API）
**职责**: 暴露6个分析API端点

**端点列表**:

| 端点 | 方法 | 功能 | 输出格式 |
|------|------|------|---------|
| `/excel` | POST | 分析Excel文件 | JSON/Excel/Word |
| `/csv` | POST | 分析CSV文件 | JSON/Excel/Word |
| `/json` | POST | 获取JSON结果 | JSON |
| `/report/excel` | POST | 生成Excel报告 | Excel |
| `/report/word` | POST | 生成Word报告 | Word |
| `/health` | GET | 健康检查 | JSON |

**请求/响应处理**:
- 支持CORS（@CrossOrigin）
- 多部分表单数据（multipart/form-data）
- 内容协商（Content-Type/Content-Disposition）
- 错误处理和异常捕获

## 📊 数据流转图

```
┌──────────────────┐
│  上传文件        │
│ (Excel/CSV)      │
└────────┬─────────┘
         │
         ▼
┌──────────────────┐
│ FileProcessing   │
│   Service        │
│  (文件解析)       │
└────────┬─────────┘
         │
         ▼
   ┌──────────────────┐
   │ ECommerceData[]  │
   │   (数据列表)      │
   └────────┬─────────┘
            │
            ▼
   ┌──────────────────────┐
   │ ECommerceAnalysis    │
   │    Service           │
   │   (10维分析)         │
   └────────┬─────────────┘
            │
            ▼
   ┌──────────────────┐
   │ AnalysisResult   │
   │  (分析结果)      │
   └────────┬─────────┘
            │
            ▼
   ┌──────────────────────┐
   │  AIAnalysisService   │
   │  (生成AI洞察)         │
   └────────┬─────────────┘
            │
            ▼
   ┌──────────────────┐
   │ ReportGeneration │
   │    Service       │
   │  (报告生成)       │
   └────────┬─────────┘
            │
       ┌────┴────┐
       ▼         ▼
    Excel      Word
    Report    Report
```

## 🔄 工作流程

### 完整请求流程示例

```
1. 前端上传 sales_data.xlsx
   └─> POST /api/analysis/report/excel?fileType=excel

2. FileAnalysisController 接收请求
   └─> 调用 FileProcessingService.processExcelFile()

3. 文件解析
   └─> 将20行数据转换为 List<ECommerceData>

4. 数据分析
   └─> ECommerceAnalysisService.analyze()
       ├─> 计算10个维度的指标
       └─> 生成 AnalysisResult 对象

5. AI增强
   └─> AIAnalysisService.enrichWithAIInsights()
       ├─> 生成AI洞察文本
       └─> 生成8条优化建议

6. 报告生成
   └─> ExcelUtils.generateAnalysisReport()
       ├─> 创建6个Sheet
       ├─> 填充数据
       └─> 应用样式

7. 响应下载
   └─> Content-Type: application/vnd.openxmlformats-...
       Content-Disposition: attachment; filename=analysis_report.xlsx
       Body: [byte[] 二进制数据]

8. 浏览器保存为 analysis_report.xlsx
```

## 📦 依赖关系

### 主要依赖

```xml
<!-- Spring Boot Web -->
spring-boot-starter-web

<!-- Excel处理 -->
org.apache.poi:poi (5.2.5)
org.apache.poi:poi-ooxml (5.2.5)

<!-- Word处理 -->
org.apache.poi:poi-scratchpad (5.2.5)

<!-- JSON处理 -->
jackson-databind

<!-- Lombok -->
lombok

<!-- HTTP客户端 -->
httpclient5
```

### 版本信息

- Java: 17
- Spring Boot: 3.5.11
- Maven: 3.9.12
- Apache POI: 5.2.5

## ⚙️ 配置参数

**application.yaml**:
```yaml
server.port: 8080                              # 服务端口
spring.servlet.multipart.max-file-size: 50MB  # 最大文件大小
spring.servlet.multipart.max-request-size: 50MB
logging.level.com.excel.ai: DEBUG              # 日志级别
```

## 🧪 测试建议

### 单元测试
- FileProcessingService - 数据解析准确性
- ECommerceAnalysisService - 统计计算正确性
- AIAnalysisService - 洞察生成逻辑

### 集成测试
- 完整文件上传流程
- Excel/Word报告生成
- API端点响应

### 性能测试
- 大文件处理（50MB）
- 并发请求处理
- 内存占用监控

## 🚀 部署建议

### 开发环境
```bash
mvn spring-boot:run
```

### 生产环境
```bash
mvn clean package
java -jar target/excel-ai-backend-0.0.1-SNAPSHOT.jar
```

### Docker部署
```dockerfile
FROM openjdk:17
COPY target/excel-ai-backend-0.0.1-SNAPSHOT.jar app.jar
ENTRYPOINT ["java","-jar","app.jar"]
```

## 🔒 安全特性

✅ 无身份验证（公开API）  
✅ CORS支持（前端友好）  
✅ 文件上传限制（50MB）  
✅ 异常处理完善  
✅ 无敏感信息泄露  

## 📈 可扩展性

### 易于扩展的方向

1. **新的分析维度**
   - 添加到ECommerceAnalysisService
   - 更新AnalysisResult模型

2. **额外的输出格式**
   - 新增Util类（e.g., PdfUtils）
   - 在ReportGenerationService中调用

3. **数据源**
   - 添加数据库集成
   - 支持API数据源

4. **实时分析**
   - 集成WebSocket
   - 使用消息队列

5. **高级AI分析**
   - 集成机器学习模型
   - 预测分析功能

---

**项目设计遵循单一职责原则、开闭原则和依赖注入原则，便于维护和扩展。**
