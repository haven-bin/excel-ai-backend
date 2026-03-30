# SaaS动态分析 - 快速使用指南

## ✨ 亮点

✅ **支持任意Excel/CSV格式** - 不再受固定列结构限制  
✅ **自动列匹配** - 系统智能识别和配对列  
✅ **自定义映射** - 复杂情况可手动配置  
✅ **灵活数据转换** - 清洗、格式化、计算  
✅ **预置模板** - 开箱即用  
✅ **真正的SaaS** - 真正支持多行业、多场景

---

## 🚀 三种使用方式

### 方式1️⃣：自动分析（推荐用于快速测试）

适合：不需要特殊配置，用户数据格式相对标准

**PowerShell脚本**：
```powershell
# 1. 启动应用
$env:JAVA_HOME="B:\software\jdk17"
cd b:\workpace\excel-ai-backend
.\mvnw.cmd spring-boot:run &

# 2. 等待应用启动（约15秒）
Start-Sleep -Seconds 15

# 3. 测试健康检查
$health = Invoke-RestMethod "http://localhost:8080/api/dynamic/health"
Write-Host "服务状态: $($health.status)"
Write-Host "模板数量: $($health.templates_count)"

# 4. 查看可用模板
$templates = Invoke-RestMethod "http://localhost:8080/api/dynamic/templates"
Write-Host "可用模板列表:"
foreach ($template in $templates.templates) {
    Write-Host "  - $($template.name) ($($template.id)): $($template.description)"
}

# 5. 上传文件进行通用分析
$form = @{
    file = Get-Item "sample_data.csv"
}
$result = Invoke-RestMethod "http://localhost:8080/api/dynamic/analyze?templateId=generic" `
    -Method Post -Form $form
Write-Host "分析结果:"
$result | ConvertTo-Json | Write-Host

# 6. 电商模板分析
$result_ecommerce = Invoke-RestMethod "http://localhost:8080/api/dynamic/analyze?templateId=ecommerce" `
    -Method Post -Form $form
Write-Host "电商模板分析:"
Write-Host "  总记录数: $($result_ecommerce.records_count)"
Write-Host "  分析字段: $($result_ecommerce.analysis.fields -join ', ')"
```

**cURL命令**：
```bash
# 查看可用模板
curl -X GET "http://localhost:8080/api/dynamic/templates"

# 使用通用模板分析
curl -X POST "http://localhost:8080/api/dynamic/analyze?templateId=generic" \
  -F "file=@sample_data.csv"

# 使用电商模板分析
curl -X POST "http://localhost:8080/api/dynamic/analyze?templateId=ecommerce" \
  -F "file=@sample_data.csv"
```

### 方式2️⃣：自定义映射分析（用于复杂场景）

适合：用户数据格式与预置模板差异大

**场景**：用户的Excel列名是中文，且结构完全不同

用户的数据：
```
订单编码 | 消费者   | 消费金额 | 消费日期      | 地区
ORD-001 | 客户甲   | 1500.00 | 2026/03/18   | 华东
ORD-002 | 客户乙   | 2500.00 | 2026/03/17   | 华北
```

**PowerShell脚本**：
```powershell
# 创建自定义映射配置
$customConfig = @{
    templateName = "我的销售数据"
    businessType = "sales_custom"
    columnMappings = @(
        @{
            sourceColumn = "订单编码"
            targetField = "orderNo"
            dataType = "String"
            required = $true
        },
        @{
            sourceColumn = "消费者"
            targetField = "customer"
            dataType = "String"
            required = $true
        },
        @{
            sourceColumn = "消费金额"
            targetField = "amount"
            dataType = "BigDecimal"
            required = $true
        },
        @{
            sourceColumn = "消费日期"
            targetField = "orderDate"
            dataType = "Date"
            required = $true
        },
        @{
            sourceColumn = "地区"
            targetField = "region"
            dataType = "String"
            required = $false
        }
    )
    transformRules = @{
        amount = @{
            transformType = "parse_number"
            parameters = @{}
            optional = $false
            errorHandling = "useDefault"
            defaultValue = 0
        }
        orderDate = @{
            transformType = "parse_date"
            parameters = @{
                format = "yyyy/MM/dd"
            }
            optional = $true
            errorHandling = "skip"
        }
    }
} | ConvertTo-Json

# 保存配置到文件
$customConfig | Out-File "custom_mapping.json"

# 上传文件并应用自定义映射
$form = @{
    file = Get-Item "user_sales_data.xlsx"
}

$result = Invoke-RestMethod "http://localhost:8080/api/dynamic/analyze-with-mapping" `
    -Method Post `
    -Headers @{"Content-Type"="multipart/form-data"} `
    -Form $form `
    -Body $customConfig

Write-Host "自定义分析结果:"
$result | ConvertTo-Json -Depth 10 | Write-Host
```

**Node.js示例**：
```javascript
const FormData = require('form-data');
const fs = require('fs');
const axios = require('axios');

const customMapping = {
  templateName: "我的销售数据",
  businessType: "sales_custom",
  columnMappings: [
    { sourceColumn: "订单编码", targetField: "orderNo", dataType: "String" },
    { sourceColumn: "消费金额", targetField: "amount", dataType: "BigDecimal" },
    { sourceColumn: "消费日期", targetField: "orderDate", dataType: "Date" }
  ],
  transformRules: {
    orderDate: {
      transformType: "parse_date",
      parameters: { format: "yyyy/MM/dd" }
    }
  }
};

const form = new FormData();
form.append('file', fs.createReadStream('user_sales_data.xlsx'));
form.append('template', JSON.stringify(customMapping));

axios.post('http://localhost:8080/api/dynamic/analyze-with-mapping', form, {
  headers: form.getHeaders()
}).then(response => {
  console.log('分析结果:', JSON.stringify(response.data, null, 2));
}).catch(error => {
  console.error('分析失败:', error);
});
```

### 方式3️⃣：先创建模板，再重复使用

适合：需要对多个文件使用相同配置

**步骤1：创建模板**
```powershell
$templateConfig = @{
    templateName = "库存管理模板"
    businessType = "inventory"
    columnMappings = @(
        @{
            sourceColumn = "SKU"
            targetField = "productCode"
            dataType = "String"
            required = $true
        },
        @{
            sourceColumn = "库存数量"
            targetField = "quantity"
            dataType = "Integer"
            required = $true
        },
        @{
            sourceColumn = "库价"
            targetField = "price"
            dataType = "BigDecimal"
            required = $true
        }
    )
} | ConvertTo-Json

$templateResponse = Invoke-RestMethod "http://localhost:8080/api/dynamic/templates" `
    -Method Post `
    -Headers @{"Content-Type"="application/json"} `
    -Body $templateConfig

Write-Host "模板创建成功！"
$newTemplateId = $templateResponse.templateId
Write-Host "模板ID: $newTemplateId"

# 保存模板ID供后续使用
$newTemplateId | Out-File "template_id.txt"
```

**步骤2：使用创建好的模板分析多个文件**
```powershell
$templateId = Get-Content "template_id.txt"

# 分析文件1
$form1 = @{ file = Get-Item "inventory_2026_03_18.xlsx" }
$result1 = Invoke-RestMethod "http://localhost:8080/api/dynamic/analyze?templateId=$templateId" `
    -Method Post -Form $form1

# 分析文件2
$form2 = @{ file = Get-Item "inventory_2026_03_17.xlsx" }
$result2 = Invoke-RestMethod "http://localhost:8080/api/dynamic/analyze?templateId=$templateId" `
    -Method Post -Form $form2

Write-Host "两个文件分析完成"
```

---

## 📊 使用场景分析

### 场景A：电商平台用户

**用户上传**：销售数据 (可能来自不同来源)
```
订单ID | 买家昵称 | 商品销售额 | 成交时间
```

**建议使用**：电商模板 (`templateId=ecommerce`)

```powershell
Invoke-RestMethod "http://localhost:8080/api/dynamic/analyze?templateId=ecommerce" `
    -Method Post -Form @{ file = Get-Item "sales.xlsx" }
```

**获得分析**：
- 总销售额、平均订单值、订单数
- 热销品类、地区分布
- 时间趋势（日均销售）

---

### 场景B：SaaS运营用户

**用户上传**：用户行为日志 (格式可能各不相同)
```
user_id | action | timestamp | value
```

**建议使用**：通用模板 (`templateId=generic`)

```powershell
Invoke-RestMethod "http://localhost:8080/api/dynamic/analyze?templateId=generic" `
    -Method Post -Form @{ file = Get-Item "events.csv" }
```

**获得分析**：
- 唯一用户数、事件总数
- 每个action的分布
- 时间范围跨度

---

### 场景C：制造业库存用户

**用户上传**：库存数据 (格式完全自定义)
```
产品代码编号 | 现有库货数 | 单价RMB | 最后补货日期
```

**建议流程**：
1. 创建自定义映射模板
2. 保存模板ID
3. 重复使用该模板分析后续数据

```powershell
# 第一次：创建映射
$template = @{
    templateName = "库存管理"
    columnMappings = @(
        @{ sourceColumn = "产品代码编号"; targetField = "productCode"; dataType = "String" },
        @{ sourceColumn = "现有库货数"; targetField = "quantity"; dataType = "Integer" }
    )
} | ConvertTo-Json

$tpl = Invoke-RestMethod "http://localhost:8080/api/dynamic/templates" `
    -Method Post -Body $template
$myTemplateId = $tpl.templateId

# 后续：直接使用
Invoke-RestMethod "http://localhost:8080/api/dynamic/analyze?templateId=$myTemplateId" `
    -Method Post -Form @{ file = Get-Item "inventory_march.xlsx" }
```

---

## 🔍 分析结果解读

### 响应结构

```json
{
  "status": "success",
  "records_count": 100,
  "template_id": "ecommerce",
  "analysis": {
    "totalRecords": 100,                    // 总记录数
    "fields": ["orderId", "amount"],        // 检测到的字段
    
    "field_amount": {                       // 单个字段分析
      "type": "numeric",
      "sum": 50000,                         // 总和
      "average": 500,                       // 平均值
      "max": 9999,                          // 最大值
      "min": 10,                            // 最小值
      "count": 100,                         // 非空计数
      "nonNullCount": 100,
      "nullCount": 0
    },
    
    "field_category": {                     // 文本字段分析
      "type": "text",
      "uniqueCount": 50,                    // 去重计数
      "topValues": {                        // 频率排名
        "电子产品": 25,
        "服装": 15,
        "家居": 10
      },
      "avgLength": 5.2,                     // 文本长度统计
      "maxLength": 15,
      "minLength": 2
    },
    
    "total_amount": 50000,                  // 跨字段统计
    "unique_category": 50
  },
  
  "sample_data": {                          // 样本数据
    "fields": {
      "orderId": "ORD001",
      "amount": 99.99,
      "category": "电子产品"
    }
  }
}
```

### 数值字段指标
- **sum**: 所有值相加
- **average**: 平均值
- **max**: 最大值
- **min**: 最小值
- **count**: 非空数据个数

### 文本字段指标
- **uniqueCount**: 不同值的数量
- **topValues**: 最常见的值及其出现次数（Top 5）
- **avgLength**: 平均文本长度
- **maxLength/minLength**: 最长/最短文本长度

---

## 🎯 常见问题

**Q: 我的Excel列名是英文，系统能识别吗？**  
A: 可以！系统支持模糊匹配。例如"Order ID"会自动匹配到"orderId"。

**Q: 日期格式不标准怎么办？**  
A: 使用自定义映射，在转换规则中指定日期格式（如`yyyy/MM/dd`）。

**Q: 能否处理有空行的文件？**  
A: 可以。系统会自动跳过完全空的行。

**Q: 分析是否支持中文列名？**  
A: 完全支持！支持任意语言的列名。

**Q: 文件大小有限制吗？**  
A: application.yaml中配置为50MB。可根据需要调整。

---

## ⚙️ 接下来

1. **启动应用** `.\mvnw.cmd spring-boot:run`
2. **选择使用方式** (上面三种之一)
3. **准备数据文件** (Excel或CSV)
4. **发送请求** (使用上面的脚本示例)
5. **获得分析结果** 🎉

---

**现在您拥有一个真正的SaaS数据分析平台！**

无需修改代码，只需配置模板，支持任意格式的数据。

Happy analyzing! 📊✨
