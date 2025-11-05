# 🚀 前端登录功能测试指南

## 📱 快速测试步骤

### 第1步：打开微信开发者工具

1. 启动**微信开发者工具**
2. 导入项目：选择 `mp-weixin` 目录
3. AppID：`wx576a36e56f5e14e3`

### 第2步：配置开发设置（重要！）

**必须操作**：
- 点击右上角 **"详情"**
- 选择 **"本地设置"**
- ✅ 勾选 **"不校验合法域名、web-view（业务域名）、TLS 版本以及 HTTPS 证书"**

### 第3步：编译运行

点击工具栏的 **"编译"** 按钮

---

## 🔍 验证登录成功

### 方式1：查看控制台日志（推荐）

在 **"控制台（Console）"** 标签页，应该看到：

```
=================================
🚀 苍穹外卖小程序启动
=================================
[Login] 🔐 检查登录状态...
[Login] 未找到Token
[Login] ⚠️ 未登录或Token已过期，开始自动登录...
[Login] 🚀 开始微信登录流程...
[Login] ✅ 获取微信code成功: 061xxx...
[Request] POST /user/user/login
[Login] ✅ 后端登录成功
[Login] 💾 登录信息已保存到本地存储
✅ 登录成功！
📊 登录状态: {
  isLoggedIn: true,
  userId: 1,
  openid: 'oXXX...',
  remainingDays: 7
}
```

### 方式2：查看Storage

1. 点击 **"调试器"** 标签
2. 选择 **"Storage"** → **"Storage"**
3. 应该看到：

```
✅ token: eyJhbGciOiJIUzI1NiJ9...
✅ userId: 1
✅ openid: oXXXXXXXXXXXXXXXXX
✅ loginTime: 1730000000000
```

### 方式3：在控制台手动测试

在控制台（Console）输入以下命令测试：

```javascript
// 1. 检查登录状态
const loginUtil = require('./utils/login.js')
loginUtil.checkLoginStatus()
// 应该返回：true

// 2. 查看登录信息摘要
loginUtil.getLoginSummary()
// 应该显示完整的登录信息

// 3. 获取Token
loginUtil.getToken()
// 应该返回Token字符串

// 4. 测试API调用
const api = require('./utils/api.js')
api.getShopStatus().then(data => console.log('店铺状态:', data))
// 应该返回：1（营业中）
```

---

## ✅ 成功标志

- ✅ 控制台显示 "✅ 登录成功！"
- ✅ Storage中有 token、userId、openid、loginTime
- ✅ 没有错误提示
- ✅ 可以正常调用API接口

---

## 🎯 核心功能说明

### 已实现功能

- ✅ **自动登录** - 打开小程序自动调用微信登录
- ✅ **Token管理** - 自动存储和携带Token
- ✅ **状态检查** - 检查登录状态和Token有效期
- ✅ **自动刷新** - Token过期自动清除并重新登录
- ✅ **统一请求** - 所有API调用自动携带Token

### 核心文件

```
mp-weixin/
├── utils/
│   ├── config.js       ✅ 环境配置
│   ├── request.js      ✅ 网络请求封装
│   ├── login.js        ✅ 登录工具类
│   └── api.js          ✅ API接口封装
└── app.js              ✅ 应用入口（已集成自动登录）
```

---

## 💻 在页面中使用登录功能

### 示例1：检查登录状态

```javascript
const loginUtil = require('../../utils/login.js')

Page({
  onLoad: function() {
    if (loginUtil.checkLoginStatus()) {
      console.log('✅ 已登录')
      // 可以调用需要登录的接口
    } else {
      console.log('❌ 未登录')
      // 等待自动登录完成
    }
  }
})
```

### 示例2：调用API接口

```javascript
const api = require('../../utils/api.js')

Page({
  onLoad: function() {
    // 所有接口自动携带Token，无需手动处理
    
    // 获取分类列表
    api.getCategoryList(1)
      .then(data => {
        console.log('分类列表:', data)
        this.setData({ categories: data })
      })
    
    // 获取用户信息
    api.getUserInfo()
      .then(userInfo => {
        console.log('用户信息:', userInfo)
        this.setData({ userInfo })
      })
  }
})
```

### 示例3：手动登录/退出

```javascript
const loginUtil = require('../../utils/login.js')

Page({
  // 手动登录
  handleLogin: function() {
    loginUtil.wxLogin()
      .then(() => {
        wx.showToast({ title: '登录成功' })
      })
      .catch(err => {
        wx.showToast({ title: '登录失败', icon: 'none' })
      })
  },
  
  // 退出登录
  handleLogout: function() {
    wx.showModal({
      title: '确认',
      content: '确定要退出登录吗？',
      success: (res) => {
        if (res.confirm) {
          loginUtil.logout()
          wx.showToast({ title: '已退出登录' })
        }
      }
    })
  }
})
```

---

## 🔧 配置说明

### 环境配置（utils/config.js）

```javascript
// 当前环境
const ENV = 'development'  // development | test | production

// 开发环境（无需后端，仅前端测试）
development: {
  baseURL: 'http://localhost:8080',  // 如有后端，填写后端地址
  timeout: 10000
}

// 生产环境（上线时修改）
production: {
  baseURL: 'https://your-domain.com',  // 正式域名
  timeout: 5000
}
```

---

## ❓ 常见问题

### Q1: 控制台显示登录失败？

**检查**：
1. 是否勾选了"不校验合法域名"？
2. 查看具体错误信息
3. 微信开放平台的AppID和Secret是否配置正确

### Q2: 没有看到登录日志？

**解决**：
- 点击"编译"按钮重新编译
- 查看控制台是否有报错
- 检查app.js是否正确加载

### Q3: Storage中没有Token？

**原因**：
- 登录可能失败
- 查看控制台的详细错误信息
- 确认微信登录是否成功

### Q4: 如何调试？

**方法**：
1. 查看控制台的完整日志
2. 在控制台手动测试（见上面的测试命令）
3. 在代码中添加 `console.log()` 输出调试信息

---

## 📚 详细文档

- [开发实现指南](../docs/WECHAT-LOGIN-IMPLEMENTATION-GUIDE.md) - 详细的代码说明
- [需求设计文档](../docs/WECHAT-LOGIN-REQUIREMENT-DESIGN.md) - 完整的技术方案
- [小程序说明](./README.md) - 小程序整体说明

---

## 🎉 测试完成后

如果看到"✅ 登录成功！"，说明登录功能正常运行！

可以开始：
- 浏览商品页面
- 添加购物车
- 下单支付
- 所有接口都会自动携带Token

---

**测试愉快！** 🚀

