/**
 * 微信登录工具类
 * 
 * 功能：
 * - 微信登录（wxLogin）
 * - 自动登录（autoLogin）
 * - 登录状态检查（checkLoginStatus）
 * - Token管理（getToken、saveLoginInfo、logout）
 * - 用户信息缓存管理
 * - 登录状态事件通知
 */

const request = require('./request.js')
const { eventEmitter, EVENTS } = require('./event.js')

// Token有效期（7天，单位：毫秒）
const TOKEN_EXPIRE_TIME = 7 * 24 * 60 * 60 * 1000

// 用户信息缓存
let userInfoCache = null

/**
 * 微信登录
 * @returns {Promise<Object>} 登录结果 {id, openid, token}
 */
function wxLogin() {
  return new Promise((resolve, reject) => {
    console.log('[Login] 🚀 开始微信登录流程...')
    
    // 1. 调用微信登录接口获取code
    wx.login({
      success: (res) => {
        if (res.code) {
          console.log('[Login] ✅ 获取微信code成功:', res.code.substring(0, 10) + '...')
          
          // 2. 发送code到后端服务器
          request.post('/user/user/login', {
            code: res.code
          }, {
            showLoading: true,
            loadingText: '登录中...'
          })
          .then((data) => {
            console.log('[Login] ✅ 后端登录成功:', {
              userId: data.id,
              openid: data.openid ? data.openid.substring(0, 10) + '...' : '',
              token: data.token ? data.token.substring(0, 20) + '...' : ''
            })
            
            // 3. 保存登录信息
            saveLoginInfo(data)
            
            // 4. 触发登录成功事件
            eventEmitter.emit(EVENTS.LOGIN_SUCCESS, {
              userId: data.id,
              openid: data.openid,
              timestamp: Date.now()
            })
            
            // 5. 显示成功提示
            wx.showToast({
              title: '登录成功',
              icon: 'success',
              duration: 1500
            })
            
            resolve(data)
          })
          .catch((err) => {
            console.error('[Login] ❌ 后端登录失败:', err)
            
            // 触发登录失败事件
            eventEmitter.emit(EVENTS.LOGIN_FAILED, {
              error: err.message || '登录失败',
              timestamp: Date.now()
            })
            
            wx.showModal({
              title: '登录失败',
              content: err.message || '登录失败，请重试',
              showCancel: true,
              confirmText: '重试',
              cancelText: '取消',
              success: (res) => {
                if (res.confirm) {
                  // 用户选择重试
                  wxLogin().then(resolve).catch(reject)
                } else {
                  reject(err)
                }
              }
            })
          })
          
        } else {
          console.error('[Login] ❌ 获取微信code失败:', res.errMsg)
          
          wx.showToast({
            title: '获取微信授权失败',
            icon: 'none',
            duration: 2000
          })
          
          reject(new Error(res.errMsg || '获取code失败'))
        }
      },
      
      fail: (err) => {
        console.error('[Login] ❌ 微信登录接口调用失败:', err)
        
        wx.showToast({
          title: '微信登录失败',
          icon: 'none',
          duration: 2000
        })
        
        reject(err)
      }
    })
  })
}

/**
 * 自动登录
 * - 如果已登录且Token有效，直接返回
 * - 否则调用微信登录
 * @returns {Promise}
 */
function autoLogin() {
  console.log('[Login] 🔐 检查登录状态...')
  
  if (checkLoginStatus()) {
    console.log('[Login] ✅ 已登录，Token有效')
    return Promise.resolve()
  }
  
  console.log('[Login] ⚠️ 未登录或Token已过期，开始自动登录...')
  return wxLogin()
}

/**
 * 检查登录状态
 * @returns {Boolean} true-已登录且有效，false-未登录或已过期
 */
function checkLoginStatus() {
  const token = getToken()
  if (!token) {
    console.log('[Login] 未找到Token')
    return false
  }
  
  const loginTime = wx.getStorageSync('loginTime')
  if (!loginTime) {
    console.log('[Login] 未找到登录时间')
    return false
  }
  
  // 检查Token是否过期
  const now = Date.now()
  const isExpired = (now - loginTime) >= TOKEN_EXPIRE_TIME
  
  if (isExpired) {
    console.log('[Login] Token已过期')
    return false
  }
  
  // 计算剩余有效期
  const remainingDays = Math.floor((TOKEN_EXPIRE_TIME - (now - loginTime)) / (24 * 60 * 60 * 1000))
  console.log(`[Login] Token有效，剩余 ${remainingDays} 天`)
  
  return true
}

/**
 * 检查是否需要刷新Token
 * @returns {Boolean} true-需要刷新，false-不需要
 */
function needRefreshToken() {
  const token = getToken()
  if (!token) {
    return false
  }
  
  const loginTime = wx.getStorageSync('loginTime')
  if (!loginTime) {
    return false
  }
  
  // Token有效期剩余不足1天时需要刷新
  const now = Date.now()
  const remaining = TOKEN_EXPIRE_TIME - (now - loginTime)
  const oneDayInMs = 24 * 60 * 60 * 1000
  
  return remaining < oneDayInMs && remaining > 0
}

/**
 * 保存登录信息
 * @param {Object} data 登录返回的数据 {id, openid, token}
 */
function saveLoginInfo(data) {
  try {
    wx.setStorageSync('token', data.token)
    wx.setStorageSync('userId', data.id)
    wx.setStorageSync('openid', data.openid)
    wx.setStorageSync('loginTime', Date.now())
    
    console.log('[Login] 💾 登录信息已保存到本地存储')
  } catch (err) {
    console.error('[Login] ❌ 保存登录信息失败:', err)
    throw err
  }
}

/**
 * 获取Token
 * @returns {String} Token字符串，不存在返回空字符串
 */
function getToken() {
  return wx.getStorageSync('token') || ''
}

/**
 * 获取用户ID
 * @returns {Number} 用户ID，不存在返回null
 */
function getUserId() {
  return wx.getStorageSync('userId') || null
}

/**
 * 获取OpenID
 * @returns {String} OpenID，不存在返回空字符串
 */
function getOpenId() {
  return wx.getStorageSync('openid') || ''
}

/**
 * 退出登录
 * - 清除本地存储的登录信息
 */
function logout() {
  console.log('[Login] 👋 退出登录，清除本地数据...')
  
  try {
    wx.removeStorageSync('token')
    wx.removeStorageSync('userId')
    wx.removeStorageSync('openid')
    wx.removeStorageSync('loginTime')
    wx.removeStorageSync('userInfo')
    
    // 清除用户信息缓存
    userInfoCache = null
    
    // 触发退出登录事件
    eventEmitter.emit(EVENTS.LOGOUT, {
      timestamp: Date.now()
    })
    
    wx.showToast({
      title: '已退出登录',
      icon: 'success',
      duration: 1500
    })
    
    console.log('[Login] ✅ 已清除登录信息')
  } catch (err) {
    console.error('[Login] ❌ 清除登录信息失败:', err)
  }
}

/**
 * 获取登录信息摘要（用于调试）
 * @returns {Object} 登录信息摘要
 */
function getLoginSummary() {
  const token = getToken()
  const userId = getUserId()
  const openid = getOpenId()
  const loginTime = wx.getStorageSync('loginTime')
  const isLoggedIn = checkLoginStatus()
  
  let remainingTime = 0
  if (loginTime) {
    remainingTime = Math.max(0, TOKEN_EXPIRE_TIME - (Date.now() - loginTime))
  }
  
  return {
    isLoggedIn,
    hasToken: !!token,
    userId,
    openid: openid ? openid.substring(0, 10) + '...' : '',
    loginTime: loginTime ? new Date(loginTime).toLocaleString() : null,
    remainingDays: Math.floor(remainingTime / (24 * 60 * 60 * 1000)),
    remainingHours: Math.floor(remainingTime / (60 * 60 * 1000))
  }
}

/**
 * 获取用户信息（带缓存）
 * @param {Boolean} forceRefresh 是否强制刷新
 * @returns {Promise<Object>} 用户信息
 */
function getUserInfo(forceRefresh = false) {
  return new Promise((resolve, reject) => {
    // 如果有缓存且不强制刷新，直接返回缓存
    if (userInfoCache && !forceRefresh) {
      console.log('[Login] 📦 使用缓存的用户信息')
      resolve(userInfoCache)
      return
    }
    
    // 检查登录状态
    if (!checkLoginStatus()) {
      reject(new Error('未登录'))
      return
    }
    
    console.log('[Login] 🔄 从服务器获取用户信息...')
    
    // 从服务器获取用户信息
    request.get('/user/user/info')
      .then((data) => {
        console.log('[Login] ✅ 获取用户信息成功:', data)
        
        // 更新缓存
        userInfoCache = data
        
        // 保存到本地存储
        try {
          wx.setStorageSync('userInfo', data)
        } catch (err) {
          console.warn('[Login] ⚠️ 保存用户信息到本地存储失败:', err)
        }
        
        // 触发用户信息更新事件
        eventEmitter.emit(EVENTS.USER_INFO_UPDATED, data)
        
        resolve(data)
      })
      .catch((err) => {
        console.error('[Login] ❌ 获取用户信息失败:', err)
        
        // 如果有本地存储，使用本地存储
        try {
          const localUserInfo = wx.getStorageSync('userInfo')
          if (localUserInfo) {
            console.log('[Login] 📦 使用本地存储的用户信息')
            userInfoCache = localUserInfo
            resolve(localUserInfo)
            return
          }
        } catch (e) {
          // 忽略错误
        }
        
        reject(err)
      })
  })
}

/**
 * 更新用户信息
 * @param {Object} userInfo 用户信息
 */
function updateUserInfo(userInfo) {
  console.log('[Login] 📝 更新用户信息...')
  
  // 更新缓存
  userInfoCache = userInfo
  
  // 保存到本地存储
  try {
    wx.setStorageSync('userInfo', userInfo)
    console.log('[Login] ✅ 用户信息已更新')
    
    // 触发用户信息更新事件
    eventEmitter.emit(EVENTS.USER_INFO_UPDATED, userInfo)
  } catch (err) {
    console.error('[Login] ❌ 更新用户信息失败:', err)
  }
}

/**
 * 清除用户信息缓存
 */
function clearUserInfoCache() {
  console.log('[Login] 🗑️ 清除用户信息缓存')
  userInfoCache = null
  try {
    wx.removeStorageSync('userInfo')
  } catch (err) {
    console.error('[Login] ❌ 清除用户信息失败:', err)
  }
}

/**
 * 请求微信授权获取用户信息（昵称、头像）
 * @returns {Promise<Object>} 用户信息
 */
function requestUserProfile() {
  return new Promise((resolve, reject) => {
    console.log('[Login] 👤 请求用户信息授权...')
    
    wx.getUserProfile({
      desc: '用于完善用户资料',
      success: (res) => {
        console.log('[Login] ✅ 获取用户信息成功:', {
          nickName: res.userInfo.nickName,
          avatarUrl: res.userInfo.avatarUrl
        })
        
        const userProfile = {
          nickName: res.userInfo.nickName,
          avatarUrl: res.userInfo.avatarUrl,
          gender: res.userInfo.gender,
          country: res.userInfo.country,
          province: res.userInfo.province,
          city: res.userInfo.city
        }
        
        // 保存用户信息到本地
        try {
          wx.setStorageSync('userProfile', userProfile)
          console.log('[Login] 💾 用户信息已保存')
        } catch (err) {
          console.warn('[Login] ⚠️ 保存用户信息失败:', err)
        }
        
        // 更新缓存
        if (userInfoCache) {
          userInfoCache = Object.assign({}, userInfoCache, userProfile)
        } else {
          userInfoCache = userProfile
        }
        
        // 触发用户信息更新事件
        eventEmitter.emit(EVENTS.USER_INFO_UPDATED, userProfile)
        
        // 可选：发送到后端保存
        const userId = getUserId()
        if (userId) {
          request.post('/user/user/updateProfile', {
            nickName: userProfile.nickName,
            avatarUrl: userProfile.avatarUrl,
            gender: userProfile.gender
          })
          .then(() => {
            console.log('[Login] ✅ 用户信息已同步到服务器')
          })
          .catch((err) => {
            console.warn('[Login] ⚠️ 同步用户信息到服务器失败:', err)
          })
        }
        
        resolve(userProfile)
      },
      fail: (err) => {
        console.error('[Login] ❌ 用户拒绝授权或获取失败:', err)
        
        wx.showToast({
          title: '需要授权才能继续',
          icon: 'none',
          duration: 2000
        })
        
        reject(new Error('用户拒绝授权'))
      }
    })
  })
}

/**
 * 获取已保存的用户Profile（昵称、头像等）
 * @returns {Object|null} 用户Profile
 */
function getSavedUserProfile() {
  try {
    return wx.getStorageSync('userProfile') || null
  } catch (err) {
    console.error('[Login] ❌ 获取用户Profile失败:', err)
    return null
  }
}

/**
 * 检查是否已授权用户信息
 * @returns {Boolean} true-已授权，false-未授权
 */
function checkUserProfileAuth() {
  const userProfile = getSavedUserProfile()
  return !!userProfile && !!userProfile.nickName
}

/**
 * 获取微信授权的手机号
 * @param {Object} event 微信button组件返回的事件对象
 * @returns {Promise<String>} 手机号
 */
function getPhoneNumber(event) {
  return new Promise((resolve, reject) => {
    console.log('[Login] 📱 获取手机号授权...')
    
    if (!event || !event.detail) {
      reject(new Error('无效的事件对象'))
      return
    }
    
    // 用户拒绝授权
    if (event.detail.errMsg !== 'getPhoneNumber:ok') {
      console.log('[Login] ⚠️ 用户拒绝授权手机号')
      reject(new Error('用户拒绝授权'))
      return
    }
    
    // 获取code
    const code = event.detail.code
    if (!code) {
      reject(new Error('获取code失败'))
      return
    }
    
    console.log('[Login] ✅ 获取手机号code成功，发送到后端...')
    
    // 发送code到后端解密获取手机号
    request.post('/user/user/getPhoneNumber', { code })
      .then((data) => {
        console.log('[Login] ✅ 获取手机号成功:', data.phoneNumber)
        
        // 更新用户信息
        if (userInfoCache) {
          userInfoCache.phone = data.phoneNumber
          updateUserInfo(userInfoCache)
        }
        
        resolve(data.phoneNumber)
      })
      .catch((err) => {
        console.error('[Login] ❌ 获取手机号失败:', err)
        reject(err)
      })
  })
}

/**
 * 监听登录状态变化
 * @param {Function} callback 回调函数
 */
function onLoginStatusChange(callback) {
  // 监听登录成功事件
  eventEmitter.on(EVENTS.LOGIN_SUCCESS, (data) => {
    callback({ status: 'logged_in', data })
  })
  
  // 监听退出登录事件
  eventEmitter.on(EVENTS.LOGOUT, (data) => {
    callback({ status: 'logged_out', data })
  })
  
  // 监听Token过期事件
  eventEmitter.on(EVENTS.TOKEN_EXPIRED, (data) => {
    callback({ status: 'token_expired', data })
  })
}

/**
 * 取消监听登录状态变化
 */
function offLoginStatusChange() {
  eventEmitter.off(EVENTS.LOGIN_SUCCESS)
  eventEmitter.off(EVENTS.LOGOUT)
  eventEmitter.off(EVENTS.TOKEN_EXPIRED)
}

module.exports = {
  wxLogin,
  autoLogin,
  checkLoginStatus,
  needRefreshToken,
  saveLoginInfo,
  getToken,
  getUserId,
  getOpenId,
  logout,
  getLoginSummary,
  getUserInfo,
  updateUserInfo,
  clearUserInfoCache,
  getPhoneNumber,
  requestUserProfile,
  getSavedUserProfile,
  checkUserProfileAuth,
  onLoginStatusChange,
  offLoginStatusChange,
  // 导出事件管理器和事件常量，方便外部使用
  eventEmitter,
  EVENTS
}

