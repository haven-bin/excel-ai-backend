# SaaS通用数据分析架构设计文档

## 🎯 设计目标

克服原设计的限制，构建一个真正的SaaS平台，支持：
- ✅ **任意Excel/CSV格式** - 不限制于特定列结构
- ✅ **自定义列映射** - 用户可自定义哪些列对应哪些字段
- ✅ **灵活数据转换** - 清洗、格式化、计算转换
- ✅ **模板化配置** - 预置常用模板，支持自定义
- ✅ **智能字段识别** - 自动检测和匹配列
- ✅ **行业通用** - 适配电商、SaaS、制造、医疗等各行业

---

## 📊 核心架构

### 新增核心模型

```
1. ColumnMapping (列映射)
   ├─ sourceColumn: Excel中的列名
   ├─ targetField: 系统中的字段名
   ├─ dataType: 数据类型 (String/Number/Date)
   └─ defaultValue: 默认值

2. DynamicDataRecord (动态数据记录)
   ├─ fields: Map<String, Object> - 任意字段组合
   ├─ rowNumber: 行号（用于追踪源头）
   └─ rawData: 原始数据

3. DataTemplate (数据模板)
   ├─ templateId: 模板唯一标识
   ├─ businessType: 业务类型 (电商、SaaS等)
   ├─ fields: 支持的字段列表
   ├─ columnMappings: 列映射规则
   ├─ transformRules: 数据转换规则
   └─ isBuiltIn: 是否预置模板

4. DataTransformRule (数据转换规则)
   ├─ transformType: 转换类型 (trim/uppercase/parse_date等)
   ├─ parameters: 转换参数
   └─ errorHandling: 失败处理方式
```

### 工作流程

```
┌─────────────────────────────────────────────────────────────┐
│                   1. 用户上传文件                            │
│              (可以是任意格式的Excel/CSV)                     │
└──────────────────────┬──────────────────────────────────────┘
                       │
                       ▼
┌─────────────────────────────────────────────────────────────┐
│          2. 选择模板或提供自定义映射配置                      │
│          - 使用预置模板（电商、通用等）                      │
│          - 或上传自定义列映射关系                            │
└──────────────────────┬──────────────────────────────────────┘
                       │
                       ▼
┌─────────────────────────────────────────────────────────────┐
│       3. DynamicFileProcessingService 处理文件               │
│          - 解析Excel/CSV头行                                │
│          - 智能匹配列名到系统字段                            │
│          - 支持精确匹配和模糊匹配                            │
│          - 转换为 List<DynamicDataRecord>                    │
└──────────────────────┬──────────────────────────────────────┘
                       │
                       ▼
┌─────────────────────────────────────────────────────────────┐
│       4. 应用数据转换规则                                     │
│          - Trim/大小写转换                                  │
│          - 日期格式解析                                      │
│          - 数值类型转换                                      │
│          - 正则表达式提取                                    │
└──────────────────────┬──────────────────────────────────────┘
                       │
                       ▼
┌─────────────────────────────────────────────────────────────┐
│       5. DynamicAnalysisService 进行分析                     │
│          - 自动识别字段类型（数值/文本/日期）                │
│          - 对数值字段：求和、平均、最大最小                  │
│          - 对文本字段：去重计数、频率统计                    │
│          - 对日期字段：时间跨度、分布                        │
│          - 生成跨字段统计                                    │
└──────────────────────┬──────────────────────────────────────┘
                       │
                       ▼
┌─────────────────────────────────────────────────────────────┐
│               6. 返回详细分析结果                             │
│          {                                                  │
│            "totalRecords": 1000,                             │
│            "fields": ["orderId", "amount", "category"],      │
│            "field_amount": {                                 │
│              "type": "numeric",                              │
│              "sum": 100000,                                  │
│              "average": 100,                                 │
│              "max": 5000,                                    │
│              "min": 10                                       │
│            },                                                │
│            "field_category": {                               │
│              "type": "text",                                 │
│              "uniqueCount": 50,                              │
│              "topValues": {...}                              │
│            }                                                 │
│          }                                                   │
└─────────────────────────────────────────────────────────────┘
```

---

## 🚀 API端点设计

### 1. 通用分析端点 (使用预置模板)

```http
POST /api/dynamic/analyze
Content-Type: multipart/form-data

Parameters:
  - file: Excel/CSV文件
  - templateId: 模板ID (ecommerce/saas/generic等)

Response:
{
  "status": "success",
  "records_count": 1000,
  "template_id": "ecommerce",
  "analysis": {
    "totalRecords": 1000,
    "fields": ["orderId", "amount", "category"],
    "field_orderId": {...},
    "field_amount": {...},
    ...
  },
  "sample_data": {
    "fields": {
      "orderId": "ORD001",
      "amount": 99.99,
      "category": "电子产品"
    }
  }
}
```

### 2. 自定义映射分析端点

```http
POST /api/dynamic/analyze-with-mapping
Content-Type: application/json

Body:
{
  "templateId": "custom_xxx",
  "templateName": "我的自定义模板",
  "businessType": "custom",
  "fields": [
    {
      "fieldName": "订单号",
      "fieldType": "String",
      "description": "订单唯一标识",
      "required": true
    },
    {
      "fieldName": "金额",
      "fieldType": "BigDecimal",
      "description": "订单金额",
      "required": true
    }
  ],
  "columnMappings": [
    {
      "sourceColumn": "订单号",
      "targetField": "订单号",
      "dataType": "String",
      "required": true
    },
    {
      "sourceColumn": "金额",
      "targetField": "金额",
      "dataType": "BigDecimal",
      "required": true
    }
  ],
  "transformRules": {
    "金额": {
      "transformType": "parse_number",
      "parameters": {},
      "optional": false,
      "errorHandling": "useDefault",
      "defaultValue": 0
    }
  }
}
```

### 3. 获取可用模板列表

```http
GET /api/dynamic/templates

Response:
{
  "status": "success",
  "templates": [
    {
      "id": "generic",
      "name": "通用模板",
      "businessType": "generic",
      "description": "支持任意字段结构"
    },
    {
      "id": "ecommerce",
      "name": "电商数据模板",
      "businessType": "ecommerce",
      "description": "适用于电商订单、销售数据分析"
    }
  ],
  "total": 2
}
```

### 4. 获取模板详情

```http
GET /api/dynamic/templates/{templateId}

Response:
{
  "status": "success",
  "template": {
    "templateId": "ecommerce",
    "templateName": "电商数据模板",
    "fields": [...],
    "columnMappings": [...],
    "transformRules": {...}
  }
}
```

### 5. 创建自定义模板

```http
POST /api/dynamic/templates
Content-Type: application/json

Body: {
  "templateName": "我的数据模板",
  "businessType": "custom",
  "fields": [...],
  "columnMappings": [...]
}

Response:
{
  "status": "success",
  "templateId": "custom_a1b2c3d4",
  "message": "模板创建成功"
}
```

### 6. 健康检查

```http
GET /api/dynamic/health

Response:
{
  "status": "UP",
  "message": "动态分析服务运行中",
  "templates_count": 5
}
```

---

## 💡 核心特性详解

### 1. 智能列匹配

系统支持三种列匹配方式（按优先级）：

```java
// 方式1: 精确匹配
"订单号" -> "orderId" ✅ 完美匹配

// 方式2: 模糊匹配
"Order ID" -> "订单号" ✅ 包含匹配
"ID" -> "orderId" ✅ 部分匹配

// 方式3: 动态映射
"未知列名" -> "未知列名" ✅ 保留原列名，作为新字段
```

### 2. 灵活的数据转换

支持的转换类型：

```java
enum TransformType {
    trim,           // 移除前后空格
    uppercase,      // 转大写
    lowercase,      // 转小写
    parse_date,     // 解析日期
    parse_number,   // 解析数字
    regex,          // 正则提取
    custom          // 自定义函数
}
```

示例配置：

```json
{
  "transformRules": {
    "订单时间": {
      "transformType": "parse_date",
      "parameters": {
        "format": "yyyy-MM-dd HH:mm:ss"
      },
      "errorHandling": "useDefault",
      "defaultValue": null
    },
    "金额": {
      "transformType": "parse_number",
      "parameters": {},
      "errorHandling": "throwError"
    }
  }
}
```

### 3. 自动数据类型识别

系统根据首行数据自动识别字段类型：

```java
Object firstValue = values.get(0);

if (firstValue instanceof Number)   // -> type: "numeric"
if (firstValue instanceof String)   // -> type: "text"
if (firstValue instanceof Date)     // -> type: "date"
```

### 4. 字段级分析

#### 对数值字段：
- Sum（求和）
- Average（平均值）
- Max/Min（最大最小值）
- Count（非空数量）

#### 对文本字段：
- UniqueCount（去重计数）
- TopValues（频率排名前5）
- AvgLength（平均长度）
- MaxLength/MinLength（最大最小长度）

#### 对日期字段：
- Earliest（最早日期）
- Latest（最晚日期）
- Span（时间跨度/天）

### 5. 跨字段分析

```json
{
  "total_amount": 100000,        // 金额字段总和
  "unique_category": 50,         // 分类字段去重计数
  "total_quantity": 5000,        // 数量字段总和
  "field_region": {              // 地区字段分析
    "type": "text",
    "uniqueCount": 30,
    "topValues": {
      "北京": 200,
      "上海": 180,
      ...
    }
  }
}
```

---

## 🏗️ SaaS应用场景

### 场景1：电商平台

```
用户上传：任意格式的销售数据
   ↓
系统自动匹配列（订单号、金额、日期等）
   ↓
自动生成电商分析（销售额、订单数、转化率等）
   ↓
返回随时可用的分析报表
```

### 场景2：SaaS应用统计

```
用户上传：用户行为数据
列名可能是：[user_id, event_name, timestamp, event_value]
   ↓
系统自动识别
   ↓
生成：活跃用户、事件分布、时间趋势
   ↓
无需编码，即插即用
```

### 场景3：供应链数据

```
用户上传：采购/库存数据
列名可能完全不同（采购单号/订单ID，采购金额/成本等）
   ↓
系统模糊匹配列
   ↓
用户提供自定义映射
   ↓
自动分析：采购趋势、成本统计、库存预警
```

### 场景4：医疗数据

```
用户上传：患者就诊记录
包含：患者ID、就诊日期、检查项目、费用
   ↓
系统支持日期格式转换（多种格式）
   ↓
生成：就诊人数、费用统计、就诊趋势、科室分布
```

---

## 🔄 与原始设计的对比

| 特性 | 原始设计 | 新SaaS设计 |
|------|---------|----------|
| 列结构 | ❌ 固定12列 | ✅ 任意字段 |
| 列名限制 | ❌ 必须精确匹配 | ✅ 支持模糊匹配 |
| 用户配置 | ❌ 无 | ✅ 灵活配置 |
| 数据转换 | ❌ 无 | ✅ 完整支持 |
| 模板系统 | ❌ 无 | ✅ 预置+自定义 |
| 适用行业 | ❌ 电商专用 | ✅ 各行业通用 |
| 扩展性 | ❌ 低 | ✅ 高 |
| SaaS就绪 | ❌ 否 | ✅ 是 |

---

## 📈 使用场景示例

### 示例1：用户上传非标Excel

**用户数据文件：**
```
订单ID | 客户名 | 交易额 | 交易日期
ORD001 | 张三   | 999.9 | 2026-03-18
ORD002 | 李四   | 1299  | 2026-03-17
```

**请求** (使用电商模板自动匹配):
```bash
curl -X POST "http://localhost:8080/api/dynamic/analyze?templateId=ecommerce" \
  -F "file=@sales.xlsx"
```

**响应**：
```json
{
  "status": "success",
  "records_count": 2,
  "analysis": {
    "totalRecords": 2,
    "field_交易额": {
      "type": "numeric",
      "sum": 2298.9,
      "average": 1149.45,
      "max": 1299,
      "min": 999.9
    },
    "field_客户名": {
      "type": "text",
      "uniqueCount": 2,
      "topValues": {"张三": 1, "李四": 1}
    }
  }
}
```

### 示例2：用户上传自定义格式

**用户数据文件：**
```
产品代码 | 产品名 | 销量 | 销售收入 | 日期
P001     | XYZ   | 100  | 50000   | 2026-03-18
```

**JSON配置**:
```json
{
  "templateName": "库存管理",
  "businessType": "inventory",
  "columnMappings": [
    {
      "sourceColumn": "产品代码",
      "targetField": "product_id",
      "dataType": "String"
    },
    {
      "sourceColumn": "销量",
      "targetField": "quantity",
      "dataType": "Integer"
    },
    {
      "sourceColumn": "销售收入",
      "targetField": "revenue",
      "dataType": "BigDecimal"
    }
  ]
}
```

**请求**:
```bash
curl -X POST "http://localhost:8080/api/dynamic/analyze-with-mapping" \
  -H "Content-Type: multipart/form-data" \
  -F "file=@inventory.xlsx" \
  -F "config=@config.json"
```

---

## 🔐 数据安全

建议的安全措施：

1. **行级权限** - 每个用户只能访问自己的数据和模板
2. **模板隔离** - 预置模板与用户自定义模板分离
3. **数据加密** - 敏感数据在传输和存储时加密
4. **审计日志** - 记录所有上传、分析、导出操作
5. **速率限制** - 限制单用户的分析请求频率

---

## 📦 存储建议

### 模板持久化

```sql
-- 数据库表设计
CREATE TABLE data_templates (
    id VARCHAR(50) PRIMARY KEY,
    user_id VARCHAR(50),
    name VARCHAR(255),
    business_type VARCHAR(50),
    config JSON,
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    usage_count INT,
    is_built_in BOOLEAN
);

CREATE TABLE analysis_history (
    id VARCHAR(50) PRIMARY KEY,
    user_id VARCHAR(50),
    template_id VARCHAR(50),
    file_name VARCHAR(255),
    record_count INT,
    result JSON,
    created_at TIMESTAMP
);
```

### 当前实现

- ✅ 模板存储在内存 HashMap（演示用）
- 💡 建议升级：迁移到数据库或文件系统

---

## ✨ 未来扩展方向

1. **模板市场** - 用户分享和下载社区模板
2. **可视化配置** - 拖拽式列映射配置UI
3. **高级转换** - 支持自定义转换函数
4. **实时预览** - 上传时即时预览示例数据
5. **批量分析** - 同时上传多个文件
6. **定时任务** - 定期自动分析和报告
7. **AI推荐** - 基于数据自动推荐最适合的模板
8. **多语言** - 支持不同语言的列名识别
9. **数据去重** - 自动识别和去除重复记录

---

## 🎓 开发者指南

### 添加新的业务类型

```java
// 在 DynamicAnalysisController.initializeBuiltInTemplates() 中

DataTemplate customTemplate = new DataTemplate();
customTemplate.setTemplateId("custom_industry");
customTemplate.setTemplateName("行业名称");
customTemplate.setBusinessType("custom_industry");

// 定义字段
customTemplate.setFields(Arrays.asList(
    new FieldDefinition("field1", "String", "描述", true, null),
    new FieldDefinition("field2", "BigDecimal", "描述", true, null)
));

// 定义列映射
customTemplate.setColumnMappings(Arrays.asList(
    new ColumnMapping("col1", "field1", "String", true, null, "描述"),
    new ColumnMapping("col2", "field2", "BigDecimal", true, null, "描述")
));

templateStore.put("custom_industry", customTemplate);
```

---

**项目已升级为真正的SaaS架构！🎉**

现在系统可以处理任意格式的数据，通用性大幅提升！
