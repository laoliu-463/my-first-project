# HTTPClient 接口测试文档

## 📌 文档说明

本文档介绍如何使用各种 HTTP 客户端工具测试苍穹外卖项目的接口。

---

## 🛠️ 测试工具

### 支持的工具

| 工具 | 说明 | 推荐度 | 平台 |
|------|------|--------|------|
| **Swagger UI** | 可视化 API 文档 | ⭐⭐⭐⭐⭐ | Web |
| **IDEA HTTP Client** | IDEA 内置工具 | ⭐⭐⭐⭐⭐ | IDEA |
| **Postman** | 专业 API 测试工具 | ⭐⭐⭐⭐ | 跨平台 |
| **Apifox** | 国产 API 工具 | ⭐⭐⭐⭐ | 跨平台 |
| **curl** | 命令行工具 | ⭐⭐⭐ | 跨平台 |
| **PowerShell** | Windows 脚本 | ⭐⭐⭐ | Windows |

---

## 1️⃣ Swagger UI（推荐）

### 访问地址
```
http://localhost:8080/doc.html
```

### 使用步骤

#### 1. 访问 Swagger UI
打开浏览器访问：http://localhost:8080/doc.html

#### 2. 查看接口分组
- **员工管理接口**
- **店铺管理接口**
- **C端-店铺管理接口**
- 等...

#### 3. 测试接口

##### 测试用户端查询（无需认证）
1. 展开 **C端-店铺管理接口**
2. 点击 **GET /user/shop/status**
3. 点击 **试一试**
4. 点击 **发送**
5. 查看响应结果

##### 测试管理端接口（需要认证）
1. 先登录获取 Token：
   - 展开 **员工管理接口**
   - 点击 **POST /admin/employee/login**
   - 输入用户名：`admin`，密码：`123456`
   - 点击 **发送**
   - 复制响应中的 `token`

2. 设置全局 Token：
   - 点击页面右上角 **Authorize** 按钮
   - 在 `token` 字段粘贴刚才复制的 token
   - 点击 **Authorize**

3. 测试管理端接口：
   - 展开 **店铺管理接口**
   - 点击 **PUT /admin/shop/{status}**
   - 输入 status：`1`（营业中）或 `0`（打烊中）
   - 点击 **发送**

### 优点
- ✅ 可视化界面，操作简单
- ✅ 自动生成，与代码同步
- ✅ 支持在线测试
- ✅ 自动处理认证

---

## 2️⃣ IDEA HTTP Client

### 创建 .http 文件

在项目根目录创建 `api-test.http` 文件：

```http
### 1. 用户端查询店铺营业状态（无需认证）
GET http://localhost:8080/user/shop/status
Content-Type: application/json

###

### 2. 管理员登录
POST http://localhost:8080/admin/employee/login
Content-Type: application/json

{
  "username": "admin",
  "password": "123456"
}

> {%
    client.global.set("token", response.body.data.token);
%}

###

### 3. 设置营业状态为营业中
PUT http://localhost:8080/admin/shop/1
Content-Type: application/json
token: {{token}}

###

### 4. 设置营业状态为打烊中
PUT http://localhost:8080/admin/shop/0
Content-Type: application/json
token: {{token}}

###

### 5. 管理端查询营业状态
GET http://localhost:8080/admin/shop/status
Content-Type: application/json
token: {{token}}

###
```

### 使用步骤

1. 在 IDEA 中打开 `.http` 文件
2. 点击请求旁边的 ▶️ 按钮
3. 查看响应结果

### 优点
- ✅ 集成在 IDEA 中
- ✅ 支持变量和脚本
- ✅ 可以保存请求历史
- ✅ 支持环境切换

---

## 3️⃣ Postman

### 创建 Collection

#### 1. 创建集合
- 名称：`苍穹外卖-店铺营业状态`

#### 2. 配置环境变量
创建环境：`Development`
```json
{
  "baseUrl": "http://localhost:8080",
  "token": ""
}
```

#### 3. 添加请求

##### 请求 1：管理员登录
```
POST {{baseUrl}}/admin/employee/login
Content-Type: application/json

Body (raw JSON):
{
  "username": "admin",
  "password": "123456"
}

Tests:
pm.test("登录成功", function() {
    pm.response.to.have.status(200);
    var jsonData = pm.response.json();
    pm.expect(jsonData.code).to.eql(1);
    pm.environment.set("token", jsonData.data.token);
});
```

##### 请求 2：设置营业状态为营业中
```
PUT {{baseUrl}}/admin/shop/1
Headers:
  token: {{token}}

Tests:
pm.test("设置成功", function() {
    pm.response.to.have.status(200);
    var jsonData = pm.response.json();
    pm.expect(jsonData.code).to.eql(1);
});
```

##### 请求 3：查询营业状态（管理端）
```
GET {{baseUrl}}/admin/shop/status
Headers:
  token: {{token}}

Tests:
pm.test("查询成功", function() {
    pm.response.to.have.status(200);
    var jsonData = pm.response.json();
    pm.expect(jsonData.code).to.eql(1);
    pm.expect(jsonData.data).to.be.oneOf([0, 1]);
});
```

##### 请求 4：查询营业状态（用户端）
```
GET {{baseUrl}}/user/shop/status

Tests:
pm.test("查询成功", function() {
    pm.response.to.have.status(200);
    var jsonData = pm.response.json();
    pm.expect(jsonData.code).to.eql(1);
});
```

### 导出 Collection
可以导出为 JSON 文件，方便团队共享。

### 优点
- ✅ 功能强大
- ✅ 支持自动化测试
- ✅ 可以生成测试报告
- ✅ 支持团队协作

---

## 4️⃣ Apifox

### 导入 Swagger 文档

1. 打开 Apifox
2. 新建项目：`苍穹外卖`
3. 导入数据 → Swagger/OpenAPI
4. 输入 URL：`http://localhost:8080/v2/api-docs`
5. 点击导入

### 测试接口

#### 1. 配置环境
- 环境名称：`本地开发`
- 前置 URL：`http://localhost:8080`

#### 2. 测试流程
1. 找到 `POST /admin/employee/login` 接口
2. 输入用户名密码，发送请求
3. 在后置操作中保存 token：
   ```javascript
   pm.environment.set("token", pm.response.json().data.token);
   ```
4. 测试其他接口时，在 Headers 中使用 `{{token}}`

### 优点
- ✅ 中文界面
- ✅ 支持 Swagger 导入
- ✅ 功能全面
- ✅ 免费

---

## 5️⃣ curl 命令行

### Linux/Mac

#### 1. 用户端查询
```bash
curl -X GET http://localhost:8080/user/shop/status
```

#### 2. 管理员登录
```bash
curl -X POST http://localhost:8080/admin/employee/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"123456"}'
```

#### 3. 保存 Token
```bash
TOKEN=$(curl -X POST http://localhost:8080/admin/employee/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"123456"}' \
  | jq -r '.data.token')

echo $TOKEN
```

#### 4. 设置营业状态
```bash
curl -X PUT http://localhost:8080/admin/shop/1 \
  -H "token: $TOKEN"
```

#### 5. 查询营业状态
```bash
curl -X GET http://localhost:8080/admin/shop/status \
  -H "token: $TOKEN"
```

### Windows (PowerShell)

#### 1. 用户端查询
```powershell
Invoke-RestMethod -Method GET -Uri "http://localhost:8080/user/shop/status"
```

#### 2. 管理员登录
```powershell
$loginBody = @{
    username = "admin"
    password = "123456"
} | ConvertTo-Json

$response = Invoke-RestMethod -Method POST `
    -Uri "http://localhost:8080/admin/employee/login" `
    -ContentType "application/json" `
    -Body $loginBody

$token = $response.data.token
```

#### 3. 设置营业状态
```powershell
Invoke-RestMethod -Method PUT `
    -Uri "http://localhost:8080/admin/shop/1" `
    -Headers @{ token = $token }
```

#### 4. 查询营业状态
```powershell
Invoke-RestMethod -Method GET `
    -Uri "http://localhost:8080/admin/shop/status" `
    -Headers @{ token = $token }
```

### 优点
- ✅ 命令行操作
- ✅ 适合脚本自动化
- ✅ 跨平台

---

## 6️⃣ PowerShell 测试脚本

### 完整测试脚本

文件：`test-shop-complete.ps1`

```powershell
# 店铺营业状态完整测试脚本

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Shop Status API Test" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# 1. 用户端查询
Write-Host "Test 1: Query shop status (user)" -ForegroundColor Yellow
$userStatus = Invoke-RestMethod -Method GET -Uri "http://localhost:8080/user/shop/status"
Write-Host "Response: $($userStatus | ConvertTo-Json -Compress)" -ForegroundColor Green
Write-Host ""

# 2. 管理员登录
Write-Host "Test 2: Admin Login" -ForegroundColor Yellow
$loginBody = @{
    username = "admin"
    password = "123456"
} | ConvertTo-Json

$loginResponse = Invoke-RestMethod -Method POST `
    -Uri "http://localhost:8080/admin/employee/login" `
    -ContentType "application/json" `
    -Body $loginBody

$token = $loginResponse.data.token
Write-Host "Login Success! Token: $($token.Substring(0, 20))..." -ForegroundColor Green
Write-Host ""

# 3. 设置营业状态
Write-Host "Test 3: Set shop status to OPEN (1)" -ForegroundColor Yellow
Invoke-RestMethod -Method PUT `
    -Uri "http://localhost:8080/admin/shop/1" `
    -Headers @{ token = $token }
Write-Host "Status set to OPEN" -ForegroundColor Green
Write-Host ""

# 4. 查询营业状态
Write-Host "Test 4: Query shop status (admin)" -ForegroundColor Yellow
$adminStatus = Invoke-RestMethod -Method GET `
    -Uri "http://localhost:8080/admin/shop/status" `
    -Headers @{ token = $token }
Write-Host "Response: $($adminStatus | ConvertTo-Json -Compress)" -ForegroundColor Green
Write-Host ""

Write-Host "All tests completed!" -ForegroundColor Cyan
```

### 运行脚本
```powershell
powershell -ExecutionPolicy Bypass -File test-shop-complete.ps1
```

---

## 📊 接口测试对比

| 工具 | 易用性 | 功能性 | 自动化 | 团队协作 | 推荐场景 |
|------|--------|--------|--------|---------|---------|
| Swagger UI | ⭐⭐⭐⭐⭐ | ⭐⭐⭐ | ⭐⭐ | ⭐⭐⭐ | 快速测试 |
| IDEA HTTP | ⭐⭐⭐⭐ | ⭐⭐⭐⭐ | ⭐⭐⭐⭐ | ⭐⭐⭐ | 开发调试 |
| Postman | ⭐⭐⭐⭐ | ⭐⭐⭐⭐⭐ | ⭐⭐⭐⭐⭐ | ⭐⭐⭐⭐⭐ | 专业测试 |
| Apifox | ⭐⭐⭐⭐⭐ | ⭐⭐⭐⭐⭐ | ⭐⭐⭐⭐ | ⭐⭐⭐⭐ | 国内团队 |
| curl | ⭐⭐ | ⭐⭐⭐ | ⭐⭐⭐⭐⭐ | ⭐ | 脚本自动化 |
| PowerShell | ⭐⭐⭐ | ⭐⭐⭐ | ⭐⭐⭐⭐ | ⭐⭐ | Windows 自动化 |

---

## 🎯 店铺营业状态接口测试示例

### 完整测试流程

#### 1. 测试用户端查询（无需认证）
```http
GET http://localhost:8080/user/shop/status
```

**预期响应**：
```json
{
  "code": 1,
  "msg": null,
  "data": 1
}
```

#### 2. 管理员登录
```http
POST http://localhost:8080/admin/employee/login
Content-Type: application/json

{
  "username": "admin",
  "password": "123456"
}
```

**预期响应**：
```json
{
  "code": 1,
  "msg": null,
  "data": {
    "id": 1,
    "userName": "admin",
    "name": "管理员",
    "token": "eyJhbGciOiJIUzI1NiJ9..."
  }
}
```

#### 3. 设置营业状态为营业中
```http
PUT http://localhost:8080/admin/shop/1
token: eyJhbGciOiJIUzI1NiJ9...
```

**预期响应**：
```json
{
  "code": 1,
  "msg": null,
  "data": null
}
```

#### 4. 设置营业状态为打烊中
```http
PUT http://localhost:8080/admin/shop/0
token: eyJhbGciOiJIUzI1NiJ9...
```

**预期响应**：
```json
{
  "code": 1,
  "msg": null,
  "data": null
}
```

#### 5. 管理端查询营业状态
```http
GET http://localhost:8080/admin/shop/status
token: eyJhbGciOiJIUzI1NiJ9...
```

**预期响应**：
```json
{
  "code": 1,
  "msg": null,
  "data": 0
}
```

---

## 📝 常见问题

### Q1：401 未授权错误
**原因**：管理端接口需要 JWT Token

**解决**：
1. 先调用登录接口获取 token
2. 在请求头中添加：`token: your-jwt-token`

### Q2：跨域问题
**原因**：前端和后端不在同一域名

**解决**：
- 后端已配置 CORS，允许跨域请求
- 检查 `WebMvcConfiguration` 中的 `addCorsMappings` 配置

### Q3：连接被拒绝
**原因**：后端服务未启动

**解决**：
```powershell
# 启动后端服务
cd d:/gym/realwaimai/sky-take-out
mvn spring-boot:run -pl sky-server
```

### Q4：响应乱码
**原因**：编码问题

**解决**：
- 确保请求头包含：`Content-Type: application/json; charset=UTF-8`
- PowerShell 使用：`[Console]::OutputEncoding = [System.Text.Encoding]::UTF8`

---

## 🔗 相关文档

- [店铺营业状态功能设计](./功能-店铺状态.md)
- [API 接口文档](./API-店铺状态.md)
- [项目启动文档](./项目启动指南.md)

---

## 📚 推荐阅读

### Swagger 文档
- 官方文档：https://swagger.io/docs/
- Knife4j 文档：https://doc.xiaominfo.com/

### Postman 文档
- 官方文档：https://learning.postman.com/

### Apifox 文档
- 官方文档：https://www.apifox.cn/help/

---

**文档版本**：v1.0  
**更新时间**：2025-10-24  
**维护者**：开发团队
