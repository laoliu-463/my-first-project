# 🔖 微信登录功能 - API快速参考

## 📦 导入模块

```javascript
const loginUtil = require('./utils/login.js')
const logger = require('./utils/logger.js')
const api = require('./utils/api.js')
const { eventEmitter, EVENTS } = require('./utils/event.js')
```

---

## 🔐 登录模块 (login.js)

### 核心功能

#### `wxLogin()`
微信登录

```javascript
loginUtil.wxLogin()
  .then(data => {
    console.log('登录成功:', data)
    // data = { id, openid, token }
  })
  .catch(err => {
    console.error('登录失败:', err)
  })
```

#### `autoLogin()`
自动登录（检查状态后自动登录）

```javascript
loginUtil.autoLogin()
  .then(() => console.log('登录成功'))
  .catch(err => console.error('登录失败'))
```

#### `checkLoginStatus()`
检查登录状态

```javascript
const isLogin = loginUtil.checkLoginStatus()
if (isLogin) {
  console.log('已登录')
} else {
  console.log('未登录')
}
```

#### `logout()`
退出登录

```javascript
loginUtil.logout()
// 自动清除token、userId、openid、userInfo
```

### 用户信息管理

#### `getUserInfo(forceRefresh)`
获取用户信息

```javascript
// 使用缓存
loginUtil.getUserInfo(false)
  .then(userInfo => {
    console.log('用户信息:', userInfo)
  })

// 强制刷新
loginUtil.getUserInfo(true)
  .then(userInfo => {
    console.log('最新用户信息:', userInfo)
  })
```

#### `updateUserInfo(userInfo)`
更新用户信息

```javascript
loginUtil.updateUserInfo({
  name: '张三',
  phone: '13800138000',
  avatar: 'https://...'
})
```

#### `clearUserInfoCache()`
清除用户信息缓存

```javascript
loginUtil.clearUserInfoCache()
```

### 手机号授权

#### `getPhoneNumber(event)`
获取微信授权的手机号

```xml
<!-- WXML -->
<button 
  open-type="getPhoneNumber" 
  bindgetphonenumber="handleGetPhoneNumber">
  授权手机号
</button>
```

```javascript
// JS
handleGetPhoneNumber(event) {
  loginUtil.getPhoneNumber(event)
    .then(phoneNumber => {
      console.log('手机号:', phoneNumber)
    })
    .catch(err => {
      console.error('获取失败:', err)
    })
}
```

### Token管理

#### `getToken()`
获取Token

```javascript
const token = loginUtil.getToken()
console.log('Token:', token)
```

#### `getUserId()`
获取用户ID

```javascript
const userId = loginUtil.getUserId()
console.log('用户ID:', userId)
```

#### `getOpenId()`
获取OpenID

```javascript
const openid = loginUtil.getOpenId()
console.log('OpenID:', openid)
```

#### `needRefreshToken()`
检查是否需要刷新Token

```javascript
if (loginUtil.needRefreshToken()) {
  console.log('Token即将过期，建议刷新')
}
```

### 登录信息

#### `getLoginSummary()`
获取登录信息摘要

```javascript
const summary = loginUtil.getLoginSummary()
console.log('登录摘要:', summary)
// {
//   isLoggedIn: true,
//   hasToken: true,
//   userId: 123,
//   openid: 'oxxxxxx...',
//   loginTime: '2025/10/28 10:00:00',
//   remainingDays: 6,
//   remainingHours: 168
// }
```

### 事件监听

#### `onLoginStatusChange(callback)`
监听登录状态变化

```javascript
loginUtil.onLoginStatusChange((event) => {
  console.log('状态:', event.status)
  // event.status 可能值: 'logged_in', 'logged_out', 'token_expired'
  
  if (event.status === 'logged_in') {
    console.log('已登录')
  } else if (event.status === 'logged_out') {
    console.log('已退出')
  } else if (event.status === 'token_expired') {
    console.log('Token过期')
  }
})
```

#### `offLoginStatusChange()`
取消监听登录状态变化

```javascript
loginUtil.offLoginStatusChange()
```

---

## 📊 日志模块 (logger.js)

### 基础日志

#### `debug(tag, message, data)`
调试日志

```javascript
logger.debug('MyPage', '页面加载', { id: 123 })
```

#### `info(tag, message, data)`
信息日志

```javascript
logger.info('MyPage', '数据加载成功', { count: 10 })
```

#### `warn(tag, message, data)`
警告日志

```javascript
logger.warn('MyPage', 'API响应较慢', { duration: 3500 })
```

#### `error(tag, message, data)`
错误日志（立即上报）

```javascript
logger.error('MyPage', '数据加载失败', { error: err.message })
```

### 埋点功能

#### `trackPageView(pageName, params)`
页面访问埋点

```javascript
logger.trackPageView('商品详情页', {
  productId: 123,
  from: 'home'
})
```

#### `trackEvent(eventName, eventData)`
用户行为埋点

```javascript
logger.trackEvent('点击购买按钮', {
  productId: 123,
  price: 29.9
})
```

#### `trackLogin(success, method, extra)`
登录事件埋点

```javascript
// 登录成功
logger.trackLogin(true, 'wechat', { userId: 123 })

// 登录失败
logger.trackLogin(false, 'wechat', { error: '网络错误' })
```

#### `trackLogout()`
退出登录埋点

```javascript
logger.trackLogout()
```

#### `trackCart(action, itemData)`
购物车操作埋点

```javascript
// 添加购物车
logger.trackCart('add', { 
  dishId: 1, 
  number: 1,
  price: 29.9 
})

// 删除购物车
logger.trackCart('remove', { dishId: 1 })

// 清空购物车
logger.trackCart('clear', {})
```

#### `trackOrder(action, orderData)`
订单操作埋点

```javascript
// 提交订单
logger.trackOrder('submit', {
  orderId: 123,
  amount: 99.9,
  itemCount: 3
})

// 支付订单
logger.trackOrder('pay', {
  orderId: 123,
  payMethod: 'wechat'
})

// 取消订单
logger.trackOrder('cancel', { orderId: 123 })
```

### 性能监控

#### `trackApiPerformance(api, duration, success)`
接口性能监控

```javascript
const startTime = Date.now()

api.getShoppingCartList()
  .then(res => {
    const duration = Date.now() - startTime
    logger.trackApiPerformance('/user/shoppingCart/list', duration, true)
  })
  .catch(err => {
    const duration = Date.now() - startTime
    logger.trackApiPerformance('/user/shoppingCart/list', duration, false)
  })
```

### 错误追踪

#### `trackError(err, context)`
错误追踪

```javascript
try {
  // 业务代码
  throw new Error('数据格式错误')
} catch (err) {
  logger.trackError(err, '解析商品数据失败')
}
```

### 应用生命周期

#### `trackAppLaunch(options)`
小程序启动

```javascript
// 在 App.onLaunch 中调用
App({
  onLaunch(options) {
    logger.trackAppLaunch(options)
  }
})
```

#### `trackAppShow()`
小程序前台显示

```javascript
// 在 App.onShow 中调用
App({
  onShow() {
    logger.trackAppShow()
  }
})
```

#### `trackAppHide()`
小程序后台隐藏

```javascript
// 在 App.onHide 中调用
App({
  onHide() {
    logger.trackAppHide()
  }
})
```

#### `flushLogs()`
批量上报日志

```javascript
// 手动触发日志上报
logger.flushLogs()
```

---

## 🎪 事件模块 (event.js)

### 事件管理器

#### `eventEmitter.on(eventName, callback)`
订阅事件

```javascript
loginUtil.eventEmitter.on(loginUtil.EVENTS.LOGIN_SUCCESS, (data) => {
  console.log('登录成功:', data)
})
```

#### `eventEmitter.off(eventName, callback)`
取消订阅

```javascript
// 取消特定回调
eventEmitter.off(EVENTS.LOGIN_SUCCESS, myCallback)

// 取消所有回调
eventEmitter.off(EVENTS.LOGIN_SUCCESS)
```

#### `eventEmitter.once(eventName, callback)`
一次性订阅

```javascript
eventEmitter.once(EVENTS.LOGIN_SUCCESS, (data) => {
  console.log('首次登录成功')
  // 只会触发一次
})
```

#### `eventEmitter.emit(eventName, data)`
触发事件

```javascript
eventEmitter.emit(EVENTS.LOGIN_SUCCESS, {
  userId: 123,
  timestamp: Date.now()
})
```

### 事件常量

```javascript
const EVENTS = {
  // 登录相关
  LOGIN_SUCCESS: 'login:success',           // 登录成功
  LOGIN_FAILED: 'login:failed',             // 登录失败
  LOGOUT: 'login:logout',                   // 退出登录
  TOKEN_EXPIRED: 'login:token_expired',     // Token过期
  TOKEN_REFRESHED: 'login:token_refreshed', // Token刷新成功
  
  // 用户信息
  USER_INFO_UPDATED: 'user:info_updated',   // 用户信息更新
  
  // 网络请求
  REQUEST_START: 'request:start',           // 请求开始
  REQUEST_SUCCESS: 'request:success',       // 请求成功
  REQUEST_FAILED: 'request:failed',         // 请求失败
}
```

---

## 🌐 网络请求模块 (request.js)

### 基础请求

#### `request.get(url, data, options)`
GET请求

```javascript
request.get('/user/shop/status')
  .then(data => {
    console.log('店铺状态:', data)
  })

request.get('/user/dish/list', { categoryId: 1 })
  .then(data => {
    console.log('菜品列表:', data)
  })
```

#### `request.post(url, data, options)`
POST请求

```javascript
request.post('/user/shoppingCart/add', {
  dishId: 1,
  number: 1,
  dishFlavor: ''
})
.then(data => {
  console.log('添加成功')
})
```

#### `request.put(url, data, options)`
PUT请求

```javascript
request.put('/user/addressBook', {
  id: 1,
  name: '张三',
  phone: '13800138000'
})
.then(data => {
  console.log('更新成功')
})
```

#### `request.del(url, data, options)`
DELETE请求

```javascript
request.del('/user/addressBook', { id: 1 })
  .then(data => {
    console.log('删除成功')
  })
```

#### `request.upload(url, filePath, name, formData)`
文件上传

```javascript
wx.chooseImage({
  success: (res) => {
    const filePath = res.tempFilePaths[0]
    
    request.upload('/admin/common/upload', filePath, 'file')
      .then(url => {
        console.log('上传成功:', url)
      })
  }
})
```

### 请求选项

```javascript
// 自定义选项
request.get('/user/dish/list', { categoryId: 1 }, {
  showLoading: true,      // 是否显示加载提示（默认true）
  loadingText: '加载中...', // 加载提示文字
  timeout: 10000          // 超时时间（毫秒）
})
```

---

## 🔌 API模块 (api.js)

### 用户相关

```javascript
// 用户登录
api.userLogin('微信code')

// 获取用户信息
api.getUserInfo()

// 获取手机号
api.getPhoneNumber('微信授权code')
```

### 分类相关

```javascript
// 查询分类列表
api.getCategoryList(1)  // 1-菜品分类 2-套餐分类
```

### 菜品相关

```javascript
// 根据分类查询菜品
api.getDishListByCategoryId(1)
```

### 套餐相关

```javascript
// 根据分类查询套餐
api.getSetmealListByCategoryId(1)

// 查询套餐详情
api.getSetmealDetail(1)
```

### 购物车相关

```javascript
// 添加购物车
api.addShoppingCart({
  dishId: 1,
  number: 1,
  dishFlavor: '不辣'
})

// 查看购物车
api.getShoppingCartList()

// 清空购物车
api.cleanShoppingCart()

// 删除购物车商品
api.subShoppingCart({ dishId: 1 })
```

### 地址簿相关

```javascript
// 查询所有地址
api.getAddressList()

// 新增地址
api.addAddress({
  name: '张三',
  phone: '13800138000',
  province: '北京市',
  city: '北京市',
  district: '朝阳区',
  detail: 'xxx小区xxx号'
})

// 修改地址
api.updateAddress({ id: 1, name: '李四' })

// 删除地址
api.deleteAddress(1)

// 查询默认地址
api.getDefaultAddress()

// 设置默认地址
api.setDefaultAddress(1)

// 根据id查询地址
api.getAddressById(1)
```

### 订单相关

```javascript
// 用户下单
api.submitOrder({
  addressBookId: 1,
  payMethod: 1,
  remark: '少放辣椒'
})

// 订单支付
api.payOrder({ orderNumber: '202510280001' })

// 查询订单详情
api.getOrderDetail(1)

// 查询历史订单
api.getHistoryOrders(1, 10, null)  // 页码, 每页数量, 状态

// 再来一单
api.repetitionOrder(1)

// 取消订单
api.cancelOrder(1)

// 催单
api.reminderOrder(1)
```

### 店铺相关

```javascript
// 查询店铺营业状态
api.getShopStatus()
```

### 文件上传

```javascript
// 上传文件
api.uploadFile(filePath)
```

---

## 💡 完整示例

### 页面中使用登录功能

```javascript
const loginUtil = require('../../utils/login.js')
const logger = require('../../utils/logger.js')
const api = require('../../utils/api.js')

Page({
  data: {
    isLogin: false,
    userInfo: null,
    cartList: []
  },

  onLoad(options) {
    // 页面访问埋点
    logger.trackPageView('首页', { from: options.from })
    
    // 检查登录状态
    this.checkLogin()
    
    // 监听登录状态变化
    this.setupLoginListener()
  },

  onUnload() {
    // 取消监听
    loginUtil.offLoginStatusChange()
  },

  // 检查登录状态
  checkLogin() {
    const isLogin = loginUtil.checkLoginStatus()
    this.setData({ isLogin })
    
    if (isLogin) {
      this.loadUserInfo()
      this.loadCartList()
    }
  },

  // 设置登录状态监听
  setupLoginListener() {
    loginUtil.onLoginStatusChange((event) => {
      if (event.status === 'logged_in') {
        this.setData({ isLogin: true })
        this.loadUserInfo()
        this.loadCartList()
      } else if (event.status === 'logged_out') {
        this.setData({ 
          isLogin: false, 
          userInfo: null,
          cartList: []
        })
      }
    })
  },

  // 加载用户信息
  loadUserInfo() {
    loginUtil.getUserInfo()
      .then(userInfo => {
        this.setData({ userInfo })
      })
      .catch(err => {
        logger.trackError(err, '获取用户信息失败')
      })
  },

  // 加载购物车
  loadCartList() {
    const startTime = Date.now()
    
    api.getShoppingCartList()
      .then(list => {
        this.setData({ cartList: list })
        
        // 性能监控
        logger.trackApiPerformance(
          '/user/shoppingCart/list',
          Date.now() - startTime,
          true
        )
      })
      .catch(err => {
        logger.trackError(err, '加载购物车失败')
      })
  },

  // 添加购物车
  handleAddCart(e) {
    const { dishId } = e.currentTarget.dataset
    
    logger.trackEvent('点击添加购物车', { dishId })
    
    api.addShoppingCart({ dishId, number: 1 })
      .then(() => {
        logger.trackCart('add', { dishId, success: true })
        
        wx.showToast({
          title: '添加成功',
          icon: 'success'
        })
        
        this.loadCartList()
      })
      .catch(err => {
        logger.trackCart('add', { dishId, success: false })
        logger.trackError(err, '添加购物车失败')
      })
  },

  // 手动登录
  handleLogin() {
    loginUtil.wxLogin()
  },

  // 退出登录
  handleLogout() {
    wx.showModal({
      title: '提示',
      content: '确定要退出登录吗？',
      success: (res) => {
        if (res.confirm) {
          loginUtil.logout()
        }
      }
    })
  }
})
```

---

## 🎯 快速查找

| 需求 | API |
|------|-----|
| 微信登录 | `loginUtil.wxLogin()` |
| 自动登录 | `loginUtil.autoLogin()` |
| 检查登录 | `loginUtil.checkLoginStatus()` |
| 退出登录 | `loginUtil.logout()` |
| 获取用户信息 | `loginUtil.getUserInfo()` |
| 获取手机号 | `loginUtil.getPhoneNumber(event)` |
| 监听登录状态 | `loginUtil.onLoginStatusChange()` |
| 页面访问埋点 | `logger.trackPageView()` |
| 行为埋点 | `logger.trackEvent()` |
| 错误追踪 | `logger.trackError()` |
| 购物车操作 | `api.addShoppingCart()` |
| 订单操作 | `api.submitOrder()` |

---

## 📚 相关文档

- [功能完善说明](./小程序登录功能-完善说明.md)
- [使用示例代码](./mp-weixin/utils/usage-examples.js)
- [快速开始指南](./小程序登录功能-快速开始.md)

