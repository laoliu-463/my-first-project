# Web管理后台 - 菜品显示问题诊断修复

## 📋 问题描述

访问 http://localhost （Nginx管理后台），菜品管理页面未显示菜品信息。

## 🔍 系统架构

```
浏览器 (http://localhost)
    ↓
Nginx (端口80)
    ↓ 代理 /api/* → /admin/*
后端服务 (端口8080)
    ↓
数据库 (MySQL)
```

## 🛠️ 诊断步骤

### 步骤 1：检查服务状态

**1.1 检查 Nginx 是否运行**

```powershell
# 检查80端口
netstat -ano | findstr ":80"
```

应该看到类似输出：
```
TCP    0.0.0.0:80      0.0.0.0:0       LISTENING       xxxx
```

**1.2 检查后端服务是否运行**

```powershell
# 检查8080端口
netstat -ano | findstr ":8080"
```

**1.3 如果 Nginx 未启动，启动它：**

```powershell
cd D:\gym\realwaimai\nginx-1.20.2
start nginx.exe
```

**1.4 如果后端未启动，启动它：**

```powershell
cd D:\gym\realwaimai\sky-take-out
mvn spring-boot:run -pl sky-server -am
```

---

### 步骤 2：浏览器诊断

**2.1 打开管理后台**

访问：http://localhost

**2.2 登录系统**

默认账号：
- 用户名：`admin`
- 密码：`123456`

**2.3 进入菜品管理页面**

导航：`菜品管理` → `菜品管理`

**2.4 打开浏览器开发者工具**

按 `F12` 或右键 → 检查

**2.5 查看 Network（网络）标签**

1. 切换到 `Network` 标签
2. 刷新页面
3. 找到 `/api/dish/page` 请求

**检查请求详情：**

- **请求URL**：`http://localhost/api/dish/page?page=1&pageSize=10`
- **请求方法**：`GET`
- **状态码**：应该是 `200`

**查看响应数据（Response）：**

应该类似：
```json
{
  "code": 1,
  "msg": null,
  "data": {
    "total": 3,
    "records": [
      {
        "id": 48,
        "name": "雪花啤酒",
        "categoryId": 11,
        "categoryName": "酒水饮料",
        "price": 4.00,
        "image": "https://...",
        "description": "",
        "status": 1
      }
    ]
  }
}
```

**2.6 查看 Console（控制台）标签**

查看是否有红色错误信息。

---

### 步骤 3：常见问题排查

#### 问题 A：显示 "404 Not Found"

**原因**：Nginx 未启动或配置错误

**解决方案：**

1. 启动 Nginx：
```powershell
cd D:\gym\realwaimai\nginx-1.20.2
start nginx.exe
```

2. 检查 Nginx 配置（已确认配置正确）

3. 重新加载 Nginx 配置：
```powershell
cd D:\gym\realwaimai\nginx-1.20.2
nginx.exe -s reload
```

---

#### 问题 B：API 返回 "502 Bad Gateway"

**原因**：后端服务未启动

**解决方案：**

```powershell
cd D:\gym\realwaimai\sky-take-out
mvn spring-boot:run -pl sky-server -am
```

等待看到类似日志：
```
Started SkyApplication in xx seconds
```

---

#### 问题 C：API 返回空数据 `{"code":1,"data":{"total":0,"records":[]}}`

**原因**：数据库中没有菜品或都是停售状态

**解决方案：**

**方案 1：将所有菜品设为起售**

```sql
-- 连接MySQL执行
UPDATE dish SET status = 1;
```

**方案 2：插入测试数据**

```sql
-- 查看现有菜品
SELECT 
    d.id,
    d.name,
    c.name AS category_name,
    d.price,
    CASE d.status WHEN 1 THEN '起售' ELSE '停售' END AS status
FROM dish d
LEFT JOIN category c ON d.category_id = c.id;

-- 如果没有数据，插入测试数据（参考 diagnose-dish-data.sql）
```

---

#### 问题 D：前端显示空白或加载中

**原因**：前端缓存或JavaScript错误

**解决方案：**

1. **清除浏览器缓存**
   - 按 `Ctrl + Shift + Delete`
   - 选择"缓存的图片和文件"
   - 点击"清除数据"

2. **硬性刷新页面**
   - 按 `Ctrl + F5`
   - 或 `Ctrl + Shift + R`

3. **检查控制台错误**
   - 按 F12 打开开发者工具
   - 查看 Console 标签
   - 截图红色错误信息

---

#### 问题 E：Token 过期或未登录

**原因**：登录状态失效

**解决方案：**

1. 清除浏览器的 LocalStorage
   - F12 → Application → Local Storage
   - 右键 → Clear

2. 重新登录系统

---

### 步骤 4：API 直接测试

**4.1 测试分页查询接口**

在浏览器直接访问：
```
http://localhost/api/dish/page?page=1&pageSize=10
```

或使用 `.http` 文件测试：

```http
### 测试管理端菜品分页查询
GET http://localhost/api/dish/page?page=1&pageSize=10
Content-Type: application/json
token: your-token-here
```

**4.2 测试后端直连接口**

```http
### 直接测试后端（绕过Nginx）
GET http://localhost:8080/admin/dish/page?page=1&pageSize=10
Content-Type: application/json
token: your-token-here
```

如果后端直连正常，但通过Nginx不正常，说明是Nginx配置问题。

---

## ✅ 完整解决流程

### 🚀 快速修复（按顺序执行）

**1. 启动所有服务**

```powershell
# 终端 1 - 启动后端
cd D:\gym\realwaimai\sky-take-out
mvn spring-boot:run -pl sky-server -am

# 终端 2 - 启动 Nginx
cd D:\gym\realwaimai\nginx-1.20.2
start nginx.exe
```

**2. 确认数据库有数据且为起售状态**

```sql
-- MySQL中执行
UPDATE dish SET status = 1;

SELECT COUNT(*) FROM dish WHERE status = 1;
```

**3. 清除浏览器缓存**

- 按 `Ctrl + Shift + Delete`
- 清除缓存
- 按 `Ctrl + F5` 刷新

**4. 访问测试**

1. 打开 http://localhost
2. 登录（admin / 123456）
3. 进入 `菜品管理` → `菜品管理`
4. 应该看到菜品列表

---

## 🔧 高级调试

### 使用浏览器 Network 抓包

1. F12 → Network
2. 刷新页面
3. 找到 `/api/dish/page` 请求
4. 查看：
   - **Request Headers**（请求头）
   - **Response**（响应数据）
   - **Status Code**（状态码）

### 常见状态码含义

- **200**：成功 ✅
- **401**：未登录或Token过期 → 重新登录
- **404**：接口不存在 → 检查Nginx配置
- **500**：后端错误 → 查看后端日志
- **502**：后端服务未启动 → 启动后端服务

---

## 📝 Nginx 配置说明

当前 Nginx 配置（已确认正确）：

```nginx
# 前端文件
location / {
    root   html/sky;
    index  index.html index.htm;
}

# 管理端API代理
location /api/ {
    proxy_pass   http://127.0.0.1:8080/admin/;
}
```

**含义**：
- 浏览器请求 `/api/dish/page`
- Nginx 转发到 `http://127.0.0.1:8080/admin/dish/page`
- 后端处理并返回数据

---

## 🎯 测试文件

创建 `test-web-frontend.http` 测试文件：

```http
### 1. 测试通过Nginx访问（完整路径）
GET http://localhost/api/dish/page?page=1&pageSize=10
Content-Type: application/json

### 2. 测试直连后端（绕过Nginx）
GET http://localhost:8080/admin/dish/page?page=1&pageSize=10
Content-Type: application/json

### 3. 测试登录接口
POST http://localhost/api/employee/login
Content-Type: application/json

{
  "username": "admin",
  "password": "123456"
}

### 4. 测试分类列表
GET http://localhost/api/category/list?type=1
Content-Type: application/json
```

---

## 🐛 故障排查清单

- [ ] Nginx 已启动（端口80）
- [ ] 后端服务已启动（端口8080）
- [ ] 数据库有菜品数据
- [ ] 菜品状态为"起售"（status=1）
- [ ] 浏览器已清除缓存
- [ ] 已登录管理后台
- [ ] Network 中 API 返回 200
- [ ] Response 数据不为空
- [ ] Console 无红色错误

---

## 💡 下一步

请告诉我：

1. **浏览器 Network 中的情况**：
   - `/api/dish/page` 的状态码是多少？
   - Response 返回了什么数据？

2. **Console 控制台**：
   - 是否有错误信息？

3. **页面显示**：
   - 是完全空白？
   - 还是显示"暂无数据"？
   - 还是一直在加载中？

根据您提供的信息，我可以给出更精准的解决方案！

