# 分类管理 API 快速参考

## 接口列表

### 1. 新增分类

```http
POST /admin/category
Content-Type: application/json
token: {JWT_TOKEN}

{
  "type": 1,
  "name": "川菜",
  "sort": 1
}
```

**响应**：
```json
{
  "code": 1,
  "msg": null,
  "data": null
}
```

---

### 2. 分类分页查询

```http
GET /admin/category/page?page=1&pageSize=10&name=川&type=1
token: {JWT_TOKEN}
```

**参数说明**：
- `page`: 页码（必需）
- `pageSize`: 每页记录数（必需）
- `name`: 分类名称（可选，模糊查询）
- `type`: 分类类型（可选，1-菜品 2-套餐）

**响应**：
```json
{
  "code": 1,
  "msg": null,
  "data": {
    "total": 10,
    "records": [
      {
        "id": 1,
        "type": 1,
        "name": "川菜",
        "sort": 1,
        "status": 0,
        "createTime": "2025-10-22 10:00:00",
        "updateTime": "2025-10-22 10:00:00"
      }
    ]
  }
}
```

---

### 3. 修改分类

```http
PUT /admin/category
Content-Type: application/json
token: {JWT_TOKEN}

{
  "id": 1,
  "type": 1,
  "name": "川菜",
  "sort": 1,
  "status": 1
}
```

**响应**：
```json
{
  "code": 1,
  "msg": null,
  "data": null
}
```

---

### 4. 启用/禁用分类

```http
POST /admin/category/status/1?id=1
token: {JWT_TOKEN}
```

**参数说明**：
- 路径参数 `{status}`: 0-禁用，1-启用
- 查询参数 `id`: 分类ID

**响应**：
```json
{
  "code": 1,
  "msg": null,
  "data": null
}
```

---

### 5. 删除分类

```http
DELETE /admin/category?id=1
token: {JWT_TOKEN}
```

**⚠️ 注意**：使用查询参数，不是路径参数！

**响应成功**：
```json
{
  "code": 1,
  "msg": null,
  "data": null
}
```

**响应失败（有关联数据）**：
```json
{
  "code": 0,
  "msg": "当前分类关联了菜品，不能删除",
  "data": null
}
```

---

### 6. 根据类型查询分类列表

```http
GET /admin/category/list?type=1
token: {JWT_TOKEN}
```

**参数说明**：
- `type`: 分类类型（可选，1-菜品 2-套餐）

**响应**：
```json
{
  "code": 1,
  "msg": null,
  "data": [
    {
      "id": 1,
      "type": 1,
      "name": "川菜",
      "sort": 1,
      "status": 1
    }
  ]
}
```

**说明**：只返回启用状态（status=1）的分类，按 sort 升序排列

---

## 前端调用示例

### Axios 调用

```javascript
// 1. 新增分类
axios.post('/api/category', {
  type: 1,
  name: '川菜',
  sort: 1
})

// 2. 分页查询
axios.get('/api/category/page', {
  params: {
    page: 1,
    pageSize: 10,
    name: '川',
    type: 1
  }
})

// 3. 修改分类
axios.put('/api/category', {
  id: 1,
  type: 1,
  name: '川菜',
  sort: 1,
  status: 1
})

// 4. 启用/禁用
axios.post(`/api/category/status/1`, null, {
  params: { id: 1 }
})

// 5. 删除分类（⚠️ 使用查询参数）
axios.delete('/api/category', {
  params: { id: 1 }
})

// 6. 查询分类列表
axios.get('/api/category/list', {
  params: { type: 1 }
})
```

---

## PowerShell 测试脚本

```powershell
# 设置基础变量
$baseUrl = "http://localhost/api"
$token = "your-jwt-token"

# 1. 新增分类
Invoke-RestMethod -Uri "$baseUrl/category" `
  -Method Post `
  -Headers @{"token"=$token} `
  -ContentType "application/json" `
  -Body '{"type":1,"name":"川菜","sort":1}'

# 2. 分页查询
Invoke-RestMethod -Uri "$baseUrl/category/page?page=1&pageSize=10" `
  -Method Get `
  -Headers @{"token"=$token}

# 3. 修改分类
Invoke-RestMethod -Uri "$baseUrl/category" `
  -Method Put `
  -Headers @{"token"=$token} `
  -ContentType "application/json" `
  -Body '{"id":1,"type":1,"name":"川菜","sort":1,"status":1}'

# 4. 启用分类
Invoke-RestMethod -Uri "$baseUrl/category/status/1?id=1" `
  -Method Post `
  -Headers @{"token"=$token}

# 5. 删除分类
Invoke-RestMethod -Uri "$baseUrl/category?id=1" `
  -Method Delete `
  -Headers @{"token"=$token}

# 6. 查询分类列表
Invoke-RestMethod -Uri "$baseUrl/category/list?type=1" `
  -Method Get `
  -Headers @{"token"=$token}
```

---

## 错误码说明

| code | 说明 |
|------|------|
| 1 | 成功 |
| 0 | 失败 |

## 常见错误消息

| 错误消息 | 原因 | 解决方案 |
|----------|------|----------|
| 当前分类关联了菜品，不能删除 | 分类下有菜品 | 先删除或转移菜品 |
| 当前分类关联了套餐，不能删除 | 分类下有套餐 | 先删除或转移套餐 |
| 系统错误：Request method 'DELETE' not supported | DELETE 请求方式错误 | 使用查询参数而非路径参数 |
| 未登录 | token 无效或过期 | 重新登录获取 token |

---

## 数据字典

### 分类类型（type）

| 值 | 说明 |
|----|------|
| 1 | 菜品分类 |
| 2 | 套餐分类 |

### 分类状态（status）

| 值 | 说明 |
|----|------|
| 0 | 禁用 |
| 1 | 启用 |

---

## 业务规则

1. **新增分类**：默认状态为禁用（status=0）
2. **分类名称**：在同一类型下必须唯一（数据库约束）
3. **删除限制**：有关联菜品或套餐的分类不能删除
4. **列表查询**：只返回启用状态的分类
5. **排序规则**：sort 值越小越靠前

---

## 注意事项

⚠️ **重要变更**：删除接口使用查询参数而非路径参数！

```javascript
// ❌ 错误方式
axios.delete(`/api/category/${id}`)

// ✅ 正确方式
axios.delete('/api/category', { params: { id } })
```
