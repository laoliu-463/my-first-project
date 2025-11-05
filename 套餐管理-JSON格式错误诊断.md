# 套餐管理 - JSON格式错误诊断

## 错误信息
```json
{
  "code": 0,
  "data": null,
  "msg": "请求数据格式错误，请检查JSON格式"
}
```

## 错误原因
这个错误是由`HttpMessageNotReadableException`异常触发的，说明前端发送的请求数据有问题。

## 可能的原因

### 1. 新增套餐时JSON格式错误
如果是在点击"新建套餐"并保存时出现，检查：
- 套餐价格是否为数字类型
- 套餐分类ID是否存在
- 套餐状态是否为0或1
- setmealDishes数组格式是否正确

**正确的JSON格式：**
```json
{
  "name": "测试套餐",
  "categoryId": 12,
  "price": 99.00,
  "status": 0,
  "description": "测试套餐描述",
  "image": "https://example.com/image.jpg",
  "setmealDishes": [
    {
      "dishId": 46,
      "name": "菜品名称",
      "price": 10.00,
      "copies": 1
    }
  ]
}
```

### 2. 修改套餐时JSON格式错误
如果是在点击"修改"并保存时出现，检查：
- 是否包含套餐ID
- 其他字段格式同新增

**正确的JSON格式：**
```json
{
  "id": 1,
  "name": "修改后的套餐",
  "categoryId": 12,
  "price": 99.00,
  "status": 1,
  "description": "修改后的描述",
  "image": "https://example.com/image.jpg",
  "setmealDishes": [
    {
      "dishId": 46,
      "name": "菜品名称",
      "price": 10.00,
      "copies": 1
    }
  ]
}
```

### 3. 前端代码问题
可能是前端在发送请求时：
- 没有设置正确的Content-Type头（application/json）
- 数据序列化错误
- 发送了空对象或undefined

## 诊断步骤

### 步骤1：确定错误发生的位置
请告诉我您是在执行以下哪个操作时遇到这个错误：
1. 打开套餐管理页面时
2. 点击"新建套餐"按钮时
3. 填写套餐信息并保存时
4. 点击"修改"按钮时
5. 修改套餐信息并保存时
6. 其他操作

### 步骤2：检查浏览器控制台
1. 打开浏览器开发者工具（F12）
2. 切换到"Network"（网络）标签
3. 重现错误
4. 查找失败的请求（红色显示）
5. 点击该请求，查看：
   - Request Headers（请求头）
   - Request Payload（请求数据）
   - Response（响应）

### 步骤3：检查后端日志
查看后端控制台输出，应该会有详细的错误堆栈信息，类似：
```
ERROR: HTTP消息不可读异常：...
```

## 临时解决方案

### 方案1：使用SQL直接插入套餐数据
如果是新增套餐时出错，可以先使用SQL脚本：
```sql
-- 使用 简易套餐数据插入.sql 文件
```

### 方案2：使用API测试工具
使用Postman或HTTP文件测试API，确保后端功能正常：
```http
POST http://localhost:8080/admin/setmeal
Content-Type: application/json
token: YOUR_TOKEN

{
  "name": "测试套餐",
  "categoryId": 12,
  "price": 99.00,
  "status": 0,
  "description": "测试",
  "image": "https://example.com/test.jpg",
  "setmealDishes": []
}
```

## 常见的JSON格式错误

### 错误1：价格格式错误
```json
// ❌ 错误：价格包含非数字字符
{"price": "¥99.00"}

// ✅ 正确：价格为数字
{"price": 99.00}
```

### 错误2：日期格式错误
```json
// ❌ 错误：日期格式不匹配
{"createTime": "2024/10/29"}

// ✅ 正确：使用后端期望的格式或不传
{"createTime": "2024-10-29 12:00:00"}
// 或者
{}  // 让后端自动填充createTime
```

### 错误3：数组格式错误
```json
// ❌ 错误：不是有效的JSON数组
{"setmealDishes": "菜品1,菜品2"}

// ✅ 正确：使用JSON数组
{"setmealDishes": [
  {"dishId": 1, "name": "菜品1", "price": 10, "copies": 1}
]}
```

### 错误4：布尔值/数字混淆
```json
// ❌ 错误：状态应该是数字
{"status": "1"}

// ✅ 正确：状态为数字
{"status": 1}
```

## 需要更多信息

为了更准确地诊断问题，请提供：
1. **具体操作步骤**：您在做什么操作时出现这个错误
2. **浏览器控制台截图**：Network标签中失败请求的详细信息
3. **后端日志**：控制台输出的错误堆栈信息

有了这些信息，我可以更精确地定位和解决问题。

