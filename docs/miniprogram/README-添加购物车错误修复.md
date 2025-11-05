# 🛒 添加购物车错误 - 快速修复指南

## 🚨 错误现象

```
newAddShoppingCartAdd @ vendor.js? [sm]:20118
```

点击"添加购物车"按钮时出现此错误。

---

## ⚡ 最快解决方案（1分钟）

### 步骤 1: 打开微信开发者工具控制台

**工具栏 → 调试器 → Console**

### 步骤 2: 复制运行自动修复脚本

打开文件 `快速修复-添加购物车错误.js`，**复制全部内容**，粘贴到控制台，回车运行。

脚本会自动：
- ✅ 检查登录状态（如未登录会自动登录）
- ✅ 检查后端服务
- ✅ 测试添加购物车
- ✅ 给出修复建议

### 步骤 3: 根据提示操作

脚本会告诉你具体的问题和解决方案。

---

## 📋 常见原因和解决方案

### 问题 1: 未登录 ⚠️

**现象**: 控制台显示 `❌ 未登录`

**解决方案** (3选1):

#### 方案 A: 使用测试 Token（最快）

```javascript
// 在控制台执行
wx.setStorageSync('token', 'eyJhbGciOiJIUzI1NiJ9.test')
wx.setStorageSync('userId', 1)

console.log('✅ 测试 Token 已设置，刷新页面即可使用')
```

#### 方案 B: 自动登录

```javascript
// 在控制台执行
const loginUtil = require('./utils/login.js')
await loginUtil.autoLogin()

console.log('✅ 登录成功，Token:', wx.getStorageSync('token'))
```

#### 方案 C: 在页面添加登录按钮

在 `app.js` 的 `onLaunch` 中添加：

```javascript
onLaunch: function () {
  const loginUtil = require('./utils/login.js')
  loginUtil.autoLogin()
}
```

---

### 问题 2: 后端服务未启动 ⚠️

**现象**: 控制台显示 `❌ 后端服务无法连接`

**解决方案**:

#### 启动后端服务

**选项 A: 使用 IDEA**
1. 打开项目 `sky-take-out`
2. 找到 `SkyApplication.java`
3. 右键 → Run 'SkyApplication'

**选项 B: 使用 Maven 命令**
```bash
cd sky-take-out
mvn spring-boot:run
```

**选项 C: 使用命令行（如果已打包）**
```bash
cd sky-take-out/sky-server/target
java -jar sky-server-1.0.jar
```

#### 验证服务是否启动

浏览器访问：**http://localhost:8080/doc.html**

看到 Swagger 文档页面 = 启动成功 ✅

---

### 问题 3: 域名未配置白名单 ⚠️

**现象**: 控制台显示网络请求失败

**解决方案**:

1. 微信开发者工具右上角点击 **详情**
2. 选择 **本地设置** 标签
3. 勾选 **不校验合法域名、web-view（业务域名）、TLS 版本以及 HTTPS 证书**

---

## 🧪 完整测试流程

确保一切正常后，运行完整测试：

```javascript
// 在控制台执行

(async function fullTest() {
  const cart = require('./utils/cart.js')
  const loginUtil = require('./utils/login.js')
  
  console.log('🧪 开始完整测试...\n')
  
  // 1. 确保登录
  if (!loginUtil.checkLoginStatus()) {
    console.log('1️⃣ 正在登录...')
    await loginUtil.autoLogin()
    console.log('   ✅ 登录成功\n')
  }
  
  // 2. 添加商品
  console.log('2️⃣ 添加商品到购物车...')
  await cart.addToCart({ dishId: 1, number: 1 })
  console.log('   ✅ 添加成功\n')
  
  // 3. 查看购物车
  console.log('3️⃣ 查看购物车...')
  const list = await cart.getCartList()
  console.log('   商品数量:', list.length)
  console.log('   ✅ 获取成功\n')
  
  // 4. 计算总价
  console.log('4️⃣ 计算总价...')
  const total = await cart.calculateTotal()
  console.log('   总数量:', total.totalCount)
  console.log('   总金额:', total.totalAmount, '元')
  console.log('   ✅ 计算成功\n')
  
  console.log('🎉 全部测试通过！')
})()
```

---

## 📊 问题判断流程图

```
点击"添加购物车"按钮
        ↓
    出现错误？
        ↓
┌───────┴───────┐
│               │
│  运行自动修复  │  ← 最快方案
│    脚本       │
│               │
└───────┬───────┘
        ↓
    显示问题
        ↓
┌───────┴────────┐
│                │
│  ❌ 未登录     │ → 设置测试 Token
│                │   或执行登录
│                │
│  ❌ 后端未启动 │ → 启动后端服务
│                │
│  ❌ 域名未配置 │ → 勾选"不校验域名"
│                │
└───────┬────────┘
        ↓
    重新测试
        ↓
    ✅ 成功
```

---

## 🎯 推荐操作顺序

### 新手推荐（最简单）

1. **运行自动修复脚本** - 复制 `快速修复-添加购物车错误.js` 到控制台
2. **根据提示操作** - 脚本会告诉你具体问题
3. **测试功能** - 点击"添加购物车"按钮验证

### 开发者推荐（最完整）

1. **启动后端服务** - 运行 `SkyApplication`
2. **执行自动登录** - 在 `app.js` 添加登录逻辑
3. **配置域名白名单** - 开发环境勾选"不校验域名"
4. **运行完整测试** - 使用上面的完整测试脚本
5. **查看文档** - 阅读 `购物车功能-使用指南.md`

---

## 📁 相关文件

| 文件 | 用途 |
|------|------|
| `快速修复-添加购物车错误.js` | 自动修复脚本（推荐） |
| `小程序添加购物车-错误诊断.md` | 详细诊断文档 |
| `购物车功能-使用指南.md` | 购物车功能完整教程 |
| `购物车功能-快速测试.md` | 快速测试脚本 |
| `mp-weixin/utils/cart.js` | 购物车工具类 |
| `mp-weixin/api/api.js` | API 接口封装 |

---

## 🆘 仍然无法解决？

### 收集以下信息：

1. **运行自动修复脚本的完整输出**
2. **控制台的完整错误信息**（截图）
3. **Network 标签中的请求详情**
   - 请求 URL
   - Request Headers (特别是 token)
   - Response

### 检查后端日志：

```bash
# 查看后端控制台输出
# 特别关注以下错误：
# - Token 验证失败
# - 参数错误
# - 数据库错误
```

---

## ✅ 修复成功标志

当你看到以下输出时，说明修复成功：

```
✅ 已登录
✅ 后端服务正常
✅ 添加购物车成功！
✅ 工具类添加成功
🎉 一切就绪！
```

或者在页面上：
- 点击"添加购物车"按钮
- 看到提示"已添加到购物车" ✅
- 购物车角标数字增加 ✅

---

## 💡 小贴士

1. **开发时使用测试 Token** - 快速测试功能
2. **生产时使用真实登录** - 保证安全性
3. **后端启动后测试** - 避免网络错误
4. **查看完整文档** - 了解更多功能

---

## 🎉 开始使用

```javascript
// 复制到控制台，一键修复
const script = require('./快速修复-添加购物车错误.js')
// 脚本会自动运行并修复问题
```

---

**祝您使用愉快！** 🛒✨

