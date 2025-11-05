/**
 * 日志和埋点工具
 * 
 * 功能：
 * - 统一日志管理
 * - 用户行为埋点
 * - 错误追踪
 * - 性能监控
 */

const config = require('./config.js')

// 日志级别
const LOG_LEVEL = {
  DEBUG: 0,
  INFO: 1,
  WARN: 2,
  ERROR: 3
}

// 当前日志级别（生产环境建议设置为INFO或WARN）
const CURRENT_LEVEL = config.env === 'prod' ? LOG_LEVEL.INFO : LOG_LEVEL.DEBUG

// 日志缓存（用于批量上报）
let logCache = []

// 日志缓存上限
const LOG_CACHE_LIMIT = 50

/**
 * 格式化日志
 * @param {String} level 日志级别
 * @param {String} tag 标签
 * @param {String} message 消息
 * @param {Any} data 附加数据
 * @returns {Object} 格式化的日志对象
 */
function formatLog(level, tag, message, data) {
  return {
    level,
    tag,
    message,
    data,
    timestamp: new Date().toISOString(),
    page: getCurrentPage(),
    userId: wx.getStorageSync('userId') || null
  }
}

/**
 * 获取当前页面路径
 * @returns {String} 页面路径
 */
function getCurrentPage() {
  try {
    const pages = getCurrentPages()
    if (pages.length > 0) {
      const currentPage = pages[pages.length - 1]
      return currentPage.route || ''
    }
  } catch (err) {
    // 忽略错误
  }
  return ''
}

/**
 * 添加日志到缓存
 * @param {Object} log 日志对象
 */
function addToCache(log) {
  logCache.push(log)
  
  // 达到缓存上限时，批量上报
  if (logCache.length >= LOG_CACHE_LIMIT) {
    flushLogs()
  }
}

/**
 * 批量上报日志
 */
function flushLogs() {
  if (logCache.length === 0) {
    return
  }
  
  console.log(`[Logger] 📤 上报 ${logCache.length} 条日志...`)
  
  // TODO: 这里应该调用后端接口上报日志
  // 示例：
  // wx.request({
  //   url: config.baseURL + '/user/log/batch',
  //   method: 'POST',
  //   data: { logs: logCache },
  //   header: { 'token': wx.getStorageSync('token') }
  // })
  
  // 清空缓存
  logCache = []
}

/**
 * 调试日志
 * @param {String} tag 标签
 * @param {String} message 消息
 * @param {Any} data 附加数据
 */
function debug(tag, message, data = null) {
  if (CURRENT_LEVEL > LOG_LEVEL.DEBUG) {
    return
  }
  
  console.log(`[${tag}] ${message}`, data || '')
  
  const log = formatLog('DEBUG', tag, message, data)
  addToCache(log)
}

/**
 * 信息日志
 * @param {String} tag 标签
 * @param {String} message 消息
 * @param {Any} data 附加数据
 */
function info(tag, message, data = null) {
  if (CURRENT_LEVEL > LOG_LEVEL.INFO) {
    return
  }
  
  console.log(`[${tag}] ${message}`, data || '')
  
  const log = formatLog('INFO', tag, message, data)
  addToCache(log)
}

/**
 * 警告日志
 * @param {String} tag 标签
 * @param {String} message 消息
 * @param {Any} data 附加数据
 */
function warn(tag, message, data = null) {
  if (CURRENT_LEVEL > LOG_LEVEL.WARN) {
    return
  }
  
  console.warn(`[${tag}] ${message}`, data || '')
  
  const log = formatLog('WARN', tag, message, data)
  addToCache(log)
}

/**
 * 错误日志
 * @param {String} tag 标签
 * @param {String} message 消息
 * @param {Any} data 附加数据
 */
function error(tag, message, data = null) {
  console.error(`[${tag}] ${message}`, data || '')
  
  const log = formatLog('ERROR', tag, message, data)
  addToCache(log)
  
  // 错误日志立即上报
  flushLogs()
}

/**
 * 埋点 - 页面访问
 * @param {String} pageName 页面名称
 * @param {Object} params 页面参数
 */
function trackPageView(pageName, params = {}) {
  info('Track', `页面访问: ${pageName}`, params)
  
  // TODO: 调用埋点接口
  // 可以集成第三方统计SDK，如微信统计、友盟等
}

/**
 * 埋点 - 用户行为
 * @param {String} eventName 事件名称
 * @param {Object} eventData 事件数据
 */
function trackEvent(eventName, eventData = {}) {
  info('Track', `用户行为: ${eventName}`, eventData)
  
  // TODO: 调用埋点接口
}

/**
 * 埋点 - 登录事件
 * @param {Boolean} success 是否成功
 * @param {String} method 登录方式
 * @param {Object} extra 额外信息
 */
function trackLogin(success, method = 'wechat', extra = {}) {
  const eventData = {
    success,
    method,
    timestamp: Date.now(),
    ...extra
  }
  
  trackEvent('login', eventData)
}

/**
 * 埋点 - 登出事件
 */
function trackLogout() {
  trackEvent('logout', {
    timestamp: Date.now()
  })
}

/**
 * 埋点 - 购物车操作
 * @param {String} action 操作类型：add/remove/clear
 * @param {Object} itemData 商品数据
 */
function trackCart(action, itemData = {}) {
  trackEvent(`cart_${action}`, {
    action,
    timestamp: Date.now(),
    ...itemData
  })
}

/**
 * 埋点 - 订单操作
 * @param {String} action 操作类型：submit/pay/cancel
 * @param {Object} orderData 订单数据
 */
function trackOrder(action, orderData = {}) {
  trackEvent(`order_${action}`, {
    action,
    timestamp: Date.now(),
    ...orderData
  })
}

/**
 * 性能监控 - 记录接口耗时
 * @param {String} api 接口路径
 * @param {Number} duration 耗时（毫秒）
 * @param {Boolean} success 是否成功
 */
function trackApiPerformance(api, duration, success) {
  debug('Performance', `API耗时: ${api}`, {
    duration,
    success,
    timestamp: Date.now()
  })
  
  // 超过3秒的接口记录警告
  if (duration > 3000) {
    warn('Performance', `API响应过慢: ${api}`, { duration })
  }
}

/**
 * 错误追踪
 * @param {Error} err 错误对象
 * @param {String} context 错误上下文
 */
function trackError(err, context = '') {
  const errorData = {
    message: err.message || '未知错误',
    stack: err.stack || '',
    context,
    page: getCurrentPage(),
    timestamp: Date.now()
  }
  
  error('Error', `错误追踪: ${context}`, errorData)
  
  // TODO: 可以集成错误监控平台，如Sentry
}

/**
 * 小程序启动日志
 * @param {Object} options 启动参数
 */
function trackAppLaunch(options) {
  info('App', '小程序启动', {
    scene: options.scene || '',
    query: options.query || {},
    referrerInfo: options.referrerInfo || {},
    timestamp: Date.now()
  })
}

/**
 * 小程序显示日志
 */
function trackAppShow() {
  info('App', '小程序前台显示', {
    timestamp: Date.now()
  })
}

/**
 * 小程序隐藏日志
 */
function trackAppHide() {
  info('App', '小程序后台隐藏', {
    timestamp: Date.now()
  })
  
  // 小程序进入后台时，上报所有日志
  flushLogs()
}

module.exports = {
  // 基础日志
  debug,
  info,
  warn,
  error,
  
  // 埋点
  trackPageView,
  trackEvent,
  trackLogin,
  trackLogout,
  trackCart,
  trackOrder,
  
  // 性能监控
  trackApiPerformance,
  
  // 错误追踪
  trackError,
  
  // 应用生命周期
  trackAppLaunch,
  trackAppShow,
  trackAppHide,
  
  // 批量上报
  flushLogs
}

