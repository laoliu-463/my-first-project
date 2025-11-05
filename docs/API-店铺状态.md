# 店铺营业状态 API 文档

## 📌 接口路径规范

根据系统架构设计，接口路径遵循以下规范：

| 端类型 | 路径前缀 | 说明 | 认证要求 |
|--------|---------|------|---------|
| **管理端** | `/admin` | 管理后台使用的接口 | ✅ 需要 JWT 认证 |
| **用户端** | `/user` | 小程序端使用的接口 | 部分接口需要认证 |

**设计原则**：
- ✅ 管理端接口统一使用 `/admin` 前缀
- ✅ 用户端接口统一使用 `/user` 前缀
- ✅ 通过路径前缀区分不同端的接口
- ✅ 便于权限控制和接口管理

---

## 📋 接口概览

| 接口名称 | 请求方式 | 接口路径 | 路径前缀 | 是否需要认证 | 说明 |
|---------|---------|---------|---------|------------|------|
| 设置营业状态 | PUT | /admin/shop/{status} | `/admin` | ✅ 是 | 管理员设置店铺营业状态 |
| 查询营业状态（管理端） | GET | /admin/shop/status | `/admin` | ✅ 是 | 管理端查询营业状态 |
| 查询营业状态（用户端） | GET | /user/shop/status | `/user` | ❌ 否 | 用户端查询营业状态 |

---

## 1️⃣ 设置店铺营业状态

### 基本信息
- **接口路径**：`PUT /admin/shop/{status}`
- **请求方式**：PUT
- **是否需要认证**：✅ 是（需要 JWT Token）
- **接口说明**：管理员设置店铺营业状态

### 请求参数

#### Path 参数
| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|--------|------|------|------|--------|
| status | Integer | 是 | 营业状态 | 1-营业中，0-打烊中 |

#### 请求头
| 参数名 | 必填 | 说明 | 示例值 |
|--------|------|------|--------|
| token | 是 | JWT 认证令牌 | eyJhbGciOiJIUzI1NiJ9... |

### 请求示例

#### 设置为营业中
```http
PUT /admin/shop/1
Content-Type: application/json
token: eyJhbGciOiJIUzI1NiJ9.eyJlbXBJZCI6MSwiZXhwIjoxNzI5ODI3NjAwfQ.xxx
```

#### 设置为打烊中
```http
PUT /admin/shop/0
Content-Type: application/json
token: eyJhbGciOiJIUzI1NiJ9.eyJlbXBJZCI6MSwiZXhwIjoxNzI5ODI3NjAwfQ.xxx
```

### 响应示例

#### 成功响应
```json
{
  "code": 1,
  "msg": null,
  "data": null
}
```

#### 未授权响应
```json
HTTP/1.1 401 Unauthorized
```

### 响应参数
| 参数名 | 类型 | 说明 |
|--------|------|------|
| code | Integer | 响应码，1-成功，0-失败 |
| msg | String | 错误信息 |
| data | Object | 响应数据（此接口为 null） |

### 业务规则
- status 只能为 0 或 1
- 0 表示打烊中，客户无法下单
- 1 表示营业中，客户可以正常下单
- 设置成功后立即生效

### 错误码
| 错误码 | 说明 |
|--------|------|
| 401 | 未授权，需要登录 |
| 500 | 服务器内部错误 |

---

## 2️⃣ 查询店铺营业状态（管理端）

### 基本信息
- **接口路径**：`GET /admin/shop/status`
- **请求方式**：GET
- **是否需要认证**：✅ 是（需要 JWT Token）
- **接口说明**：管理端查询当前店铺营业状态

### 请求参数

#### 请求头
| 参数名 | 必填 | 说明 | 示例值 |
|--------|------|------|--------|
| token | 是 | JWT 认证令牌 | eyJhbGciOiJIUzI1NiJ9... |

### 请求示例
```http
GET /admin/shop/status
Content-Type: application/json
token: eyJhbGciOiJIUzI1NiJ9.eyJlbXBJZCI6MSwiZXhwIjoxNzI5ODI3NjAwfQ.xxx
```

### 响应示例

#### 营业中
```json
{
  "code": 1,
  "msg": null,
  "data": 1
}
```

#### 打烊中
```json
{
  "code": 1,
  "msg": null,
  "data": 0
}
```

### 响应参数
| 参数名 | 类型 | 说明 |
|--------|------|------|
| code | Integer | 响应码，1-成功，0-失败 |
| msg | String | 错误信息 |
| data | Integer | 营业状态，1-营业中，0-打烊中 |

### 业务规则
- 返回值为 1 表示营业中
- 返回值为 0 表示打烊中
- 未设置时默认为营业中

### 错误码
| 错误码 | 说明 |
|--------|------|
| 401 | 未授权，需要登录 |
| 500 | 服务器内部错误 |

---

## 3️⃣ 查询店铺营业状态（用户端）

### 基本信息
- **接口路径**：`GET /user/shop/status`
- **请求方式**：GET
- **是否需要认证**：❌ 否（公开接口）
- **接口说明**：用户端查询店铺营业状态

### 请求参数
无

### 请求示例
```http
GET /user/shop/status
Content-Type: application/json
```

### 响应示例

#### 营业中
```json
{
  "code": 1,
  "msg": null,
  "data": 1
}
```

#### 打烊中
```json
{
  "code": 1,
  "msg": null,
  "data": 0
}
```

### 响应参数
| 参数名 | 类型 | 说明 |
|--------|------|------|
| code | Integer | 响应码，1-成功，0-失败 |
| msg | String | 错误信息 |
| data | Integer | 营业状态，1-营业中，0-打烊中 |

### 业务规则
- 返回值为 1 时，用户可以正常下单
- 返回值为 0 时，用户无法下单，提示"店铺已打烊"
- 未设置时默认为营业中

### 使用场景
- 小程序首页展示营业状态
- 下单前检查店铺是否营业
- 实时更新营业状态显示

### 错误码
| 错误码 | 说明 |
|--------|------|
| 500 | 服务器内部错误 |

---

## 📊 接口对比

| 对比项 | 管理端设置 | 管理端查询 | 用户端查询 |
|--------|-----------|-----------|-----------|
| 接口路径 | PUT /admin/shop/{status} | GET /admin/shop/status | GET /user/shop/status |
| 是否需要认证 | ✅ 是 | ✅ 是 | ❌ 否 |
| 功能 | 设置营业状态 | 查询营业状态 | 查询营业状态 |
| 使用者 | 管理员 | 管理员 | 普通用户 |
| 响应时间 | < 15ms | < 10ms | < 10ms |

---

## 🔄 完整调用流程

### 流程 1：管理员设置营业状态

```mermaid
sequenceDiagram
    participant Admin as 管理员
    participant API as API 服务
    participant Redis as Redis

    Admin->>API: 1. POST /admin/employee/login
    API-->>Admin: 返回 JWT Token
    
    Admin->>API: 2. PUT /admin/shop/1 (携带 Token)
    API->>Redis: 3. SET shop:status 1
    Redis-->>API: OK
    API-->>Admin: 4. 返回成功响应
    
    Admin->>API: 5. GET /admin/shop/status (携带 Token)
    API->>Redis: 6. GET shop:status
    Redis-->>API: 1
    API-->>Admin: 7. 返回营业状态 1
```

### 流程 2：用户查询营业状态

```mermaid
sequenceDiagram
    participant User as 用户
    participant API as API 服务
    participant Redis as Redis

    User->>API: 1. GET /user/shop/status
    API->>Redis: 2. GET shop:status
    Redis-->>API: 1
    API-->>User: 3. 返回营业状态 1
```

---

## 🧪 快速测试

### 使用 curl 测试（Linux/Mac）

```bash
# 1. 用户端查询营业状态（无需认证）
curl -X GET http://localhost:8080/user/shop/status

# 2. 管理员登录
curl -X POST http://localhost:8080/admin/employee/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"123456"}'

# 3. 设置营业状态（需要替换 TOKEN）
curl -X PUT http://localhost:8080/admin/shop/1 \
  -H "token: YOUR_JWT_TOKEN"

# 4. 管理端查询营业状态（需要替换 TOKEN）
curl -X GET http://localhost:8080/admin/shop/status \
  -H "token: YOUR_JWT_TOKEN"
```

### 使用 PowerShell 测试（Windows）

```powershell
# 1. 用户端查询营业状态
Invoke-RestMethod -Method GET -Uri "http://localhost:8080/user/shop/status"

# 2. 管理员登录
$loginBody = @{
    username = "admin"
    password = "123456"
} | ConvertTo-Json

$loginResponse = Invoke-RestMethod -Method POST `
    -Uri "http://localhost:8080/admin/employee/login" `
    -ContentType "application/json" `
    -Body $loginBody

$token = $loginResponse.data.token

# 3. 设置营业状态
Invoke-RestMethod -Method PUT `
    -Uri "http://localhost:8080/admin/shop/1" `
    -Headers @{ token = $token }

# 4. 管理端查询营业状态
Invoke-RestMethod -Method GET `
    -Uri "http://localhost:8080/admin/shop/status" `
    -Headers @{ token = $token }
```

---

## 📝 注意事项

### 1. 数据存储方案（重要）

#### 💾 必须使用 Redis 存储
**核心决策**：营业状态数据**必须使用 Redis 存储**，不使用 MySQL 数据库。

**Redis 存储详情**：
- **Key**: `shop:status`
- **Type**: String
- **Value**: `0`（打烊中）或 `1`（营业中）
- **TTL**: 永久（不设置过期时间）

**为什么使用 Redis？**
1. ✅ **高性能**：查询响应时间 < 10ms，支持 10万+ QPS
2. ✅ **实时性强**：状态变更立即生效
3. ✅ **减轻数据库压力**：避免频繁查询 MySQL
4. ✅ **查询频繁**：用户每次下单前都需要查询营业状态

**Redis vs MySQL 对比**：
| 对比项 | Redis | MySQL |
|--------|-------|-------|
| 查询性能 | ✅ < 10ms | ❌ > 50ms |
| 并发能力 | ✅ 10万+ QPS | ❌ 数千 QPS |
| 实时性 | ✅ 立即生效 | ❌ 可能有延迟 |

### 2. 认证要求
- 管理端接口（`/admin/**`）需要 JWT 认证
- 用户端接口（`/user/**`）无需认证
- Token 通过请求头 `token` 字段传递

### 3. 状态值说明
- `1` - 营业中，客户可以下单
- `0` - 打烊中，客户无法下单

### 4. 默认值处理
- 如果 Redis 中没有数据，默认返回 `1`（营业中）
- 即使 Redis 重启导致数据丢失，管理员可以重新设置

### 5. 响应时间
- 用户端查询：< 10ms
- 管理端设置：< 15ms
- 管理端查询：< 10ms

---

## 🔗 相关文档

- [功能设计文档](./功能-店铺状态.md) - 完整的功能设计说明
- [功能测试报告](./功能-店铺状态测试.md) - 详细的测试报告
- [功能实现总结](./功能-店铺状态总结.md) - 实现总结

---

## 📞 技术支持

- Swagger UI: http://localhost:8080/doc.html
- 测试脚本: `d:/gym/realwaimai/test-shop-api.ps1`
- HTTP 测试文件: `d:/gym/realwaimai/test-shop-status.http`

---

**文档版本**：v1.0  
**更新时间**：2025-10-24  
**维护者**：开发团队
