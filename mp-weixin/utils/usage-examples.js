/**
 * 登录功能使用示例
 * 
 * 本文件展示了如何使用增强后的微信登录功能
 */

const loginUtil = require('./login.js')
const logger = require('./logger.js')
const api = require('./api.js')

/**
 * 示例1: 页面中使用登录功能
 */
const pageExample = {
  data: {
    isLogin: false,
    userInfo: null
  },

  onLoad() {
    // 检查登录状态
    this.checkLoginStatus()
    
    // 监听登录状态变化
    this.setupLoginListener()
  },

  onUnload() {
    // 取消监听
    loginUtil.offLoginStatusChange()
  },

  // 检查登录状态
  checkLoginStatus() {
    const isLogin = loginUtil.checkLoginStatus()
    this.setData({ isLogin })
    
    if (isLogin) {
      // 已登录，获取用户信息
      this.loadUserInfo()
    }
  },

  // 加载用户信息
  loadUserInfo() {
    loginUtil.getUserInfo()
      .then((userInfo) => {
        console.log('用户信息:', userInfo)
        this.setData({ userInfo })
      })
      .catch((err) => {
        console.error('获取用户信息失败:', err)
      })
  },

  // 监听登录状态变化
  setupLoginListener() {
    loginUtil.onLoginStatusChange((event) => {
      console.log('登录状态变化:', event)
      
      if (event.status === 'logged_in') {
        // 登录成功
        this.setData({ isLogin: true })
        this.loadUserInfo()
      } else if (event.status === 'logged_out') {
        // 退出登录
        this.setData({ 
          isLogin: false, 
          userInfo: null 
        })
      }
    })
  },

  // 手动触发登录
  handleLogin() {
    loginUtil.wxLogin()
      .then(() => {
        console.log('登录成功')
        // 登录成功后会自动触发状态变化事件
      })
      .catch((err) => {
        console.error('登录失败:', err)
      })
  },

  // 退出登录
  handleLogout() {
    loginUtil.logout()
  }
}

/**
 * 示例2: 获取手机号授权
 */
const phoneAuthExample = {
  // WXML中需要添加按钮:
  // <button open-type="getPhoneNumber" bindgetphonenumber="handleGetPhoneNumber">
  //   授权手机号
  // </button>

  handleGetPhoneNumber(event) {
    loginUtil.getPhoneNumber(event)
      .then((phoneNumber) => {
        console.log('获取手机号成功:', phoneNumber)
        
        wx.showToast({
          title: '授权成功',
          icon: 'success'
        })
        
        // 刷新用户信息
        loginUtil.getUserInfo(true)
          .then((userInfo) => {
            console.log('更新后的用户信息:', userInfo)
          })
      })
      .catch((err) => {
        console.error('获取手机号失败:', err)
        
        if (err.message === '用户拒绝授权') {
          wx.showToast({
            title: '您取消了授权',
            icon: 'none'
          })
        }
      })
  }
}

/**
 * 示例3: 使用事件监听器
 */
const eventListenerExample = {
  onLoad() {
    // 监听登录成功事件
    loginUtil.eventEmitter.on(loginUtil.EVENTS.LOGIN_SUCCESS, (data) => {
      console.log('监听到登录成功事件:', data)
      logger.trackLogin(true, 'wechat', { userId: data.userId })
    })
    
    // 监听登录失败事件
    loginUtil.eventEmitter.on(loginUtil.EVENTS.LOGIN_FAILED, (data) => {
      console.log('监听到登录失败事件:', data)
      logger.trackLogin(false, 'wechat', { error: data.error })
    })
    
    // 监听用户信息更新事件
    loginUtil.eventEmitter.on(loginUtil.EVENTS.USER_INFO_UPDATED, (data) => {
      console.log('用户信息已更新:', data)
      this.setData({ userInfo: data })
    })
  },

  onUnload() {
    // 取消所有监听
    loginUtil.eventEmitter.off(loginUtil.EVENTS.LOGIN_SUCCESS)
    loginUtil.eventEmitter.off(loginUtil.EVENTS.LOGIN_FAILED)
    loginUtil.eventEmitter.off(loginUtil.EVENTS.USER_INFO_UPDATED)
  }
}

/**
 * 示例4: 使用埋点功能
 */
const analyticsExample = {
  onLoad(options) {
    // 记录页面访问
    logger.trackPageView('商品详情页', {
      productId: options.id,
      from: options.from
    })
  },

  // 添加购物车
  addToCart(dishId) {
    const startTime = Date.now()
    
    api.addShoppingCart({ dishId, number: 1 })
      .then((res) => {
        // 记录成功
        logger.trackCart('add', {
          dishId,
          success: true
        })
        
        // 记录接口性能
        const duration = Date.now() - startTime
        logger.trackApiPerformance('/user/shoppingCart/add', duration, true)
        
        wx.showToast({
          title: '添加成功',
          icon: 'success'
        })
      })
      .catch((err) => {
        // 记录失败
        logger.trackCart('add', {
          dishId,
          success: false,
          error: err.message
        })
        
        // 记录错误
        logger.trackError(err, '添加购物车失败')
      })
  },

  // 提交订单
  submitOrder(orderData) {
    logger.trackOrder('submit', {
      totalAmount: orderData.amount,
      itemCount: orderData.orderDetail.length
    })
    
    api.submitOrder(orderData)
      .then((res) => {
        logger.trackOrder('submit_success', {
          orderId: res.id
        })
      })
      .catch((err) => {
        logger.trackError(err, '提交订单失败')
      })
  }
}

/**
 * 示例5: 在app.js中集成日志
 */
const appIntegrationExample = {
  onLaunch(options) {
    // 记录小程序启动
    logger.trackAppLaunch(options)
    
    // 自动登录
    loginUtil.autoLogin()
      .then(() => {
        console.log('自动登录成功')
        const summary = loginUtil.getLoginSummary()
        console.log('登录状态:', summary)
      })
      .catch((err) => {
        logger.trackError(err, '自动登录失败')
      })
  },

  onShow() {
    // 记录小程序前台显示
    logger.trackAppShow()
  },

  onHide() {
    // 记录小程序后台隐藏
    logger.trackAppHide()
  },

  onError(err) {
    // 记录全局错误
    logger.trackError(new Error(err), '小程序全局错误')
  }
}

/**
 * 示例6: 完整的登录页面示例
 */
const completeLoginPageExample = {
  data: {
    isLogin: false,
    userInfo: null,
    loginSummary: null
  },

  onLoad() {
    this.checkLogin()
  },

  onShow() {
    // 每次显示时检查登录状态
    this.checkLogin()
  },

  // 检查登录状态
  checkLogin() {
    const isLogin = loginUtil.checkLoginStatus()
    const loginSummary = loginUtil.getLoginSummary()
    
    this.setData({ 
      isLogin, 
      loginSummary 
    })
    
    if (isLogin) {
      this.loadUserInfo()
    }
  },

  // 加载用户信息（优先使用缓存）
  loadUserInfo() {
    loginUtil.getUserInfo(false) // false表示使用缓存
      .then((userInfo) => {
        this.setData({ userInfo })
      })
      .catch((err) => {
        console.error('获取用户信息失败:', err)
      })
  },

  // 刷新用户信息（强制从服务器获取）
  refreshUserInfo() {
    wx.showLoading({ title: '加载中...' })
    
    loginUtil.getUserInfo(true) // true表示强制刷新
      .then((userInfo) => {
        wx.hideLoading()
        this.setData({ userInfo })
        
        wx.showToast({
          title: '刷新成功',
          icon: 'success'
        })
      })
      .catch((err) => {
        wx.hideLoading()
        console.error('刷新失败:', err)
      })
  },

  // 微信登录
  handleWxLogin() {
    wx.showLoading({ title: '登录中...' })
    
    loginUtil.wxLogin()
      .then(() => {
        wx.hideLoading()
        this.checkLogin()
      })
      .catch((err) => {
        wx.hideLoading()
        // 错误已在login.js中处理
      })
  },

  // 退出登录
  handleLogout() {
    wx.showModal({
      title: '提示',
      content: '确定要退出登录吗？',
      success: (res) => {
        if (res.confirm) {
          loginUtil.logout()
          this.setData({
            isLogin: false,
            userInfo: null,
            loginSummary: null
          })
        }
      }
    })
  }
}

module.exports = {
  pageExample,
  phoneAuthExample,
  eventListenerExample,
  analyticsExample,
  appIntegrationExample,
  completeLoginPageExample
}

