# 电商数据分析系统 (Excel AI Backend)

## 📋 项目概述

一个基于Spring Boot的单服务架构电商数据分析系统，支持：
- 📊 Excel/CSV文件上传和自动分析
- 🤖 AI驱动的数据洞察和优化建议
- 📈 多维度分析：用户分析、销售统计、地域分析、支付方式等
- 📄 自动生成Excel或Word格式的分析报告

## 🏗️ 系统架构

### 微服务结构（单服务模式）
```
excel-ai-backend/
├── controller/         # API控制层
├── service/           # 业务逻辑层
│   ├── FileProcessingService      # 文件处理
│   ├── ECommerceAnalysisService   # 数据分析
│   ├── AIAnalysisService           # AI分析
│   └── ReportGenerationService     # 报告生成
├── model/            # 数据模型
├── util/             # 工具类
└── config/           # 配置类
```

### 核心流程
```
上传文件 → 文件解析 → 数据分析 → AI增强 → 报告生成 → 下载
```

## 🚀 API端点

### 1. 分析Excel文件
**端点** `POST /api/analysis/excel`

**请求参数**:
- `file`: 上传的Excel文件（multipart）
- `outputFormat`: 输出格式，可选值：`json`（默认）、`excel`、`word`

**示例**:
```bash
curl -X POST \
  -F "file=@sales_data.xlsx" \
  -F "outputFormat=json" \
  http://localhost:8080/api/analysis/excel
```

**响应** (JSON格式):
```json
{
  "totalOrders": 1500,
  "totalAmount": 125000.00,
  "averageOrderValue": 83.33,
  "activeUsers": 520,
  "totalDiscount": 5000.00,
  "userSegmentation": {
    "高价值用户": 156,
    "中等价值用户": 208,
    "低价值用户": 156
  },
  "categorySales": {
    "电子产品": 45000.00,
    "服装": 35000.00,
    "食品": 25000.00
  },
  "aiInsights": "本月销售额环比增长超过20%，增长动力强劲...",
  "recommendations": [
    "重点推广销售额最高的商品类别：电子产品",
    "针对高价值用户开发VIP权益计划...",
    "..."
  ]
}
```

### 2. 分析CSV文件
**端点** `POST /api/analysis/csv`

**请求参数**:
- `file`: 上传的CSV文件（multipart）
- `outputFormat`: 输出格式，可选值：`json`（默认）、`excel`、`word`

### 3. 直接获取JSON分析结果
**端点** `POST /api/analysis/json`

**请求参数**:
- `file`: 上传的Excel/CSV文件
- `fileType`: 文件类型，可选值：`excel`（默认）、`csv`

### 4. 生成Excel报告
**端点** `POST /api/analysis/report/excel`

**请求参数**:
- `file`: 上传的数据文件
- `fileType`: 文件类型，可选值：`excel`（默认）、`csv`

**响应**: 返回XLS文件下载（Content-Type: application/vnd.openxmlformats-officedocument.spreadsheetml.sheet）

### 5. 生成Word报告
**端点** `POST /api/analysis/report/word`

**请求参数**:
- `file`: 上传的数据文件
- `fileType`: 文件类型，可选值：`excel`（默认）、`csv`

**响应**: 返回DOCX文件下载（Content-Type: application/vnd.openxmlformats-officedocument.wordprocessingml.document）

### 6. 健康检查
**端点** `GET /api/analysis/health`

**响应**:
```json
{
  "status": "UP",
  "message": "电商数据分析服务正常运行"
}
```

## 📊 数据模型

### ECommerceData（核心数据模型）
```java
{
  "orderId": "订单ID",
  "userId": "用户ID",
  "userName": "用户名",
  "amount": "订单金额",
  "quantity": "商品数量",
  "productCategory": "商品分类",
  "productName": "商品名称",
  "orderTime": "订单时间",
  "orderStatus": "订单状态",
  "paymentMethod": "支付方式",
  "region": "地区",
  "discount": "折扣金额",
  "shippingFee": "运费"
}
```

### AnalysisResult（分析结果模型）
```java
{
  // 基本统计
  "totalOrders": 订单总数,
  "totalAmount": 销售总额,
  "averageOrderValue": 平均订单金额,
  "totalUsers": 用户总数,
  "activeUsers": 活跃用户数,
  
  // 用户分析
  "userSegmentation": { 用户分层统计 },
  "userRetentionRate": 用户留存率,
  
  // 销售统计
  "categorySales": { 分类销售额 },
  "categoryOrderCount": { 分类订单数 },
  
  // 地域分析
  "regionalSales": { 地区销售额 },
  
  // 支付方式
  "paymentMethodCount": { 支付方式统计 },
  
  // 时间趋势
  "dailyOrderTrend": { 日均订单趋势 },
  "dailySalesTrend": { 日均销售趋势 },
  
  // 增长率
  "weekOverWeekGrowth": 周环比增长,
  "monthOverMonthGrowth": 月环比增长,
  
  // AI分析
  "aiInsights": "AI生成的分析洞察",
  "recommendations": [ 优化建议列表 ]
}
```

## 📋 Excel数据格式要求

上传的Excel文件需包含以下列（第一行作为表头）：
| 列 | 字段名 | 示例 |
|----|--------|------|
| A | orderId | ORD001 |
| B | userId | USER123 |
| C | userName | 张三 |
| D | amount | 999.99 |
| E | quantity | 2 |
| F | productCategory | 电子产品 |
| G | productName | iPhone 15 |
| H | orderStatus | 已完成 |
| I | paymentMethod | 支付宝 |
| J | region | 华东地区 |
| K | discount | 100.00 |
| L | shippingFee | 10.00 |

## 📋 CSV数据格式要求

CSV文件应包含相同的列，用逗号分隔：
```csv
orderId,userId,userName,amount,quantity,productCategory,productName,orderStatus,paymentMethod,region,discount,shippingFee
ORD001,USER123,张三,999.99,2,电子产品,iPhone 15,已完成,支付宝,华东地区,100.00,10.00
```

## 🔧 本地开发

### 环境要求
- Java 17 或更高版本
- Maven 3.9.12 或更高版本
- Spring Boot 3.5.11

### 安装和运行

1. **编译项目**
```bash
mvn clean compile
```

2. **运行应用**
```bash
$env:JAVA_HOME="B:\software\jdk17"
mvn spring-boot:run
```

3. **构建可执行JAR**
```bash
mvn clean package
java -jar target/excel-ai-backend-0.0.1-SNAPSHOT.jar
```

## 🧪 测试API

### 使用PowerShell
```powershell
# 生成测试Excel报告
$file = "C:\path\to\sales_data.xlsx"
$uri = "http://localhost:8080/api/analysis/report/excel"
$Form = @{ 
    file = Get-Item -Path $file
    fileType = "excel"
}
Invoke-RestMethod -Uri $uri -Method Post -Form $Form -OutFile "report.xlsx"
```

### 使用curl
```bash
# 上传文件获取JSON分析结果
curl -X POST -F "file=@sales_data.xlsx" \
  http://localhost:8080/api/analysis/json

# 生成Excel报告
curl -X POST -F "file=@sales_data.xlsx" \
  http://localhost:8080/api/analysis/report/excel -o report.xlsx

# 生成Word报告
curl -X POST -F "file=@sales_data.xlsx" \
  http://localhost:8080/api/analysis/report/word -o report.docx
```

## 📊 分析模块详解

### 1. 用户分析模块
- **用户分层**: 基于消费金额的三层分类（高价值、中等、低价值）
- **用户留存率**: 有多笔订单的用户占比
- **用户总消费**: 所有订单总金额

### 2. 销售分析模块
- **分类销售**: 按商品分类统计销售额和订单数
- **支付方式分布**: 各种支付方式的使用频率
- **销售趋势**: 日均订单数和销售额

### 3. 地域分析模块
- **地区销售分布**: 各地区销售额排行
- **重点地区识别**: 销售额最高的地区

### 4. AI分析模块
基于数据自动生成：
- 📈 销售趋势分析和评价
- 👥 用户质量评估
- 🎯 重点地区和品类建议
- 💡 针对性优化建议（8条）

## 📄 报告生成

### Excel报告包含以下Sheet：
1. **总体概览** - 关键指标
2. **用户分析** - 用户分层和留存数据
3. **销售分析** - 分类销售和支付方式
4. **地域分析** - 地区销售分布
5. **销售趋势** - 日均数据
6. **AI分析建议** - AI洞察和优化建议

### Word报告包含以下章节：
1. 总体概览
2. 用户分析
3. 销售分析
4. 地域分析
5. 增长分析
6. AI分析洞察
7. 优化建议

## 🔒 功能特性

✅ **无需认证** - 公开API，便于前端集成  
✅ **跨域支持** - 支持CORS，前端直接调用  
✅ **大文件支持** - 最大支持50MB文件  
✅ **多格式支持** - Excel、CSV输入；JSON、Excel、Word输出  
✅ **AI驱动分析** - 自动生成洞察和建议  
✅ **易于扩展** - 清晰的分层架构便于添加新功能  

## 📋 配置项

在`application.yaml`中可配置：
```yaml
server.port: 8080                          # 服务端口
spring.servlet.multipart.max-file-size: 50MB  # 最大文件大小
```

## 🚀 后续扩展方向

1. **数据库集成** - 支持数据持久化
2. **定时任务** - 定期报告生成
3. **用户认证** - OAuth2/JWT认证
4. **实时大屏** - WebSocket推送实时数据
5. **机器学习** - 预测分析和智能推荐
6. **国际化** - 多语言支持

## 📝 许可证

MIT License

## 👨‍💻 贡献指南

欢迎提交Issue和Pull Request！

---

**快开始使用吧！** 🚀
