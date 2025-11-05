# 修复 BaseContext 获取用户ID问题 - 操作步骤

## 问题现象
数据库中 `create_user` 和 `update_user` 字段为空（NULL）

## 原因分析
代码已经修改正确，但是**应用没有重启**，修改的代码未生效！

## ✅ 已完成的代码修改

### 1. EmployeeServiceImpl.java
- ✓ 添加了 `import com.sky.context.BaseContext;`
- ✓ 添加了 `@Slf4j` 注解
- ✓ 添加了获取用户ID的逻辑和日志
- ✓ 添加了空值检查

### 2. JwtTokenAdminInterceptor.java
- ✓ 修复了日志输出格式
- ✓ 添加了详细的调试日志

## 🔧 必须执行的操作步骤

### 步骤 1：停止应用 ⚠️ 重要
**在 IDE 中停止当前运行的 Spring Boot 应用**
- IntelliJ IDEA：点击红色停止按钮
- VS Code：在终端按 Ctrl+C

### 步骤 2：重新编译（二选一）

#### 方案A：使用 IDE 编译（推荐）
- IntelliJ IDEA：`Build` → `Rebuild Project`
- 或者：右键项目 → `Maven` → `Reload Project`

#### 方案B：使用命令行编译
```bash
cd d:\gym\realwaimai\sky-take-out
mvn clean package -DskipTests
```

### 步骤 3：启动应用
在 IDE 中重新运行 Spring Boot 应用

### 步骤 4：验证修改是否生效

#### 4.1 检查启动日志
应该看到：
```
开始注册自定义拦截器...
```

#### 4.2 测试登录
```http
POST http://localhost:8080/admin/employee/login
Content-Type: application/json

{
  "username": "admin",
  "password": "123456"
}
```

**保存返回的 token！**

#### 4.3 测试新增员工
```http
POST http://localhost:8080/admin/employee
Content-Type: application/json
token: <从登录响应中复制的token>

{
  "username": "test001",
  "name": "测试员工",
  "phone": "13800138001",
  "sex": "1",
  "idNumber": "110101199001011234"
}
```

#### 4.4 查看控制台日志
**期望看到以下日志顺序：**
```
jwt校验: eyJhbGciOiJIUzI1NiJ9...
当前员工id：1
已将员工id存入ThreadLocal: 1
新增员工: EmployeeDTO(username=test001, ...)
从ThreadLocal获取当前用户ID: 1
```

#### 4.5 检查数据库
```sql
SELECT id, username, name, create_user, update_user, create_time 
FROM employee 
ORDER BY id DESC 
LIMIT 1;
```

**期望结果：**
- `create_user` 应该有值（如：1）
- `update_user` 应该有值（如：1）

## 🐛 如果问题仍然存在

### 情况1：日志中没有 "jwt校验" 信息
**原因**：拦截器未生效
**解决**：检查 WebMvcConfiguration 是否正确配置

### 情况2：日志显示 "jwt校验: null"
**原因**：前端请求没有传递 token
**解决**：确保请求头中包含 `token` 字段

### 情况3：日志显示 "从ThreadLocal获取当前用户ID: null"
**原因**：拦截器中的 BaseContext.setCurrentId() 未执行
**可能原因**：
1. JWT 解析失败（token 无效或过期）
2. 拦截器抛出异常
3. 请求路径不匹配拦截规则

**解决**：
1. 重新登录获取新 token
2. 检查拦截器日志中是否有异常信息
3. 确认请求路径是 `/admin/employee`（会被拦截）

### 情况4：日志显示用户ID有值，但数据库仍为空
**原因**：MyBatis 映射问题
**解决**：检查 Employee 实体类的字段名是否正确

## 📝 关键配置检查清单

- [x] EmployeeServiceImpl 已添加 `@Slf4j` 注解
- [x] EmployeeServiceImpl 已 import BaseContext
- [x] EmployeeServiceImpl.create() 中调用 BaseContext.getCurrentId()
- [x] JwtTokenAdminInterceptor 中调用 BaseContext.setCurrentId(empId)
- [x] WebMvcConfiguration 中注册了拦截器
- [x] 拦截器路径配置：`/admin/**`，排除 `/admin/employee/login`
- [x] EmployeeMapper.insert() SQL 包含 create_user 和 update_user
- [x] Employee 实体类包含 createUser 和 updateUser 字段

## 🎯 核心要点

1. **必须重启应用**才能让代码修改生效
2. **必须先登录**获取有效的 token
3. **必须在请求头中携带 token**
4. **查看日志**是诊断问题的最佳方法

## 测试工具推荐
- Postman
- Apifox
- Knife4j (http://localhost:8080/doc.html)

---

如果按照以上步骤操作后问题仍然存在，请提供：
1. 完整的控制台日志输出
2. 请求的详细信息（包括请求头）
3. 数据库查询结果
