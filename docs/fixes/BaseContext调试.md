# BaseContext 无法获取用户ID问题诊断

## 问题描述
在新增员工时，`BaseContext.getCurrentId()` 返回 null，无法动态获取当前登录用户的ID。

## 工作原理

### 1. 用户登录流程
1. 用户通过 `/admin/employee/login` 登录
2. 登录成功后，后端生成 JWT token（包含员工ID）
3. 前端将 token 存储，并在后续请求的 Header 中携带

### 2. 拦截器工作流程
1. 请求到达 `JwtTokenAdminInterceptor` 拦截器
2. 从请求头获取 token：`request.getHeader("token")`
3. 解析 JWT，提取员工ID
4. 将员工ID存入 `BaseContext.setCurrentId(empId)`
5. 请求继续到 Controller → Service

### 3. Service 层获取用户ID
在 `EmployeeServiceImpl.create()` 中调用 `BaseContext.getCurrentId()` 获取当前用户ID

## 已做的修复

### 1. 添加 import 语句
```java
import com.sky.context.BaseContext;
```

### 2. 修复拦截器日志
```java
// 修复前
log.info("当前员工id：", empId);  // ❌ 缺少占位符

// 修复后
log.info("当前员工id：{}", empId);  // ✓ 正确
```

### 3. 添加调试日志和空值检查
在 `EmployeeServiceImpl.create()` 中：
```java
Long currentUserId = BaseContext.getCurrentId();
log.info("从ThreadLocal获取当前用户ID: {}", currentUserId);

if (currentUserId == null) {
    log.warn("警告：无法获取当前用户ID，BaseContext.getCurrentId()返回null");
    throw new BaseException("无法获取当前登录用户信息，请重新登录");
}
```

## 诊断步骤

### 1. 检查拦截器是否生效
启动应用后，查看日志是否有：
```
开始注册自定义拦截器...
```

### 2. 测试新增员工接口
发送 POST 请求到 `/admin/employee`，观察日志输出：

**期望看到的日志顺序：**
```
jwt校验: eyJhbGciOiJIUzI1NiJ9...
当前员工id：1
已将员工id存入ThreadLocal: 1
新增员工: EmployeeDTO(...)
从ThreadLocal获取当前用户ID: 1
```

**如果看到以下情况，说明有问题：**

#### 情况1：没有拦截器日志
- **原因**：拦截器未生效或路径不匹配
- **解决**：检查 `WebMvcConfiguration` 配置

#### 情况2：token 为 null
```
jwt校验: null
```
- **原因**：前端没有传递 token
- **解决**：检查前端请求 Header 中是否包含 `token` 字段

#### 情况3：JWT 解析失败
- **原因**：token 无效或过期
- **解决**：重新登录获取新 token

#### 情况4：从ThreadLocal获取的ID为null
```
从ThreadLocal获取当前用户ID: null
```
- **原因**：拦截器未执行或 ThreadLocal 被清空
- **解决**：检查是否有其他地方调用了 `BaseContext.removeCurrentId()`

## 测试方法

### 使用 Postman/Apifox 测试

#### 1. 先登录获取 token
```http
POST http://localhost:8080/admin/employee/login
Content-Type: application/json

{
  "username": "admin",
  "password": "123456"
}
```

响应示例：
```json
{
  "code": 1,
  "data": {
    "id": 1,
    "userName": "admin",
    "name": "管理员",
    "token": "eyJhbGciOiJIUzI1NiJ9..."
  }
}
```

#### 2. 使用 token 新增员工
```http
POST http://localhost:8080/admin/employee
Content-Type: application/json
token: eyJhbGciOiJIUzI1NiJ9...  （← 从登录响应中复制）

{
  "username": "zhangsan",
  "name": "张三",
  "phone": "13800138000",
  "sex": "1",
  "idNumber": "110101199001011234"
}
```

**重要**：必须在请求头中添加 `token` 字段！

## 常见问题

### Q1: 为什么 BaseContext 返回 null？
**A**: 最常见的原因是前端请求时没有在 Header 中携带 token。

### Q2: 拦截器配置正确吗？
**A**: 是的，配置正确：
- 拦截路径：`/admin/**`
- 排除路径：`/admin/employee/login`
- 新增员工路径 `/admin/employee` 会被拦截

### Q3: 如何确认 token 是否正确传递？
**A**: 查看拦截器日志中的 `jwt校验:` 后面是否有 token 内容。

## 下一步

1. **重启应用**，确保所有修改生效
2. **先登录**，获取有效的 token
3. **测试新增员工**，在请求头中携带 token
4. **查看日志**，根据日志输出定位问题

如果问题仍然存在，请提供完整的日志输出。
