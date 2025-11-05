# Windows快速安装Redis指南

## 🚀 方法一：使用已下载的Redis（最快）

### 1. 下载 Redis for Windows
下载地址：https://github.com/tporadowski/redis/releases

推荐版本：**Redis-x64-5.0.14.1.zip** 或更高版本

### 2. 解压到项目目录
```
D:\gym\realwaimai\redis\
```

### 3. 启动Redis
双击运行 `redis-server.exe` 或命令行：
```bash
cd D:\gym\realwaimai\redis
redis-server.exe
```

### 4. 验证启动成功
看到以下信息说明成功：
```
Ready to accept connections
```

---

## 🎯 方法二：临时禁用Redis（不推荐）

### 修改配置文件
编辑 `sky-take-out/sky-server/src/main/resources/application-dev.yml`

**注释Redis配置**：
```yaml
sky:
  datasource:
    driver-class-name: com.mysql.cj.jdbc.Driver
    host: localhost
    port: 3306
    database: sky_take_out
    username: root
    password: root
  # redis:              # ← 注释掉
  #   host: localhost   # ← 注释掉
  #   port: 6379        # ← 注释掉
  #   database: 0       # ← 注释掉
```

### 修改RedisConfiguration类
编辑 `sky-take-out/sky-server/src/main/java/com/sky/config/RedisConfiguration.java`

在类上添加条件注解：
```java
@Configuration
@ConditionalOnProperty(name = "sky.redis.host") // ← 添加这行
@Slf4j
public class RedisConfiguration {
    // ... 原有代码
}
```

**然后重启后端服务**

---

## ⚠️ 影响说明

### 启用Redis（推荐）
- ✅ 完整功能支持
- ✅ 套餐数据缓存
- ✅ 店铺营业状态缓存
- ✅ 性能优化

### 禁用Redis
- ✅ 基本功能正常（CRUD）
- ❌ 套餐缓存失效
- ❌ 店铺状态需要每次查数据库
- ❌ 性能下降

---

## 🎯 推荐操作流程

### 立即可测试（禁用Redis）
1. 注释 `application-dev.yml` 中的Redis配置
2. 重启后端服务
3. 开始测试接口

### 完整功能（启用Redis）
1. 下载并解压Redis
2. 启动 `redis-server.exe`
3. 确认Redis运行正常
4. 后端服务自动连接

---

## 📝 快速测试命令

### 测试Redis连接（Redis启动后）
```bash
# 打开命令行，进入Redis目录
cd D:\gym\realwaimai\redis

# 启动客户端
redis-cli.exe

# 测试连接
ping
# 应返回：PONG

# 设置测试数据
set test "hello"

# 获取测试数据
get test
# 应返回："hello"

# 退出
exit
```

---

## 🐛 常见问题

### Q1: 启动Redis后仍然连接失败？
**A**: 检查端口是否被占用
```bash
netstat -ano | findstr 6379
```
如果端口被占用，修改 `application-dev.yml` 中的端口号

### Q2: Redis无法启动？
**A**: 
1. 检查是否有管理员权限
2. 检查防火墙设置
3. 尝试使用 `redis-server.exe --port 6380` 更换端口

### Q3: 找不到redis-server.exe？
**A**: 
1. 确认已下载Windows版本的Redis
2. 检查解压路径是否正确
3. 重新下载：https://github.com/tporadowski/redis/releases

---

## ✅ 验证清单

- [ ] Redis已下载并解压
- [ ] redis-server.exe可以启动
- [ ] 看到"Ready to accept connections"
- [ ] 后端日志不再显示Redis连接错误
- [ ] 接口测试正常

---

**建议**：先禁用Redis快速测试功能，测试通过后再启用Redis以获得完整体验。

