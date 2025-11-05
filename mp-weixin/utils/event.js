/**
 * 事件管理器
 * 
 * 功能：
 * - 发布订阅模式
 * - 用于登录状态变化等事件的通知
 */

class EventEmitter {
  constructor() {
    this.events = {}
  }

  /**
   * 订阅事件
   * @param {String} eventName 事件名称
   * @param {Function} callback 回调函数
   */
  on(eventName, callback) {
    if (!this.events[eventName]) {
      this.events[eventName] = []
    }
    this.events[eventName].push(callback)
    
    console.log(`[Event] 订阅事件: ${eventName}，当前订阅数: ${this.events[eventName].length}`)
  }

  /**
   * 取消订阅事件
   * @param {String} eventName 事件名称
   * @param {Function} callback 回调函数
   */
  off(eventName, callback) {
    if (!this.events[eventName]) {
      return
    }

    if (callback) {
      // 移除特定回调
      this.events[eventName] = this.events[eventName].filter(cb => cb !== callback)
    } else {
      // 移除所有回调
      delete this.events[eventName]
    }
    
    console.log(`[Event] 取消订阅: ${eventName}`)
  }

  /**
   * 触发事件
   * @param {String} eventName 事件名称
   * @param {Any} data 事件数据
   */
  emit(eventName, data) {
    if (!this.events[eventName]) {
      return
    }

    console.log(`[Event] 触发事件: ${eventName}，订阅数: ${this.events[eventName].length}`)
    
    this.events[eventName].forEach(callback => {
      try {
        callback(data)
      } catch (err) {
        console.error(`[Event Error] 事件回调执行失败: ${eventName}`, err)
      }
    })
  }

  /**
   * 一次性订阅事件
   * @param {String} eventName 事件名称
   * @param {Function} callback 回调函数
   */
  once(eventName, callback) {
    const onceCallback = (data) => {
      callback(data)
      this.off(eventName, onceCallback)
    }
    this.on(eventName, onceCallback)
  }
}

// 创建全局事件管理器实例
const eventEmitter = new EventEmitter()

// 事件名称常量
const EVENTS = {
  // 登录相关事件
  LOGIN_SUCCESS: 'login:success',           // 登录成功
  LOGIN_FAILED: 'login:failed',             // 登录失败
  LOGOUT: 'login:logout',                   // 退出登录
  TOKEN_EXPIRED: 'login:token_expired',     // Token过期
  TOKEN_REFRESHED: 'login:token_refreshed', // Token刷新成功
  
  // 用户信息相关事件
  USER_INFO_UPDATED: 'user:info_updated',   // 用户信息更新
  
  // 网络请求相关事件
  REQUEST_START: 'request:start',           // 请求开始
  REQUEST_SUCCESS: 'request:success',       // 请求成功
  REQUEST_FAILED: 'request:failed',         // 请求失败
}

module.exports = {
  eventEmitter,
  EVENTS
}

