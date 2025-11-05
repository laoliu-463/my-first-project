# 苍穹外卖小程序

## 📱 项目说明

这是苍穹外卖项目的微信小程序端，提供用户点餐、下单、支付等功能。

## ✅ 已实现功能

- ✅ **微信登录** - 自动登录、Token管理
- ✅ **商品浏览** - 分类、菜品、套餐查询
- ✅ **购物车** - 添加、删除、清空
- ✅ **地址管理** - 新增、编辑、删除、设为默认
- ✅ **订单管理** - 下单、支付、查看历史订单
- ✅ **店铺状态** - 查看营业状态

## 🚀 快速开始

### 1. 配置说明

#### 小程序AppID
```
AppID: wx576a36e56f5e14e3
```

#### 后端API地址配置

打开 `utils/config.js`，配置后端地址：

```javascript
const ENV = 'development'  // 当前环境

// 开发环境
development: {
  baseURL: 'http://localhost:8080',  // 本地后端地址
}
```

### 2. 启动步骤

#### Step 1: 启动后端服务

```powershell
# 在项目根目录
cd sky-take-out
# 运行后端服务（确保MySQL和Redis已启动）
```

#### Step 2: 打开小程序

1. 打开微信开发者工具
2. 导入项目，选择 `mp-weixin` 目录
3. 点击"编译"运行

### 3. 验证登录

打开小程序后，控制台应该显示：

```
=================================
🚀 苍穹外卖小程序启动
=================================
[Login] 🚀 开始微信登录流程...
✅ 登录成功！
```

查看 Storage 中应该有：
- `token` - JWT令牌
- `userId` - 用户ID
- `openid` - 微信OpenID

## 📁 项目结构

```
mp-weixin/
├── utils/                    # 工具类
│   ├── config.js            # 配置文件（环境、API地址）
│   ├── request.js           # 网络请求封装
│   ├── login.js             # 登录工具类
│   └── api.js               # API接口封装
├── pages/                    # 页面
│   ├── index/               # 首页（商品列表）
│   ├── order/               # 订单页
│   ├── my/                  # 我的页面
│   ├── address/             # 地址管理
│   └── ...
├── components/               # 组件
├── static/                   # 静态资源
├── app.js                   # 应用入口
├── app.json                 # 应用配置
└── app.wxss                 # 全局样式
```

## 💻 开发指南

### 使用登录功能

```javascript
const loginUtil = require('../../utils/login.js')

// 检查是否登录
if (loginUtil.checkLoginStatus()) {
  console.log('已登录')
}

// 手动登录
loginUtil.wxLogin().then(() => {
  console.log('登录成功')
})

// 退出登录
loginUtil.logout()
```

### 调用API接口

```javascript
const api = require('../../utils/api.js')

// 所有接口会自动携带Token

// 获取分类列表
api.getCategoryList(1).then(data => {
  console.log('分类列表:', data)
})

// 获取用户信息
api.getUserInfo().then(userInfo => {
  console.log('用户信息:', userInfo)
})

// 提交订单
api.submitOrder({
  addressBookId: 1,
  payMethod: 1
}).then(result => {
  console.log('订单号:', result.orderNumber)
})
```

### 使用网络请求

```javascript
const request = require('../../utils/request.js')

// GET请求
request.get('/user/category/list', { type: 1 })
  .then(data => console.log(data))

// POST请求
request.post('/user/shoppingCart/add', {
  dishId: 1,
  number: 1
})

// 不显示loading
request.get('/user/shop/status', {}, {
  showLoading: false
})
```

## 🔧 配置项

### 环境配置（utils/config.js）

```javascript
// 切换环境
const ENV = 'development'  // development | test | production

// 开发环境配置
development: {
  baseURL: 'http://localhost:8080',
  timeout: 10000
}

// 生产环境配置
production: {
  baseURL: 'https://your-domain.com',
  timeout: 5000
}
```

### 小程序配置（app.json）

- `pages` - 页面路径列表
- `window` - 全局窗口配置
- `tabBar` - 底部导航栏（如需要）

## 📝 API接口列表

### 用户相关
- `POST /user/user/login` - 微信登录
- `GET /user/user/info` - 获取用户信息

### 商品相关
- `GET /user/category/list` - 分类列表
- `GET /user/dish/list` - 菜品列表
- `GET /user/setmeal/list` - 套餐列表

### 购物车
- `POST /user/shoppingCart/add` - 添加购物车
- `GET /user/shoppingCart/list` - 购物车列表
- `DELETE /user/shoppingCart/clean` - 清空购物车

### 订单
- `POST /user/order/submit` - 提交订单
- `GET /user/order/historyOrders` - 历史订单
- `PUT /user/order/payment` - 订单支付

### 地址
- `GET /user/addressBook/list` - 地址列表
- `POST /user/addressBook` - 新增地址
- `PUT /user/addressBook` - 修改地址

完整API列表请查看 `utils/api.js`

## 🐛 常见问题

### Q1: 登录失败？

**检查**：
1. 后端服务是否启动
2. `utils/config.js` 中的 `baseURL` 是否正确
3. AppID配置是否正确

### Q2: 401错误？

**原因**：Token过期

**解决**：重新打开小程序会自动登录

### Q3: 网络连接失败？

**检查**：
1. 后端服务是否运行在配置的地址
2. 微信开发者工具 → 详情 → 不校验合法域名（开发时）

### Q4: 真机测试？

**步骤**：
1. 获取电脑局域网IP（如：192.168.1.100）
2. 修改 `config.js` 的 `baseURL` 为局域网IP
3. 点击"预览"，扫码测试

## 📚 相关文档

- [快速开始指南](../docs/WECHAT-LOGIN-QUICKSTART.md)
- [完整实现指南](../docs/WECHAT-LOGIN-IMPLEMENTATION-GUIDE.md)
- [需求设计文档](../docs/WECHAT-LOGIN-REQUIREMENT-DESIGN.md)

## 🚀 部署上线

### 1. 修改配置

```javascript
// utils/config.js
const ENV = 'production'  // 改为production

production: {
  baseURL: 'https://your-domain.com',  // 正式域名
}
```

### 2. 配置服务器域名

登录[微信公众平台](https://mp.weixin.qq.com/)，配置：
- request合法域名
- uploadFile合法域名
- downloadFile合法域名

### 3. 上传代码

1. 微信开发者工具 → 上传
2. 微信公众平台 → 提交审核
3. 审核通过后发布

## 📞 技术支持

如有问题，请查看相关文档或联系开发团队。

---

**Happy Coding!** 🎉

