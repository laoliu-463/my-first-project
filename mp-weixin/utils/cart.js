/**
 * 购物车管理工具
 * 
 * 功能：
 * - 添加商品到购物车
 * - 删除购物车商品
 * - 清空购物车
 * - 获取购物车列表
 * - 计算购物车总价
 * - 购物车数量统计
 */

const api = require('./api.js')
const logger = require('./logger.js')
const { eventEmitter } = require('./event.js')

// 购物车事件
const CART_EVENTS = {
  ITEM_ADDED: 'cart:item_added',       // 商品已添加
  ITEM_REMOVED: 'cart:item_removed',   // 商品已删除
  CART_CLEARED: 'cart:cleared',        // 购物车已清空
  CART_UPDATED: 'cart:updated'         // 购物车已更新
}

// 购物车缓存
let cartCache = null

/**
 * 添加商品到购物车
 * @param {Object} item 商品信息
 * @param {Number} item.dishId 菜品ID（添加菜品时必传）
 * @param {Number} item.setmealId 套餐ID（添加套餐时必传）
 * @param {String} item.dishFlavor 口味（可选）
 * @returns {Promise}
 */
function addToCart(item) {
  return new Promise((resolve, reject) => {
    console.log('[Cart] 添加商品到购物车:', item)
    
    // 参数验证
    if (!item.dishId && !item.setmealId) {
      const err = new Error('商品ID不能为空')
      console.error('[Cart] ❌ 参数错误:', err)
      
      wx.showToast({
        title: '商品信息错误',
        icon: 'none'
      })
      
      reject(err)
      return
    }
    
    // 构建请求参数
    const params = {
      dishId: item.dishId || null,
      setmealId: item.setmealId || null,
      dishFlavor: item.dishFlavor || ''
    }
    
    // 埋点：添加购物车开始
    logger.trackCart('add_start', {
      dishId: params.dishId,
      setmealId: params.setmealId,
      timestamp: Date.now()
    })
    
    const startTime = Date.now()
    
    // 调用API
    api.addShoppingCart(params)
      .then((data) => {
        console.log('[Cart] ✅ 添加成功')
        
        // 清除缓存，强制下次重新获取
        cartCache = null
        
        // 触发事件
        eventEmitter.emit(CART_EVENTS.ITEM_ADDED, {
          item: params,
          timestamp: Date.now()
        })
        
        // 埋点：添加成功
        logger.trackCart('add', {
          dishId: params.dishId,
          setmealId: params.setmealId,
          success: true,
          duration: Date.now() - startTime
        })
        
        // 显示成功提示
        wx.showToast({
          title: '已添加到购物车',
          icon: 'success',
          duration: 1500
        })
        
        resolve(data)
      })
      .catch((err) => {
        console.error('[Cart] ❌ 添加失败:', err)
        
        // 埋点：添加失败
        logger.trackCart('add', {
          dishId: params.dishId,
          setmealId: params.setmealId,
          success: false,
          error: err.message
        })
        
        // 错误追踪
        logger.trackError(err, '添加购物车失败')
        
        reject(err)
      })
  })
}

/**
 * 从购物车删除商品（减少数量）
 * @param {Object} item 商品信息
 * @param {Number} item.dishId 菜品ID
 * @param {Number} item.setmealId 套餐ID
 * @param {String} item.dishFlavor 口味
 * @returns {Promise}
 */
function removeFromCart(item) {
  return new Promise((resolve, reject) => {
    console.log('[Cart] 从购物车删除商品:', item)
    
    const params = {
      dishId: item.dishId || null,
      setmealId: item.setmealId || null,
      dishFlavor: item.dishFlavor || ''
    }
    
    // 调用API
    api.subShoppingCart(params)
      .then((data) => {
        console.log('[Cart] ✅ 删除成功')
        
        // 清除缓存
        cartCache = null
        
        // 触发事件
        eventEmitter.emit(CART_EVENTS.ITEM_REMOVED, {
          item: params,
          timestamp: Date.now()
        })
        
        // 埋点
        logger.trackCart('remove', {
          dishId: params.dishId,
          setmealId: params.setmealId,
          success: true
        })
        
        resolve(data)
      })
      .catch((err) => {
        console.error('[Cart] ❌ 删除失败:', err)
        
        logger.trackError(err, '删除购物车商品失败')
        
        reject(err)
      })
  })
}

/**
 * 清空购物车
 * @returns {Promise}
 */
function clearCart() {
  return new Promise((resolve, reject) => {
    console.log('[Cart] 清空购物车')
    
    wx.showModal({
      title: '提示',
      content: '确定要清空购物车吗？',
      confirmText: '清空',
      cancelText: '取消',
      success: (res) => {
        if (res.confirm) {
          // 用户确认清空
          api.cleanShoppingCart()
            .then((data) => {
              console.log('[Cart] ✅ 清空成功')
              
              // 清除缓存
              cartCache = null
              
              // 触发事件
              eventEmitter.emit(CART_EVENTS.CART_CLEARED, {
                timestamp: Date.now()
              })
              
              // 埋点
              logger.trackCart('clear', {
                success: true
              })
              
              wx.showToast({
                title: '已清空购物车',
                icon: 'success'
              })
              
              resolve(data)
            })
            .catch((err) => {
              console.error('[Cart] ❌ 清空失败:', err)
              
              logger.trackError(err, '清空购物车失败')
              
              reject(err)
            })
        } else {
          // 用户取消
          reject(new Error('用户取消操作'))
        }
      }
    })
  })
}

/**
 * 获取购物车列表
 * @param {Boolean} forceRefresh 是否强制刷新
 * @returns {Promise<Array>}
 */
function getCartList(forceRefresh = false) {
  return new Promise((resolve, reject) => {
    console.log('[Cart] 获取购物车列表, 强制刷新:', forceRefresh)
    
    // 如果有缓存且不强制刷新，返回缓存
    if (cartCache && !forceRefresh) {
      console.log('[Cart] 📦 使用缓存的购物车数据')
      resolve(cartCache)
      return
    }
    
    // 从服务器获取
    api.getShoppingCartList()
      .then((data) => {
        console.log('[Cart] ✅ 获取购物车成功，商品数量:', data ? data.length : 0)
        
        // 更新缓存
        cartCache = data || []
        
        // 触发事件
        eventEmitter.emit(CART_EVENTS.CART_UPDATED, {
          list: cartCache,
          count: cartCache.length,
          timestamp: Date.now()
        })
        
        resolve(cartCache)
      })
      .catch((err) => {
        console.error('[Cart] ❌ 获取购物车失败:', err)
        
        // 如果有缓存，降级使用缓存
        if (cartCache) {
          console.log('[Cart] ⚠️ 降级使用缓存数据')
          resolve(cartCache)
        } else {
          reject(err)
        }
      })
  })
}

/**
 * 计算购物车总价
 * @param {Array} cartList 购物车列表（可选，不传则自动获取）
 * @returns {Promise<Object>}
 */
function calculateTotal(cartList = null) {
  return new Promise((resolve, reject) => {
    // 如果传入了购物车列表，直接计算
    if (cartList) {
      const result = doCalculate(cartList)
      resolve(result)
      return
    }
    
    // 否则先获取购物车列表
    getCartList()
      .then((list) => {
        const result = doCalculate(list)
        resolve(result)
      })
      .catch((err) => {
        reject(err)
      })
  })
}

/**
 * 执行计算
 * @param {Array} list 购物车列表
 * @returns {Object}
 */
function doCalculate(list) {
  if (!list || list.length === 0) {
    return {
      totalAmount: 0,
      totalCount: 0,
      itemCount: 0
    }
  }
  
  let totalAmount = 0  // 总金额
  let totalCount = 0   // 总数量
  
  list.forEach(item => {
    totalAmount += (item.amount * item.number)
    totalCount += item.number
  })
  
  return {
    totalAmount: totalAmount.toFixed(2),  // 保留两位小数
    totalCount: totalCount,
    itemCount: list.length  // 商品种类数
  }
}

/**
 * 获取购物车商品数量
 * @returns {Promise<Number>}
 */
function getCartCount() {
  return new Promise((resolve, reject) => {
    getCartList()
      .then((list) => {
        const count = list.reduce((sum, item) => sum + item.number, 0)
        resolve(count)
      })
      .catch((err) => {
        reject(err)
      })
  })
}

/**
 * 检查商品是否在购物车中
 * @param {Number} dishId 菜品ID
 * @param {Number} setmealId 套餐ID
 * @param {String} dishFlavor 口味
 * @returns {Promise<Object|null>}
 */
function checkItemInCart(dishId, setmealId, dishFlavor = '') {
  return new Promise((resolve, reject) => {
    getCartList()
      .then((list) => {
        const item = list.find(cartItem => {
          if (dishId) {
            return cartItem.dishId === dishId && 
                   (cartItem.dishFlavor || '') === dishFlavor
          } else if (setmealId) {
            return cartItem.setmealId === setmealId
          }
          return false
        })
        
        resolve(item || null)
      })
      .catch((err) => {
        reject(err)
      })
  })
}

/**
 * 监听购物车变化
 * @param {Function} callback 回调函数
 */
function onCartChange(callback) {
  eventEmitter.on(CART_EVENTS.ITEM_ADDED, callback)
  eventEmitter.on(CART_EVENTS.ITEM_REMOVED, callback)
  eventEmitter.on(CART_EVENTS.CART_CLEARED, callback)
  eventEmitter.on(CART_EVENTS.CART_UPDATED, callback)
}

/**
 * 取消监听购物车变化
 */
function offCartChange() {
  eventEmitter.off(CART_EVENTS.ITEM_ADDED)
  eventEmitter.off(CART_EVENTS.ITEM_REMOVED)
  eventEmitter.off(CART_EVENTS.CART_CLEARED)
  eventEmitter.off(CART_EVENTS.CART_UPDATED)
}

/**
 * 清除购物车缓存
 */
function clearCartCache() {
  console.log('[Cart] 清除购物车缓存')
  cartCache = null
}

module.exports = {
  // 基础操作
  addToCart,
  removeFromCart,
  clearCart,
  getCartList,
  
  // 计算功能
  calculateTotal,
  getCartCount,
  checkItemInCart,
  
  // 事件监听
  onCartChange,
  offCartChange,
  
  // 缓存管理
  clearCartCache,
  
  // 导出事件常量
  CART_EVENTS
}

