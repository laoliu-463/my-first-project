/**
 * 网络请求封装工具
 * 
 * 功能：
 * - 统一处理请求头（自动添加Token）
 * - 统一处理响应（自动解析数据、处理错误）
 * - 自动处理Token过期（401错误）并重试
 * - 网络异常自动重试
 * - 支持请求并发控制
 */

const config = require('./config.js')

// 请求重试配置
const RETRY_CONFIG = {
  maxRetries: 2,           // 最大重试次数
  retryDelay: 1000,        // 重试延迟（毫秒）
  retryOn401: true,        // 401错误是否重试
  retryOnNetworkError: true // 网络错误是否重试
}

// 是否正在刷新Token
let isRefreshingToken = false
// 等待Token刷新的请求队列
let requestsQueue = []

/**
 * 获取本地存储的Token
 */
function getToken() {
  return wx.getStorageSync('token') || ''
}

/**
 * 添加请求到队列
 * @param {Function} callback 回调函数
 */
function addRequestToQueue(callback) {
  requestsQueue.push(callback)
}

/**
 * 执行队列中的所有请求
 * @param {String} token 新的Token
 */
function executeQueue(token) {
  requestsQueue.forEach(callback => callback(token))
  requestsQueue = []
}

/**
 * 刷新Token（重新登录）
 * @returns {Promise<String>} 新的Token
 */
function refreshToken() {
  return new Promise((resolve, reject) => {
    console.log('[Request] 🔄 开始刷新Token...')
    
    // 避免循环依赖，延迟加载login模块
    const loginUtil = require('./login.js')
    
    loginUtil.wxLogin()
      .then((data) => {
        console.log('[Request] ✅ Token刷新成功')
        resolve(data.token)
      })
      .catch((err) => {
        console.error('[Request] ❌ Token刷新失败:', err)
        reject(err)
      })
  })
}

/**
 * 封装通用请求方法（支持重试）
 * @param {Object} options 请求配置
 * @param {String} options.url 接口路径（相对路径）
 * @param {String} options.method 请求方法 GET/POST/PUT/DELETE
 * @param {Object} options.data 请求数据
 * @param {Boolean} options.showLoading 是否显示加载提示
 * @param {String} options.loadingText 加载提示文字
 * @param {Number} options._retryCount 重试次数（内部使用）
 * @param {Boolean} options._isRetry 是否是重试请求（内部使用）
 * @returns {Promise}
 */
function request(options) {
  return new Promise((resolve, reject) => {
    // 初始化重试计数
    const retryCount = options._retryCount || 0
    const isRetry = options._isRetry || false
    
    // 显示加载提示（重试时不重复显示）
    if (options.showLoading !== false && !isRetry) {
      wx.showLoading({
        title: options.loadingText || '加载中...',
        mask: true
      })
    }

    const token = getToken()
    
    // 检查是否需要登录（排除登录接口本身）
    if (!token && !options.url.includes('/user/user/login') && options.requireAuth !== false) {
      console.warn('[Request] ⚠️ 未登录，URL:', options.url)
      
      if (options.showLoading !== false) {
        wx.hideLoading()
      }
      
      wx.showModal({
        title: '提示',
        content: '请先登录后再访问',
        showCancel: false,
        success: () => {
          // 尝试自动登录
          const loginUtil = require('./login.js')
          loginUtil.autoLogin()
            .then(() => {
              console.log('[Request] ✅ 自动登录成功，重试请求')
              options._isRetry = true
              request(options).then(resolve).catch(reject)
            })
            .catch(() => {
              wx.reLaunch({
                url: '/pages/login/login'
              })
            })
        }
      })
      return
    }
    
    wx.request({
      url: config.baseURL + options.url,
      method: options.method || 'GET',
      data: options.data || {},
      header: {
        'Content-Type': 'application/json',
        'token': token
      },
      timeout: options.timeout || config.timeout,
      
      success: (res) => {
        console.log(`[Request] ${options.method || 'GET'} ${options.url}`, {
          statusCode: res.statusCode,
          data: res.data
        })

        // HTTP状态码处理
        if (res.statusCode === 200) {
          // 业务状态码处理
          if (res.data.code === 1) {
            // 成功
            resolve(res.data.data)
          } else {
            // 业务错误
            const errorMsg = res.data.msg || '请求失败'
            console.error(`[Request Error] 业务错误:`, errorMsg)
            
            if (options.showLoading !== false) {
              wx.hideLoading()
            }
            
            wx.showToast({
              title: errorMsg,
              icon: 'none',
              duration: 2000
            })
            
            reject(new Error(errorMsg))
          }
        } else if (res.statusCode === 401) {
          // Token过期或无效
          console.error(`[Request Error] Token过期（401）`)
          
          if (options.showLoading !== false) {
            wx.hideLoading()
          }
          
          // 如果配置了401重试且未超过重试次数
          if (RETRY_CONFIG.retryOn401 && !isRefreshingToken) {
            console.log('[Request] ⚠️ Token过期，尝试自动刷新并重试...')
            
            isRefreshingToken = true
            
            // 刷新Token
            refreshToken()
              .then((newToken) => {
                isRefreshingToken = false
                
                // 执行队列中等待的请求
                executeQueue(newToken)
                
                // 重试当前请求
                console.log('[Request] 🔄 Token刷新成功，重试请求...')
                options._isRetry = true
                request(options).then(resolve).catch(reject)
              })
              .catch((err) => {
                isRefreshingToken = false
                
                // 刷新失败，清除队列
                requestsQueue = []
                
                wx.showToast({
                  title: '登录已过期，请重新登录',
                  icon: 'none',
                  duration: 2000
                })
                
                // 清除本地Token
                wx.removeStorageSync('token')
                wx.removeStorageSync('userId')
                wx.removeStorageSync('openid')
                wx.removeStorageSync('loginTime')
                
                reject(new Error('Token过期'))
              })
          } else if (isRefreshingToken) {
            // 如果正在刷新Token，将请求加入队列
            console.log('[Request] ⏳ 等待Token刷新...')
            addRequestToQueue((newToken) => {
              options._isRetry = true
              request(options).then(resolve).catch(reject)
            })
          } else {
            // 不重试，直接返回错误
            wx.showToast({
              title: '登录已过期，请重新登录',
              icon: 'none',
              duration: 2000
            })
            
            reject(new Error('Token过期'))
          }
          
        } else {
          // 其他HTTP错误
          const errorMsg = `请求失败(${res.statusCode})`
          console.error(`[Request Error] HTTP错误:`, errorMsg)
          
          if (options.showLoading !== false) {
            wx.hideLoading()
          }
          
          wx.showToast({
            title: errorMsg,
            icon: 'none',
            duration: 2000
          })
          
          reject(new Error(errorMsg))
        }
      },
      
      fail: (err) => {
        console.error(`[Request Error] 网络错误:`, err)
        
        if (options.showLoading !== false) {
          wx.hideLoading()
        }
        
        // 网络错误重试逻辑
        if (RETRY_CONFIG.retryOnNetworkError && retryCount < RETRY_CONFIG.maxRetries) {
          console.log(`[Request] 🔄 网络错误，${RETRY_CONFIG.retryDelay}ms后进行第${retryCount + 1}次重试...`)
          
          setTimeout(() => {
            options._retryCount = retryCount + 1
            options._isRetry = true
            request(options).then(resolve).catch(reject)
          }, RETRY_CONFIG.retryDelay)
          
          return
        }
        
        // 重试次数用完或不重试
        let errorMsg = '网络连接失败'
        if (err.errMsg) {
          if (err.errMsg.includes('timeout')) {
            errorMsg = '请求超时，请重试'
          } else if (err.errMsg.includes('fail')) {
            errorMsg = '网络连接失败，请检查网络'
          }
        }
        
        wx.showToast({
          title: errorMsg,
          icon: 'none',
          duration: 2000
        })
        
        reject(err)
      },
      
      complete: () => {
        // 隐藏加载提示（只在非重试时隐藏）
        if (options.showLoading !== false && !isRetry) {
          wx.hideLoading()
        }
      }
    })
  })
}

/**
 * GET 请求
 * @param {String} url 接口路径
 * @param {Object} data 请求参数
 * @param {Object} options 其他配置
 */
function get(url, data = {}, options = {}) {
  return request({
    url,
    method: 'GET',
    data,
    ...options
  })
}

/**
 * POST 请求
 * @param {String} url 接口路径
 * @param {Object} data 请求数据
 * @param {Object} options 其他配置
 */
function post(url, data = {}, options = {}) {
  return request({
    url,
    method: 'POST',
    data,
    ...options
  })
}

/**
 * PUT 请求
 * @param {String} url 接口路径
 * @param {Object} data 请求数据
 * @param {Object} options 其他配置
 */
function put(url, data = {}, options = {}) {
  return request({
    url,
    method: 'PUT',
    data,
    ...options
  })
}

/**
 * DELETE 请求
 * @param {String} url 接口路径
 * @param {Object} data 请求数据
 * @param {Object} options 其他配置
 */
function del(url, data = {}, options = {}) {
  return request({
    url,
    method: 'DELETE',
    data,
    ...options
  })
}

/**
 * 文件上传
 * @param {String} url 接口路径
 * @param {String} filePath 文件路径
 * @param {String} name 文件对应的key
 * @param {Object} formData 额外的表单数据
 */
function upload(url, filePath, name = 'file', formData = {}) {
  return new Promise((resolve, reject) => {
    wx.showLoading({
      title: '上传中...',
      mask: true
    })

    const token = getToken()
    
    wx.uploadFile({
      url: config.baseURL + url,
      filePath: filePath,
      name: name,
      formData: formData,
      header: {
        'token': token
      },
      
      success: (res) => {
        const data = JSON.parse(res.data)
        if (data.code === 1) {
          resolve(data.data)
        } else {
          wx.showToast({
            title: data.msg || '上传失败',
            icon: 'none'
          })
          reject(new Error(data.msg))
        }
      },
      
      fail: (err) => {
        wx.showToast({
          title: '上传失败',
          icon: 'none'
        })
        reject(err)
      },
      
      complete: () => {
        wx.hideLoading()
      }
    })
  })
}

module.exports = {
  request,
  get,
  post,
  put,
  del,
  upload
}

