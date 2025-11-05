/**
 * 商品浏览工具类
 * 
 * 功能：
 * - 商品列表管理
 * - 分类筛选
 * - 商品搜索
 * - 商品详情
 * - 智能缓存
 * - 事件通知
 */

const api = require('./api.js')
const logger = require('./logger.js')
const cache = require('./cache.js')
const { eventEmitter, EVENTS } = require('./event.js')

// 商品事件定义
const PRODUCT_EVENTS = {
  CATEGORY_LOADED: 'categoryLoaded',
  PRODUCT_LIST_LOADED: 'productListLoaded',
  PRODUCT_DETAIL_LOADED: 'productDetailLoaded',
  SEARCH_COMPLETED: 'searchCompleted'
}

// 缓存配置
const CACHE_CONFIG = {
  CATEGORY_EXPIRE_TIME: 30 * 60 * 1000, // 分类缓存30分钟
  PRODUCT_LIST_EXPIRE_TIME: 10 * 60 * 1000, // 商品列表缓存10分钟
  PRODUCT_DETAIL_EXPIRE_TIME: 5 * 60 * 1000 // 商品详情缓存5分钟
}

/**
 * ========================================
 * 分类管理
 * ========================================
 */

/**
 * 获取商品分类列表
 * @param {Boolean} forceRefresh 是否强制刷新
 * @returns {Promise<Array>}
 */
function getCategoryList(forceRefresh = false) {
  return new Promise((resolve, reject) => {
    console.log('[Product] 获取分类列表, 强制刷新:', forceRefresh)
    
    const cacheKey = 'category_list'
    
    // 检查缓存（使用新的缓存系统）
    if (!forceRefresh) {
      const cachedData = cache.get(cacheKey)
      if (cachedData) {
        console.log('[Product] ✅ 使用缓存的分类数据')
        resolve(cachedData)
        return
      }
    }
    
    // 触发加载事件
    eventEmitter.emit(PRODUCT_EVENTS.CATEGORY_LOADED, {
      loading: true,
      timestamp: Date.now()
    })
    
    const startTime = Date.now()
    
    // 从服务器获取
    api.getCategoryList()
      .then((data) => {
        console.log('[Product] ✅ 分类列表加载成功')
        
        // 保存到缓存
        cache.set(cacheKey, data, CACHE_CONFIG.CATEGORY_EXPIRE_TIME)
        
        // 触发完成事件
        eventEmitter.emit(PRODUCT_EVENTS.CATEGORY_LOADED, {
          loading: false,
          data: data,
          timestamp: Date.now()
        })
        
        // 埋点
        logger.trackEvent('category_loaded', {
          count: data.length,
          duration: Date.now() - startTime
        })
        
        resolve(data)
      })
      .catch((err) => {
        console.error('[Product] ❌ 分类列表加载失败:', err)
        
        // 触发错误事件
        eventEmitter.emit(PRODUCT_EVENTS.CATEGORY_LOADED, {
          loading: false,
          error: err,
          timestamp: Date.now()
        })
        
        // 错误追踪
        logger.trackError(err, '加载分类列表失败')
        
        reject(err)
      })
  })
}

/**
 * 清除分类缓存
 */
function clearCategoryCache() {
  console.log('[Product] 清除分类缓存')
  cache.remove('category_list')
}

/**
 * ========================================
 * 商品列表管理
 * ========================================
 */

/**
 * 根据分类ID获取商品列表
 * @param {Number} categoryId 分类ID
 * @param {Boolean} forceRefresh 是否强制刷新
 * @returns {Promise<Array>}
 */
function getProductListByCategoryId(categoryId, forceRefresh = false) {
  return new Promise((resolve, reject) => {
    if (!categoryId) {
      reject(new Error('categoryId 不能为空'))
      return
    }
    
    console.log('[Product] 获取商品列表, 分类ID:', categoryId, '强制刷新:', forceRefresh)
    
    const cacheKey = `product_list_${categoryId}`
    
    // 使用 getOrSet 简化缓存逻辑
    if (!forceRefresh) {
      const cachedData = cache.get(cacheKey)
      if (cachedData) {
        console.log('[Product] ✅ 使用缓存的商品列表')
        resolve(cachedData)
        return
      }
    }
    
    // 触发加载事件
    eventEmitter.emit(PRODUCT_EVENTS.PRODUCT_LIST_LOADED, {
      loading: true,
      categoryId: categoryId,
      timestamp: Date.now()
    })
    
    const startTime = Date.now()
    
    // 从服务器获取
    api.getDishListByCategoryId(categoryId)
      .then((data) => {
        console.log('[Product] ✅ 商品列表加载成功, 数量:', data.length)
        
        // 保存到缓存
        cache.set(cacheKey, data, CACHE_CONFIG.PRODUCT_LIST_EXPIRE_TIME)
        
        // 触发完成事件
        eventEmitter.emit(PRODUCT_EVENTS.PRODUCT_LIST_LOADED, {
          loading: false,
          categoryId: categoryId,
          data: data,
          timestamp: Date.now()
        })
        
        // 埋点
        logger.trackEvent('product_list_loaded', {
          categoryId: categoryId,
          count: data.length,
          duration: Date.now() - startTime
        })
        
        resolve(data)
      })
      .catch((err) => {
        console.error('[Product] ❌ 商品列表加载失败:', err)
        
        // 触发错误事件
        eventEmitter.emit(PRODUCT_EVENTS.PRODUCT_LIST_LOADED, {
          loading: false,
          categoryId: categoryId,
          error: err,
          timestamp: Date.now()
        })
        
        // 错误追踪
        logger.trackError(err, '加载商品列表失败')
        
        reject(err)
      })
  })
}

/**
 * 获取套餐列表
 * @param {Number} categoryId 分类ID
 * @param {Boolean} forceRefresh 是否强制刷新
 * @returns {Promise<Array>}
 */
function getSetmealListByCategoryId(categoryId, forceRefresh = false) {
  return new Promise((resolve, reject) => {
    if (!categoryId) {
      reject(new Error('categoryId 不能为空'))
      return
    }
    
    console.log('[Product] 获取套餐列表, 分类ID:', categoryId, '强制刷新:', forceRefresh)
    
    const cacheKey = `setmeal_list_${categoryId}`
    
    // 检查缓存
    if (!forceRefresh) {
      const cachedData = cache.get(cacheKey)
      if (cachedData) {
        console.log('[Product] ✅ 使用缓存的套餐列表')
        resolve(cachedData)
        return
      }
    }
    
    const startTime = Date.now()
    
    // 从服务器获取
    api.getSetmealListByCategoryId(categoryId)
      .then((data) => {
        console.log('[Product] ✅ 套餐列表加载成功, 数量:', data.length)
        
        // 保存到缓存
        cache.set(cacheKey, data, CACHE_CONFIG.PRODUCT_LIST_EXPIRE_TIME)
        
        // 埋点
        logger.trackEvent('setmeal_list_loaded', {
          categoryId: categoryId,
          count: data.length,
          duration: Date.now() - startTime
        })
        
        resolve(data)
      })
      .catch((err) => {
        console.error('[Product] ❌ 套餐列表加载失败:', err)
        logger.trackError(err, '加载套餐列表失败')
        reject(err)
      })
  })
}

/**
 * 清除商品列表缓存
 * @param {Number} categoryId 分类ID（可选，不传则清除全部）
 */
function clearProductListCache(categoryId = null) {
  if (categoryId) {
    console.log('[Product] 清除分类商品缓存, 分类ID:', categoryId)
    cache.remove(`product_list_${categoryId}`)
    cache.remove(`setmeal_list_${categoryId}`)
  } else {
    console.log('[Product] 清除全部商品列表缓存')
    cache.removeByPrefix('product_list_')
    cache.removeByPrefix('setmeal_list_')
  }
}

/**
 * ========================================
 * 商品详情管理
 * ========================================
 */

/**
 * 获取商品详情
 * @param {Number} productId 商品ID
 * @param {Number} type 商品类型: 1-菜品 2-套餐
 * @param {Boolean} forceRefresh 是否强制刷新
 * @returns {Promise<Object>}
 */
function getProductDetail(productId, type = 1, forceRefresh = false) {
  return new Promise((resolve, reject) => {
    if (!productId) {
      reject(new Error('productId 不能为空'))
      return
    }
    
    console.log('[Product] 获取商品详情, ID:', productId, '类型:', type, '强制刷新:', forceRefresh)
    
    // 检查缓存
    const cacheKey = `${type === 1 ? 'dish' : 'setmeal'}_${productId}`
    if (!forceRefresh && productDetailCache[cacheKey]) {
      const cache = productDetailCache[cacheKey]
      const now = Date.now()
      if (now - cache.timestamp < CACHE_CONFIG.PRODUCT_DETAIL_EXPIRE_TIME) {
        console.log('[Product] ✅ 使用缓存的商品详情')
        resolve(cache.data)
        return
      }
    }
    
    // 触发加载事件
    eventEmitter.emit(PRODUCT_EVENTS.PRODUCT_DETAIL_LOADED, {
      loading: true,
      productId: productId,
      type: type,
      timestamp: Date.now()
    })
    
    const startTime = Date.now()
    
    // 根据类型调用不同的API
    const apiCall = type === 1 
      ? Promise.resolve({ id: productId, type: 1 }) // 菜品详情（假设从列表中获取）
      : api.getSetmealDetail(productId) // 套餐详情
    
    apiCall
      .then((data) => {
        console.log('[Product] ✅ 商品详情加载成功')
        
        // 更新缓存
        productDetailCache[cacheKey] = {
          data: data,
          timestamp: Date.now()
        }
        
        // 触发完成事件
        eventEmitter.emit(PRODUCT_EVENTS.PRODUCT_DETAIL_LOADED, {
          loading: false,
          productId: productId,
          type: type,
          data: data,
          timestamp: Date.now()
        })
        
        // 埋点
        logger.trackEvent('product_detail_viewed', {
          productId: productId,
          type: type,
          duration: Date.now() - startTime
        })
        
        resolve(data)
      })
      .catch((err) => {
        console.error('[Product] ❌ 商品详情加载失败:', err)
        
        // 触发错误事件
        eventEmitter.emit(PRODUCT_EVENTS.PRODUCT_DETAIL_LOADED, {
          loading: false,
          productId: productId,
          type: type,
          error: err,
          timestamp: Date.now()
        })
        
        // 错误追踪
        logger.trackError(err, '加载商品详情失败')
        
        reject(err)
      })
  })
}

/**
 * 获取套餐详情（包含菜品列表）
 * @param {Number} setmealId 套餐ID
 * @param {Boolean} forceRefresh 是否强制刷新
 * @returns {Promise<Object>}
 */
function getSetmealDetail(setmealId, forceRefresh = false) {
  return new Promise((resolve, reject) => {
    if (!setmealId) {
      reject(new Error('setmealId 不能为空'))
      return
    }
    
    console.log('[Product] 获取套餐详情, ID:', setmealId, '强制刷新:', forceRefresh)
    
    const cacheKey = `setmeal_detail_${setmealId}`
    
    // 检查缓存
    if (!forceRefresh) {
      const cachedData = cache.get(cacheKey)
      if (cachedData) {
        console.log('[Product] ✅ 使用缓存的套餐详情')
        resolve(cachedData)
        return
      }
    }
    
    const startTime = Date.now()
    
    // 从服务器获取
    api.getSetmealDetail(setmealId)
      .then((data) => {
        console.log('[Product] ✅ 套餐详情加载成功')
        
        // 保存到缓存
        cache.set(cacheKey, data, CACHE_CONFIG.PRODUCT_DETAIL_EXPIRE_TIME)
        
        // 埋点
        logger.trackEvent('setmeal_detail_viewed', {
          setmealId: setmealId,
          duration: Date.now() - startTime
        })
        
        resolve(data)
      })
      .catch((err) => {
        console.error('[Product] ❌ 套餐详情加载失败:', err)
        logger.trackError(err, '加载套餐详情失败')
        reject(err)
      })
  })
}

/**
 * 清除商品详情缓存
 * @param {Number} productId 商品ID（可选，不传则清除全部）
 * @param {Number} type 商品类型（可选）
 */
function clearProductDetailCache(productId = null, type = null) {
  if (productId && type) {
    const cacheKey = `${type === 1 ? 'dish' : 'setmeal'}_detail_${productId}`
    console.log('[Product] 清除商品详情缓存:', cacheKey)
    cache.remove(cacheKey)
  } else {
    console.log('[Product] 清除全部商品详情缓存')
    cache.removeByPrefix('setmeal_detail_')
    cache.removeByPrefix('dish_detail_')
  }
}

/**
 * ========================================
 * 商品搜索
 * ========================================
 */

/**
 * 搜索商品
 * @param {String} keyword 搜索关键词
 * @returns {Promise<Array>}
 */
function searchProducts(keyword) {
  return new Promise((resolve, reject) => {
    if (!keyword || keyword.trim() === '') {
      reject(new Error('搜索关键词不能为空'))
      return
    }
    
    console.log('[Product] 搜索商品, 关键词:', keyword)
    
    // 触发搜索事件
    eventEmitter.emit(PRODUCT_EVENTS.SEARCH_COMPLETED, {
      loading: true,
      keyword: keyword,
      timestamp: Date.now()
    })
    
    const startTime = Date.now()
    
    // TODO: 调用搜索API（如果后端支持）
    // 这里暂时使用客户端搜索
    getCategoryList()
      .then((categories) => {
        // 获取所有分类的商品
        const promises = categories.map(category => 
          getProductListByCategoryId(category.id).catch(() => [])
        )
        
        return Promise.all(promises)
      })
      .then((allProducts) => {
        // 合并所有商品列表
        const flatProducts = allProducts.flat()
        
        // 客户端过滤
        const results = flatProducts.filter(product => {
          const name = (product.name || '').toLowerCase()
          const description = (product.description || '').toLowerCase()
          const key = keyword.toLowerCase().trim()
          
          return name.includes(key) || description.includes(key)
        })
        
        console.log('[Product] ✅ 搜索完成, 结果数:', results.length)
        
        // 触发完成事件
        eventEmitter.emit(PRODUCT_EVENTS.SEARCH_COMPLETED, {
          loading: false,
          keyword: keyword,
          results: results,
          timestamp: Date.now()
        })
        
        // 埋点
        logger.trackEvent('product_searched', {
          keyword: keyword,
          resultCount: results.length,
          duration: Date.now() - startTime
        })
        
        resolve(results)
      })
      .catch((err) => {
        console.error('[Product] ❌ 搜索失败:', err)
        
        // 触发错误事件
        eventEmitter.emit(PRODUCT_EVENTS.SEARCH_COMPLETED, {
          loading: false,
          keyword: keyword,
          error: err,
          timestamp: Date.now()
        })
        
        // 错误追踪
        logger.trackError(err, '搜索商品失败')
        
        reject(err)
      })
  })
}

/**
 * ========================================
 * 事件监听
 * ========================================
 */

/**
 * 监听分类加载事件
 * @param {Function} callback 回调函数
 */
function onCategoryLoad(callback) {
  eventEmitter.on(PRODUCT_EVENTS.CATEGORY_LOADED, callback)
}

/**
 * 监听商品列表加载事件
 * @param {Function} callback 回调函数
 */
function onProductListLoad(callback) {
  eventEmitter.on(PRODUCT_EVENTS.PRODUCT_LIST_LOADED, callback)
}

/**
 * 监听商品详情加载事件
 * @param {Function} callback 回调函数
 */
function onProductDetailLoad(callback) {
  eventEmitter.on(PRODUCT_EVENTS.PRODUCT_DETAIL_LOADED, callback)
}

/**
 * 监听搜索完成事件
 * @param {Function} callback 回调函数
 */
function onSearchComplete(callback) {
  eventEmitter.on(PRODUCT_EVENTS.SEARCH_COMPLETED, callback)
}

/**
 * 取消事件监听
 * @param {String} event 事件名称
 * @param {Function} callback 回调函数（可选）
 */
function offProductEvent(event, callback = null) {
  eventEmitter.off(event, callback)
}

/**
 * ========================================
 * 工具函数
 * ========================================
 */

/**
 * 清除所有缓存
 */
function clearAllCache() {
  console.log('[Product] 清除所有缓存')
  cache.removeByPrefix('category_')
  cache.removeByPrefix('product_')
  cache.removeByPrefix('setmeal_')
}

/**
 * 获取缓存统计
 * @returns {Object}
 */
function getCacheStats() {
  return cache.getStats()
}

/**
 * 预加载所有商品数据
 * @returns {Promise<Object>}
 */
async function preloadAll() {
  console.log('[Product] 🚀 开始预加载所有商品数据')
  
  try {
    // 1. 加载分类
    const categories = await getCategoryList()
    console.log(`[Product] ✅ 分类加载完成: ${categories.length} 个`)
    
    // 2. 预加载每个分类的商品
    const loaders = {}
    categories.forEach(category => {
      loaders[`product_list_${category.id}`] = () => api.getDishListByCategoryId(category.id)
    })
    
    const result = await cache.preload(loaders, CACHE_CONFIG.PRODUCT_LIST_EXPIRE_TIME)
    
    console.log(`[Product] ✅ 预加载完成: 成功 ${result.success}, 失败 ${result.failed}`)
    
    return result
  } catch (err) {
    console.error('[Product] ❌ 预加载失败:', err)
    throw err
  }
}

/**
 * 格式化价格
 * @param {Number} price 价格
 * @returns {String}
 */
function formatPrice(price) {
  if (typeof price !== 'number') {
    price = parseFloat(price) || 0
  }
  return price.toFixed(2)
}

/**
 * 检查商品是否有规格
 * @param {Object} product 商品对象
 * @returns {Boolean}
 */
function hasSpecs(product) {
  return product.flavors && Array.isArray(product.flavors) && product.flavors.length > 0
}

/**
 * 获取商品类型文本
 * @param {Number} type 类型: 1-菜品 2-套餐
 * @returns {String}
 */
function getProductTypeText(type) {
  return type === 1 ? '菜品' : '套餐'
}

// 导出所有功能
module.exports = {
  // 分类管理
  getCategoryList,
  clearCategoryCache,
  
  // 商品列表管理
  getProductListByCategoryId,
  getSetmealListByCategoryId,
  clearProductListCache,
  
  // 商品详情管理
  getProductDetail,
  getSetmealDetail,
  clearProductDetailCache,
  
  // 商品搜索
  searchProducts,
  
  // 事件监听
  onCategoryLoad,
  onProductListLoad,
  onProductDetailLoad,
  onSearchComplete,
  offProductEvent,
  
  // 工具函数
  clearAllCache,
  formatPrice,
  hasSpecs,
  getProductTypeText,
  
  // 缓存管理
  getCacheStats,
  preloadAll,
  
  // 事件常量
  PRODUCT_EVENTS
}

