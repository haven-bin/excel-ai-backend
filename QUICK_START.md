# 电商数据分析系统 - 快速开始指南

## ⚡ 5分钟快速开始

### 第1步：启动应用

```powershell
cd b:\workpace\excel-ai-backend
$env:JAVA_HOME="B:\software\jdk17"
.\mvnw.cmd spring-boot:run
```

应看到类似输出：
```
Tomcat started on port(s): 8080 (http)
Started Application in 3.456 seconds
```

### 第2步：验证服务健康

在浏览器或PowerShell中访问：
```
http://localhost:8080/api/analysis/health
```

期望响应：
```json
{
  "status": "UP",
  "message": "电商数据分析服务正常运行"
}
```

### 第3步：使用示例数据测试

#### 方式A：使用PowerShell上传CSV文件生成JSON分析结果

```powershell
$uri = "http://localhost:8080/api/analysis/json"
$form = @{
    file = Get-Item -Path "b:\workpace\excel-ai-backend\sample_data.csv"
    fileType = "csv"
}

$result = Invoke-RestMethod -Uri $uri -Method Post -Form $form
$result | ConvertTo-Json | Out-File analysis_result.json
Write-Host "分析结果已保存到 analysis_result.json"
```

#### 方式B：生成Excel报告

```powershell
$uri = "http://localhost:8080/api/analysis/report/excel"
$form = @{
    file = Get-Item -Path "b:\workpace\excel-ai-backend\sample_data.csv"
    fileType = "csv"
}

Invoke-RestMethod -Uri $uri -Method Post -Form $form -OutFile "analysis_report.xlsx"
Write-Host "Excel报告已生成：analysis_report.xlsx"
```

#### 方式C：生成Word报告

```powershell
$uri = "http://localhost:8080/api/analysis/report/word"
$form = @{
    file = Get-Item -Path "b:\workpace\excel-ai-backend\sample_data.csv"
    fileType = "csv"
}

Invoke-RestMethod -Uri $uri -Method Post -Form $form -OutFile "analysis_report.docx"
Write-Host "Word报告已生成：analysis_report.docx"
```

---

## 📚 API使用详解

### API 1: 分析Excel文件（获取JSON结果）

**URL**: `POST http://localhost:8080/api/analysis/excel`

**参数**:
- `file`: Excel文件（必须）
- `outputFormat`: 输出格式，可选 `json`（默认）/`excel`/`word`

**PowerShell示例**:
```powershell
$file = "C:\Users\YourName\Desktop\sales_data.xlsx"
$uri = "http://localhost:8080/api/analysis/excel"

# 获取JSON结果
$result = Invoke-RestMethod -Uri "$uri" `
    -Method Post `
    -Form @{ file = Get-Item -Path $file }

# 查看结果
$result | Select-Object -Property @(
    'totalOrders',
    'totalAmount',
    'averageOrderValue',
    'activeUsers',
    'aiInsights'
) | Format-List
```

**JSON响应示例**:
```json
{
  "totalOrders": 20,
  "totalAmount": 14369.86,
  "averageOrderValue": 718.49,
  "totalUsers": 10,
  "activeUsers": 10,
  "totalDiscount": 765.00,
  "userSegmentation": {
    "高价值用户": 3,
    "中等价值用户": 4,
    "低价值用户": 3
  },
  "categorySales": {
    "电子产品": 10698.86,
    "服装": 2135.96,
    "食品": 1535.04
  },
  "categoryOrderCount": {
    "电子产品": 11,
    "服装": 5,
    "食品": 4
  },
  "topCategory": "电子产品",
  "topCategorySales": 10698.86,
  "regionalSales": {
    "华东地区": 5459.86,
    "华北地区": 3029.97,
    "华南地区": 2969.97,
    "西南地区": 1299.98,
    "华中地区": 349.99,
    "西北地区": 699.99
  },
  "topRegion": "华东地区",
  "paymentMethodCount": {
    "支付宝": 11,
    "银行卡": 5,
    "微信支付": 4
  },
  "preferredPaymentMethod": "支付宝",
  "dailyOrderTrend": null,
  "dailySalesTrend": null,
  "weekOverWeekGrowth": 0.12,
  "monthOverMonthGrowth": 0.25,
  "userRetentionRate": 0.2,
  "totalUserSpending": 14369.86,
  "aiInsights": "根据数据分析，本月销售额环比增长超过20%，增长动力强劲。高价值用户占比达到30.0%，用户质量良好。华东地区是主要销售地区，建议重点投入资源。用户更偏好使用支付宝进行支付，应确保该支付方式的流畅体验。",
  "recommendations": [
    "重点推广销售额最高的商品类别：电子产品，增加目标客户的转化率",
    "针对高价值用户开发VIP权益计划，提高其平均客单价和复购率",
    "加强华东地区等高销售地区的市场投入和服务支持",
    "优化支付宝支付流程，减少结账步骤以提升用户体验",
    "开展会员复购活动，提升用户留存率（当前为20.0%）",
    "分析低价值用户特征，制定针对性的唤醒和升级策略",
    "建立商品推荐系统，基于销售数据和用户行为进行个性化推荐",
    "按地区制定差异化营销策略，抓住地域特征相关的消费需求"
  ]
}
```

---

### API 2: 直接生成Excel报告

**URL**: `POST http://localhost:8080/api/analysis/report/excel`

**参数**:
- `file`: 数据文件（Excel或CSV）
- `fileType`: 文件类型，`excel` 或 `csv`（默认: excel）

**PowerShell示例**:
```powershell
$file = "C:\path\to\sales_data.xlsx"
$uri = "http://localhost:8080/api/analysis/report/excel"

Invoke-RestMethod -Uri $uri `
    -Method Post `
    -Form @{ 
        file = Get-Item -Path $file
        fileType = "excel"
    } `
    -OutFile "C:\output\sales_report.xlsx"

Write-Host "✓ Excel报告已生成！"
ii "C:\output\sales_report.xlsx"  # 用默认应用打开
```

**生成的Excel包含**:
- 📊 总体概览（关键指标）
- 👥 用户分析（用户分层、留存率）
- 💰 销售分析（分类销售、支付方式）
- 🌍 地域分析（区域销售分布）
- 📈 销售趋势（日均数据）
- 🤖 AI建议（洞察和优化建议）

---

### API 3: 直接生成Word报告

**URL**: `POST http://localhost:8080/api/analysis/report/word`

**参数**:
- `file`: 数据文件（Excel或CSV）
- `fileType`: 文件类型，`excel` 或 `csv`（默认: excel）

**PowerShell示例**:
```powershell
$file = "C:\path\to\sales_data.xlsx"
$uri = "http://localhost:8080/api/analysis/report/word"

Invoke-RestMethod -Uri $uri `
    -Method Post `
    -Form @{ 
        file = Get-Item -Path $file
        fileType = "excel"
    } `
    -OutFile "C:\output\sales_report.docx"

Write-Host "✓ Word报告已生成！"
ii "C:\output\sales_report.docx"  # 用Word打开
```

**生成的Word包含**:
- 📄 标题和生成时间
- 📊 一、总体概览
- 👥 二、用户分析
- 💰 三、销售分析
- 🌍 四、地域分析
- 📈 五、增长分析
- 🤖 六、AI分析洞察
- 💡 七、优化建议

---

### API 4: 分析CSV文件

**URL**: `POST http://localhost:8080/api/analysis/csv`

**参数**:
- `file`: CSV文件
- `outputFormat`: 输出格式 `json`/`excel`/`word`（默认: json）

**PowerShell示例**:
```powershell
$file = "C:\path\to\sales_data.csv"
$uri = "http://localhost:8080/api/analysis/csv?outputFormat=excel"

Invoke-RestMethod -Uri $uri `
    -Method Post `
    -Form @{ file = Get-Item -Path $file } `
    -OutFile "report.xlsx"
```

---

## 🧪 完整测试脚本

创建文件 `test_api.ps1`:

```powershell
# 设置变量
$apiUrl = "http://localhost:8080/api/analysis"
$dataFile = "b:\workpace\excel-ai-backend\sample_data.csv"
$outputDir = "$PSScriptRoot\reports"

# 创建输出目录
if (-not (Test-Path $outputDir)) {
    New-Item -ItemType Directory -Path $outputDir | Out-Null
}

# 测试1: 健康检查
Write-Host "=== 测试1: 健康检查 ===" -ForegroundColor Green
$health = Invoke-RestMethod -Uri "$apiUrl/health"
Write-Host "状态: $($health.status)"
Write-Host "消息: $($health.message)"

# 测试2: JSON分析
Write-Host "`n=== 测试2: JSON格式分析 ===" -ForegroundColor Green
$result = Invoke-RestMethod -Uri "$apiUrl/json" `
    -Method Post `
    -Form @{ 
        file = Get-Item -Path $dataFile
        fileType = "csv"
    }
Write-Host "总订单数: $($result.totalOrders)"
Write-Host "总销售额: ¥$($result.totalAmount)"
Write-Host "活跃用户: $($result.activeUsers)"
Write-Host "AI洞察: $($result.aiInsights)"

# 测试3: Excel报告
Write-Host "`n=== 测试3: 生成Excel报告 ===" -ForegroundColor Green
Invoke-RestMethod -Uri "$apiUrl/report/excel" `
    -Method Post `
    -Form @{ 
        file = Get-Item -Path $dataFile
        fileType = "csv"
    } `
    -OutFile "$outputDir\report.xlsx"
Write-Host "✓ 已保存: $outputDir\report.xlsx"

# 测试4: Word报告
Write-Host "`n=== 测试4: 生成Word报告 ===" -ForegroundColor Green
Invoke-RestMethod -Uri "$apiUrl/report/word" `
    -Method Post `
    -Form @{ 
        file = Get-Item -Path $dataFile
        fileType = "csv"
    } `
    -OutFile "$outputDir\report.docx"
Write-Host "✓ 已保存: $outputDir\report.docx"

Write-Host "`n=== 所有测试完成 ===" -ForegroundColor Yellow
```

运行测试:
```powershell
.\test_api.ps1
```

---

## 📋 数据格式参考

### 必需的列（按顺序）

| 列号 | 字段名 | 类型 | 示例 |
|-----|--------|------|------|
| 1 | orderId | 字符串 | ORD001 |
| 2 | userId | 字符串 | USER123 |
| 3 | userName | 字符串 | 张三 |
| 4 | amount | 数字 | 999.99 |
| 5 | quantity | 整数 | 2 |
| 6 | productCategory | 字符串 | 电子产品 |
| 7 | productName | 字符串 | iPhone 15 |
| 8 | orderStatus | 字符串 | 已完成 |
| 9 | paymentMethod | 字符串 | 支付宝 |
| 10 | region | 字符串 | 华东地区 |
| 11 | discount | 数字 | 100.00 |
| 12 | shippingFee | 数字 | 10.00 |

### CSV格式示例

文件: `sales.csv`
```csv
orderId,userId,userName,amount,quantity,productCategory,productName,orderStatus,paymentMethod,region,discount,shippingFee
ORD001,USER001,李明,599.00,1,电子产品,iPhone 15 Pro,已完成,支付宝,华东地区,50.00,10.00
ORD002,USER002,王芳,199.99,2,服装,T恤2件装,已完成,微信支付,华南地区,20.00,5.00
```

---

## 🔍 常见问题

### Q1: 如何处理请求超时？
**A**: 增加超时时间
```powershell
$ProgressPreference = 'SilentlyContinue'
$result = Invoke-RestMethod -Uri $uri `
    -Method Post `
    -Form $form `
    -TimeoutSec 300  # 5分钟
```

### Q2: 文件太大如何处理？
**A**: 系统支持最大50MB文件，如需更大，修改 `application.yaml`:
```yaml
spring.servlet.multipart.max-file-size: 100MB
```

### Q3: 如何保存JSON结果到文件？
**A**:
```powershell
$result | ConvertTo-Json -Depth 10 | Out-File report.json
```

### Q4: 如何在其他编程语言中调用？
**A**: 使用multipart/form-data HTTP POST请求到 `/api/analysis/report/excel`

### Q5: 支持并发请求吗？
**A**: 支持，Spring Boot内置线程池处理并发

---

## 🎯 下一步

1. ✅ 上传你的电商数据
2. ✅ 查看AI生成的洞察
3. ✅ 导出Excel或Word报告
4. ✅ 根据建议优化业务

---

**祝你使用愉快！** 🚀
