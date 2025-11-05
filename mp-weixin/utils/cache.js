/**
 * 缓存管理工具类
 * 
 * 功能：
 * - 内存缓存 + 本地存储双层缓存
 * - 自动过期清理
 * - 缓存大小限制
 * - 缓存统计
 * - 缓存预加载
 * - 缓存版本管理
 */

const logger = require('./logger.js')

// 缓存配置
const CACHE_CONFIG = {
  // 缓存版本（升级后自动清除旧缓存）
  VERSION: '1.0.0',
  
  // 最大缓存大小（字节）
  MAX_SIZE: 10 * 1024 * 1024, // 10MB
  
  // 默认过期时间（毫秒）
  DEFAULT_EXPIRE: 30 * 60 * 1000, // 30分钟
  
  // 缓存键前缀
  PREFIX: 'cache_',
  
  // 是否启用持久化
  PERSISTENT: true,
  
  // 是否启用压缩（大数据）
  COMPRESS: false
}

// 内存缓存存储
let memoryCache = {}

// 缓存统计
let cacheStats = {
  hits: 0,        // 命中次数
  misses: 0,      // 未命中次数
  sets: 0,        // 写入次数
  deletes: 0,     // 删除次数
  size: 0,        // 当前大小
  count: 0        // 缓存项数量
}

/**
 * ========================================
 * 核心缓存操作
 * ========================================
 */

/**
 * 设置缓存
 * @param {String} key 缓存键
 * @param {Any} value 缓存值
 * @param {Number} expire 过期时间（毫秒）
 * @param {Boolean} persistent 是否持久化
 * @returns {Boolean}
 */
function set(key, value, expire = CACHE_CONFIG.DEFAULT_EXPIRE, persistent = CACHE_CONFIG.PERSISTENT) {
  try {
    const cacheKey = CACHE_CONFIG.PREFIX + key
    const now = Date.now()
    
    const cacheItem = {
      key: key,
      value: value,
      expire: expire,
      timestamp: now,
      expireTime: now + expire,
      version: CACHE_CONFIG.VERSION,
      size: getDataSize(value)
    }
    
    // 检查缓存大小限制
    if (cacheItem.size > CACHE_CONFIG.MAX_SIZE) {
      console.warn(`[Cache] 缓存项 ${key} 超过大小限制`)
      return false
    }
    
    // 写入内存缓存
    memoryCache[cacheKey] = cacheItem
    
    // 持久化到本地存储
    if (persistent) {
      try {
        wx.setStorageSync(cacheKey, cacheItem)
      } catch (err) {
        console.warn('[Cache] 持久化失败:', err)
      }
    }
    
    // 更新统计
    cacheStats.sets++
    cacheStats.count = Object.keys(memoryCache).length
    updateCacheSize()
    
    console.log(`[Cache] ✅ 设置缓存: ${key}, 大小: ${formatSize(cacheItem.size)}`)
    
    return true
  } catch (err) {
    console.error('[Cache] 设置缓存失败:', err)
    return false
  }
}

/**
 * 获取缓存
 * @param {String} key 缓存键
 * @param {Boolean} checkExpire 是否检查过期
 * @returns {Any|null}
 */
function get(key, checkExpire = true) {
  try {
    const cacheKey = CACHE_CONFIG.PREFIX + key
    const now = Date.now()
    
    // 先从内存获取
    let cacheItem = memoryCache[cacheKey]
    
    // 内存中没有，从本地存储获取
    if (!cacheItem) {
      try {
        cacheItem = wx.getStorageSync(cacheKey)
        
        // 恢复到内存
        if (cacheItem) {
          memoryCache[cacheKey] = cacheItem
        }
      } catch (err) {
        console.warn('[Cache] 从本地存储读取失败:', err)
      }
    }
    
    // 没有找到
    if (!cacheItem) {
      cacheStats.misses++
      return null
    }
    
    // 检查版本
    if (cacheItem.version !== CACHE_CONFIG.VERSION) {
      console.log(`[Cache] 版本不匹配，删除缓存: ${key}`)
      remove(key)
      cacheStats.misses++
      return null
    }
    
    // 检查过期
    if (checkExpire && cacheItem.expireTime < now) {
      console.log(`[Cache] 缓存已过期: ${key}`)
      remove(key)
      cacheStats.misses++
      return null
    }
    
    // 命中
    cacheStats.hits++
    console.log(`[Cache] ✅ 缓存命中: ${key}`)
    
    return cacheItem.value
  } catch (err) {
    console.error('[Cache] 获取缓存失败:', err)
    cacheStats.misses++
    return null
  }
}

/**
 * 删除缓存
 * @param {String} key 缓存键
 * @returns {Boolean}
 */
function remove(key) {
  try {
    const cacheKey = CACHE_CONFIG.PREFIX + key
    
    // 从内存删除
    delete memoryCache[cacheKey]
    
    // 从本地存储删除
    try {
      wx.removeStorageSync(cacheKey)
    } catch (err) {
      console.warn('[Cache] 从本地存储删除失败:', err)
    }
    
    // 更新统计
    cacheStats.deletes++
    cacheStats.count = Object.keys(memoryCache).length
    updateCacheSize()
    
    console.log(`[Cache] 🗑️ 删除缓存: ${key}`)
    
    return true
  } catch (err) {
    console.error('[Cache] 删除缓存失败:', err)
    return false
  }
}

/**
 * 检查缓存是否存在
 * @param {String} key 缓存键
 * @returns {Boolean}
 */
function has(key) {
  const value = get(key, true)
  return value !== null
}

/**
 * 清空所有缓存
 * @param {Boolean} clearPersistent 是否清空持久化缓存
 * @returns {Boolean}
 */
function clear(clearPersistent = true) {
  try {
    console.log('[Cache] 🧹 清空所有缓存')
    
    // 清空内存缓存
    const keys = Object.keys(memoryCache)
    memoryCache = {}
    
    // 清空本地存储
    if (clearPersistent) {
      keys.forEach(key => {
        try {
          wx.removeStorageSync(key)
        } catch (err) {
          // 忽略错误
        }
      })
    }
    
    // 重置统计
    cacheStats.count = 0
    cacheStats.size = 0
    
    console.log(`[Cache] ✅ 已清空 ${keys.length} 个缓存项`)
    
    return true
  } catch (err) {
    console.error('[Cache] 清空缓存失败:', err)
    return false
  }
}

/**
 * ========================================
 * 高级缓存操作
 * ========================================
 */

/**
 * 批量设置缓存
 * @param {Object} data { key: value, ... }
 * @param {Number} expire 过期时间
 * @returns {Number} 成功数量
 */
function setMany(data, expire = CACHE_CONFIG.DEFAULT_EXPIRE) {
  let successCount = 0
  
  Object.keys(data).forEach(key => {
    if (set(key, data[key], expire)) {
      successCount++
    }
  })
  
  console.log(`[Cache] 批量设置缓存: ${successCount}/${Object.keys(data).length}`)
  
  return successCount
}

/**
 * 批量获取缓存
 * @param {Array} keys 缓存键数组
 * @returns {Object} { key: value, ... }
 */
function getMany(keys) {
  const result = {}
  
  keys.forEach(key => {
    const value = get(key)
    if (value !== null) {
      result[key] = value
    }
  })
  
  return result
}

/**
 * 批量删除缓存
 * @param {Array} keys 缓存键数组
 * @returns {Number} 成功数量
 */
function removeMany(keys) {
  let successCount = 0
  
  keys.forEach(key => {
    if (remove(key)) {
      successCount++
    }
  })
  
  console.log(`[Cache] 批量删除缓存: ${successCount}/${keys.length}`)
  
  return successCount
}

/**
 * 根据前缀删除缓存
 * @param {String} prefix 键前缀
 * @returns {Number} 删除数量
 */
function removeByPrefix(prefix) {
  const keys = Object.keys(memoryCache)
    .filter(key => key.startsWith(CACHE_CONFIG.PREFIX + prefix))
    .map(key => key.replace(CACHE_CONFIG.PREFIX, ''))
  
  return removeMany(keys)
}

/**
 * 更新缓存（只更新已存在的）
 * @param {String} key 缓存键
 * @param {Any} value 新值
 * @returns {Boolean}
 */
function update(key, value) {
  const cacheKey = CACHE_CONFIG.PREFIX + key
  const cacheItem = memoryCache[cacheKey]
  
  if (!cacheItem) {
    console.warn(`[Cache] 缓存不存在，无法更新: ${key}`)
    return false
  }
  
  return set(key, value, cacheItem.expire)
}

/**
 * 获取或设置缓存（如果不存在则设置）
 * @param {String} key 缓存键
 * @param {Function} factory 工厂函数
 * @param {Number} expire 过期时间
 * @returns {Promise<Any>}
 */
async function getOrSet(key, factory, expire = CACHE_CONFIG.DEFAULT_EXPIRE) {
  // 尝试获取缓存
  let value = get(key)
  
  if (value !== null) {
    return value
  }
  
  // 缓存不存在，调用工厂函数
  console.log(`[Cache] 缓存未命中，调用工厂函数: ${key}`)
  
  try {
    value = await factory()
    set(key, value, expire)
    return value
  } catch (err) {
    console.error('[Cache] 工厂函数执行失败:', err)
    throw err
  }
}

/**
 * ========================================
 * 缓存清理
 * ========================================
 */

/**
 * 清理过期缓存
 * @returns {Number} 清理数量
 */
function cleanExpired() {
  console.log('[Cache] 🧹 开始清理过期缓存')
  
  const now = Date.now()
  let cleanCount = 0
  
  Object.keys(memoryCache).forEach(cacheKey => {
    const cacheItem = memoryCache[cacheKey]
    
    if (cacheItem.expireTime < now) {
      const key = cacheKey.replace(CACHE_CONFIG.PREFIX, '')
      remove(key)
      cleanCount++
    }
  })
  
  console.log(`[Cache] ✅ 清理了 ${cleanCount} 个过期缓存`)
  
  return cleanCount
}

/**
 * 按最近最少使用（LRU）清理缓存
 * @param {Number} targetSize 目标大小（字节）
 * @returns {Number} 清理数量
 */
function cleanLRU(targetSize = CACHE_CONFIG.MAX_SIZE * 0.8) {
  console.log('[Cache] 🧹 LRU 清理缓存')
  
  // 按时间戳排序
  const items = Object.keys(memoryCache)
    .map(key => ({
      key: key.replace(CACHE_CONFIG.PREFIX, ''),
      timestamp: memoryCache[key].timestamp,
      size: memoryCache[key].size
    }))
    .sort((a, b) => a.timestamp - b.timestamp)
  
  let currentSize = cacheStats.size
  let cleanCount = 0
  
  // 删除最旧的缓存，直到达到目标大小
  for (let item of items) {
    if (currentSize <= targetSize) {
      break
    }
    
    remove(item.key)
    currentSize -= item.size
    cleanCount++
  }
  
  console.log(`[Cache] ✅ LRU 清理了 ${cleanCount} 个缓存项`)
  
  return cleanCount
}

/**
 * 自动清理缓存（过期 + 大小限制）
 * @returns {Object} { expired, lru, total }
 */
function autoClean() {
  console.log('[Cache] 🤖 自动清理缓存')
  
  // 1. 清理过期缓存
  const expiredCount = cleanExpired()
  
  // 2. 如果超过大小限制，执行 LRU 清理
  let lruCount = 0
  if (cacheStats.size > CACHE_CONFIG.MAX_SIZE) {
    lruCount = cleanLRU()
  }
  
  const result = {
    expired: expiredCount,
    lru: lruCount,
    total: expiredCount + lruCount
  }
  
  console.log(`[Cache] ✅ 自动清理完成:`, result)
  
  return result
}

/**
 * ========================================
 * 缓存预加载
 * ========================================
 */

/**
 * 预加载缓存
 * @param {Object} loaders { key: loaderFunction, ... }
 * @param {Number} expire 过期时间
 * @returns {Promise<Object>}
 */
async function preload(loaders, expire = CACHE_CONFIG.DEFAULT_EXPIRE) {
  console.log('[Cache] 🚀 开始预加载缓存')
  
  const results = {}
  const errors = {}
  
  for (let key in loaders) {
    try {
      const value = await loaders[key]()
      set(key, value, expire)
      results[key] = true
      console.log(`[Cache] ✅ 预加载成功: ${key}`)
    } catch (err) {
      errors[key] = err
      console.error(`[Cache] ❌ 预加载失败: ${key}`, err)
    }
  }
  
  return {
    success: Object.keys(results).length,
    failed: Object.keys(errors).length,
    errors: errors
  }
}

/**
 * ========================================
 * 缓存统计和监控
 * ========================================
 */

/**
 * 获取缓存统计
 * @returns {Object}
 */
function getStats() {
  return {
    ...cacheStats,
    hitRate: cacheStats.hits + cacheStats.misses > 0 
      ? (cacheStats.hits / (cacheStats.hits + cacheStats.misses) * 100).toFixed(2) + '%'
      : '0%',
    sizeFormatted: formatSize(cacheStats.size),
    maxSize: formatSize(CACHE_CONFIG.MAX_SIZE),
    usage: (cacheStats.size / CACHE_CONFIG.MAX_SIZE * 100).toFixed(2) + '%'
  }
}

/**
 * 重置统计
 */
function resetStats() {
  cacheStats = {
    hits: 0,
    misses: 0,
    sets: 0,
    deletes: 0,
    size: cacheStats.size,
    count: cacheStats.count
  }
  
  console.log('[Cache] 📊 统计已重置')
}

/**
 * 获取所有缓存键
 * @returns {Array}
 */
function getAllKeys() {
  return Object.keys(memoryCache).map(key => key.replace(CACHE_CONFIG.PREFIX, ''))
}

/**
 * 获取缓存详情
 * @param {String} key 缓存键
 * @returns {Object|null}
 */
function getInfo(key) {
  const cacheKey = CACHE_CONFIG.PREFIX + key
  const cacheItem = memoryCache[cacheKey]
  
  if (!cacheItem) {
    return null
  }
  
  const now = Date.now()
  
  return {
    key: key,
    size: formatSize(cacheItem.size),
    expire: cacheItem.expire,
    timestamp: new Date(cacheItem.timestamp).toLocaleString(),
    expireTime: new Date(cacheItem.expireTime).toLocaleString(),
    remaining: Math.max(0, cacheItem.expireTime - now),
    remainingFormatted: formatTime(Math.max(0, cacheItem.expireTime - now)),
    version: cacheItem.version,
    isExpired: cacheItem.expireTime < now
  }
}

/**
 * ========================================
 * 工具函数
 * ========================================
 */

/**
 * 计算数据大小（字节）
 * @param {Any} data 数据
 * @returns {Number}
 */
function getDataSize(data) {
  try {
    const str = JSON.stringify(data)
    return new Blob([str]).size
  } catch (err) {
    // 如果无法序列化，返回近似值
    return JSON.stringify(data).length * 2
  }
}

/**
 * 更新缓存总大小
 */
function updateCacheSize() {
  let totalSize = 0
  
  Object.keys(memoryCache).forEach(key => {
    totalSize += memoryCache[key].size || 0
  })
  
  cacheStats.size = totalSize
}

/**
 * 格式化大小
 * @param {Number} bytes 字节数
 * @returns {String}
 */
function formatSize(bytes) {
  if (bytes < 1024) return bytes + ' B'
  if (bytes < 1024 * 1024) return (bytes / 1024).toFixed(2) + ' KB'
  return (bytes / 1024 / 1024).toFixed(2) + ' MB'
}

/**
 * 格式化时间
 * @param {Number} ms 毫秒
 * @returns {String}
 */
function formatTime(ms) {
  if (ms < 1000) return ms + ' 毫秒'
  if (ms < 60000) return (ms / 1000).toFixed(0) + ' 秒'
  if (ms < 3600000) return (ms / 60000).toFixed(0) + ' 分钟'
  return (ms / 3600000).toFixed(1) + ' 小时'
}

/**
 * ========================================
 * 初始化
 * ========================================
 */

/**
 * 初始化缓存系统
 */
function init() {
  console.log('[Cache] 🚀 初始化缓存系统')
  console.log('[Cache] 版本:', CACHE_CONFIG.VERSION)
  console.log('[Cache] 最大大小:', formatSize(CACHE_CONFIG.MAX_SIZE))
  
  // 从本地存储恢复缓存
  try {
    const storageInfo = wx.getStorageInfoSync()
    const cacheKeys = storageInfo.keys.filter(key => key.startsWith(CACHE_CONFIG.PREFIX))
    
    console.log(`[Cache] 从本地存储恢复 ${cacheKeys.length} 个缓存项`)
    
    cacheKeys.forEach(key => {
      try {
        const cacheItem = wx.getStorageSync(key)
        if (cacheItem && cacheItem.version === CACHE_CONFIG.VERSION) {
          memoryCache[key] = cacheItem
        } else {
          // 版本不匹配，删除
          wx.removeStorageSync(key)
        }
      } catch (err) {
        // 忽略错误
      }
    })
    
    // 更新统计
    cacheStats.count = Object.keys(memoryCache).length
    updateCacheSize()
    
    console.log('[Cache] ✅ 缓存系统初始化完成')
    console.log('[Cache] 缓存项数:', cacheStats.count)
    console.log('[Cache] 缓存大小:', formatSize(cacheStats.size))
  } catch (err) {
    console.error('[Cache] 初始化失败:', err)
  }
  
  // 执行自动清理
  autoClean()
}

// 导出所有功能
module.exports = {
  // 核心操作
  set,
  get,
  remove,
  has,
  clear,
  
  // 批量操作
  setMany,
  getMany,
  removeMany,
  removeByPrefix,
  update,
  getOrSet,
  
  // 缓存清理
  cleanExpired,
  cleanLRU,
  autoClean,
  
  // 缓存预加载
  preload,
  
  // 统计和监控
  getStats,
  resetStats,
  getAllKeys,
  getInfo,
  
  // 初始化
  init,
  
  // 配置
  CACHE_CONFIG
}

