/**
 * 用户信息授权示例页面
 * 
 * 功能：
 * - 检查用户授权状态
 * - 请求用户信息授权
 * - 显示用户信息
 */

const loginUtil = require('../utils/login.js')
const logger = require('../utils/logger.js')

Page({
  data: {
    hasUserInfo: false,
    userProfile: null
  },

  onLoad(options) {
    console.log('=== 用户授权示例页面加载 ===')
    
    // 页面访问埋点
    logger.trackPageView('用户授权示例页面', options)
    
    // 检查授权状态
    this.checkUserAuth()
    
    // 监听用户信息更新事件
    this.setupEventListener()
  },

  onShow() {
    // 每次显示时检查授权状态
    this.checkUserAuth()
  },

  onUnload() {
    // 取消事件监听
    this.removeEventListener()
  },

  /**
   * 检查用户授权状态
   */
  checkUserAuth() {
    console.log('[UserAuth] 检查用户授权状态...')
    
    const hasUserInfo = loginUtil.checkUserProfileAuth()
    
    if (hasUserInfo) {
      // 已授权，获取用户信息
      const userProfile = loginUtil.getSavedUserProfile()
      
      console.log('[UserAuth] ✅ 用户已授权:', userProfile)
      
      this.setData({
        hasUserInfo: true,
        userProfile: userProfile
      })
    } else {
      console.log('[UserAuth] ⚠️ 用户未授权')
      
      this.setData({
        hasUserInfo: false,
        userProfile: null
      })
    }
  },

  /**
   * 设置事件监听
   */
  setupEventListener() {
    // 监听用户信息更新事件
    loginUtil.eventEmitter.on(loginUtil.EVENTS.USER_INFO_UPDATED, this.onUserInfoUpdated.bind(this))
  },

  /**
   * 移除事件监听
   */
  removeEventListener() {
    loginUtil.eventEmitter.off(loginUtil.EVENTS.USER_INFO_UPDATED, this.onUserInfoUpdated.bind(this))
  },

  /**
   * 用户信息更新事件处理
   */
  onUserInfoUpdated(userProfile) {
    console.log('[UserAuth] 用户信息已更新:', userProfile)
    
    this.setData({
      hasUserInfo: true,
      userProfile: userProfile
    })
  },

  /**
   * 点击授权按钮
   */
  handleGetUserProfile() {
    console.log('[UserAuth] 用户点击授权按钮')
    
    // 埋点：点击授权
    logger.trackEvent('点击授权按钮', {
      page: 'user-auth-example',
      timestamp: Date.now()
    })
    
    // 显示加载提示
    wx.showLoading({
      title: '授权中...',
      mask: true
    })
    
    // 请求用户授权
    loginUtil.requestUserProfile()
      .then((userProfile) => {
        wx.hideLoading()
        
        console.log('[UserAuth] ✅ 授权成功:', userProfile)
        
        // 埋点：授权成功
        logger.trackEvent('授权成功', {
          nickName: userProfile.nickName,
          gender: userProfile.gender,
          timestamp: Date.now()
        })
        
        // 显示成功提示
        wx.showToast({
          title: '授权成功',
          icon: 'success',
          duration: 1500
        })
        
        // 数据会通过事件监听自动更新，无需手动setData
      })
      .catch((err) => {
        wx.hideLoading()
        
        console.error('[UserAuth] ❌ 授权失败:', err)
        
        // 埋点：授权失败
        logger.trackEvent('授权失败', {
          error: err.message,
          timestamp: Date.now()
        })
        
        // 用户拒绝授权
        if (err.message === '用户拒绝授权') {
          wx.showModal({
            title: '温馨提示',
            content: '授权后可以使用更多功能哦～',
            showCancel: true,
            confirmText: '重新授权',
            cancelText: '暂不授权',
            success: (res) => {
              if (res.confirm) {
                // 用户选择重新授权
                this.handleGetUserProfile()
              }
            }
          })
        } else {
          // 其他错误
          wx.showToast({
            title: '授权失败，请重试',
            icon: 'none',
            duration: 2000
          })
        }
      })
  },

  /**
   * 跳转到订单页面
   */
  goToOrders() {
    // 检查授权状态
    if (!this.data.hasUserInfo) {
      wx.showToast({
        title: '请先授权登录',
        icon: 'none'
      })
      return
    }
    
    console.log('[UserAuth] 跳转到订单页面')
    
    wx.navigateTo({
      url: '/pages/historyOrder/historyOrder'
    })
  },

  /**
   * 跳转到地址管理
   */
  goToAddress() {
    // 检查授权状态
    if (!this.data.hasUserInfo) {
      wx.showToast({
        title: '请先授权登录',
        icon: 'none'
      })
      return
    }
    
    console.log('[UserAuth] 跳转到地址管理')
    
    wx.navigateTo({
      url: '/pages/address/address'
    })
  },

  /**
   * 跳转到设置页面
   */
  goToSettings() {
    console.log('[UserAuth] 跳转到设置页面')
    
    wx.showToast({
      title: '功能开发中',
      icon: 'none'
    })
  }
})

