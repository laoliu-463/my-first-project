/**
 * 缓存清理工具
 * 
 * 功能：
 * - 自动清理过期缓存
 * - 定时清理任务
 * - 内存压力监控
 * - 清理策略配置
 */

const cache = require('./cache.js')
const logger = require('./logger.js')

// 清理配置
const CLEANER_CONFIG = {
  // 是否启用自动清理
  AUTO_CLEAN: true,
  
  // 自动清理间隔（毫秒）
  AUTO_CLEAN_INTERVAL: 10 * 60 * 1000, // 10分钟
  
  // 内存使用阈值（百分比）
  MEMORY_THRESHOLD: 80,
  
  // LRU清理目标大小（百分比）
  LRU_TARGET_SIZE: 70
}

// 清理统计
let cleanerStats = {
  totalCleans: 0,
  totalCleaned: 0,
  lastCleanTime: null,
  isRunning: false
}

// 定时器
let autoCleanTimer = null

/**
 * ========================================
 * 清理策略
 * ========================================
 */

/**
 * 清理过期缓存
 * @returns {Promise<Object>}
 */
async function cleanExpired() {
  console.log('[CacheCleaner] 🧹 清理过期缓存')
  
  const startTime = Date.now()
  const count = cache.cleanExpired()
  const duration = Date.now() - startTime
  
  const result = {
    type: 'expired',
    count: count,
    duration: duration,
    timestamp: Date.now()
  }
  
  // 更新统计
  cleanerStats.totalCleans++
  cleanerStats.totalCleaned += count
  cleanerStats.lastCleanTime = Date.now()
  
  // 埋点
  logger.trackEvent('cache_clean_expired', result)
  
  console.log(`[CacheCleaner] ✅ 清理完成: ${count} 个, 耗时: ${duration}ms`)
  
  return result
}

/**
 * 基于 LRU 策略清理
 * @param {Number} targetSizePercent 目标大小百分比
 * @returns {Promise<Object>}
 */
async function cleanLRU(targetSizePercent = CLEANER_CONFIG.LRU_TARGET_SIZE) {
  console.log('[CacheCleaner] 🧹 LRU 清理')
  
  const stats = cache.getStats()
  const maxSize = cache.CACHE_CONFIG.MAX_SIZE
  const targetSize = maxSize * (targetSizePercent / 100)
  
  if (stats.size <= targetSize) {
    console.log('[CacheCleaner] ⏭️ 无需清理')
    return {
      type: 'lru',
      count: 0,
      skipped: true
    }
  }
  
  const startTime = Date.now()
  const count = cache.cleanLRU(targetSize)
  const duration = Date.now() - startTime
  
  const result = {
    type: 'lru',
    count: count,
    duration: duration,
    beforeSize: stats.size,
    afterSize: cache.getStats().size,
    timestamp: Date.now()
  }
  
  // 更新统计
  cleanerStats.totalCleans++
  cleanerStats.totalCleaned += count
  cleanerStats.lastCleanTime = Date.now()
  
  // 埋点
  logger.trackEvent('cache_clean_lru', result)
  
  console.log(`[CacheCleaner] ✅ LRU 清理完成: ${count} 个, 耗时: ${duration}ms`)
  
  return result
}

/**
 * 智能清理（自动选择策略）
 * @returns {Promise<Object>}
 */
async function smartClean() {
  console.log('[CacheCleaner] 🧠 智能清理')
  
  if (cleanerStats.isRunning) {
    console.log('[CacheCleaner] ⚠️ 清理正在进行中')
    return { success: false, message: '清理正在进行中' }
  }
  
  cleanerStats.isRunning = true
  
  try {
    const results = []
    
    // 1. 先清理过期缓存
    const expiredResult = await cleanExpired()
    results.push(expiredResult)
    
    // 2. 检查内存使用情况
    const stats = cache.getStats()
    const usagePercent = (stats.size / cache.CACHE_CONFIG.MAX_SIZE) * 100
    
    console.log(`[CacheCleaner] 内存使用: ${usagePercent.toFixed(2)}%`)
    
    // 3. 如果超过阈值，执行 LRU 清理
    if (usagePercent > CLEANER_CONFIG.MEMORY_THRESHOLD) {
      console.log('[CacheCleaner] ⚠️ 内存使用超过阈值，执行 LRU 清理')
      const lruResult = await cleanLRU()
      results.push(lruResult)
    }
    
    cleanerStats.isRunning = false
    
    const totalCleaned = results.reduce((sum, r) => sum + r.count, 0)
    
    console.log(`[CacheCleaner] ✅ 智能清理完成: ${totalCleaned} 个`)
    
    return {
      success: true,
      totalCleaned: totalCleaned,
      results: results,
      timestamp: Date.now()
    }
  } catch (err) {
    cleanerStats.isRunning = false
    console.error('[CacheCleaner] ❌ 智能清理失败:', err)
    return { success: false, error: err }
  }
}

/**
 * ========================================
 * 自动清理
 * ========================================
 */

/**
 * 启动自动清理
 */
function startAutoClean() {
  if (!CLEANER_CONFIG.AUTO_CLEAN) {
    console.log('[CacheCleaner] 自动清理已禁用')
    return
  }
  
  console.log('[CacheCleaner] 🔄 启动自动清理')
  console.log(`   清理间隔: ${CLEANER_CONFIG.AUTO_CLEAN_INTERVAL / 1000}秒`)
  
  // 清除现有定时器
  if (autoCleanTimer) {
    clearInterval(autoCleanTimer)
  }
  
  // 立即执行一次
  smartClean()
  
  // 设置定时器
  autoCleanTimer = setInterval(() => {
    console.log('[CacheCleaner] 🔄 执行定时清理')
    
    smartClean()
      .then(result => {
        console.log('[CacheCleaner] 🔄 定时清理完成:', result)
      })
      .catch(err => {
        console.error('[CacheCleaner] 🔄 定时清理失败:', err)
      })
  }, CLEANER_CONFIG.AUTO_CLEAN_INTERVAL)
  
  console.log('[CacheCleaner] ✅ 自动清理已启动')
}

/**
 * 停止自动清理
 */
function stopAutoClean() {
  if (autoCleanTimer) {
    clearInterval(autoCleanTimer)
    autoCleanTimer = null
    console.log('[CacheCleaner] 🛑 停止自动清理')
  }
}

/**
 * ========================================
 * 清理报告
 * ========================================
 */

/**
 * 获取清理统计
 * @returns {Object}
 */
function getStats() {
  return {
    ...cleanerStats,
    cacheStats: cache.getStats()
  }
}

/**
 * 重置清理统计
 */
function resetStats() {
  cleanerStats = {
    totalCleans: 0,
    totalCleaned: 0,
    lastCleanTime: null,
    isRunning: false
  }
  
  console.log('[CacheCleaner] 📊 统计已重置')
}

/**
 * 生成清理报告
 * @returns {Object}
 */
function generateReport() {
  const cacheStats = cache.getStats()
  
  return {
    // 清理统计
    cleaner: {
      totalCleans: cleanerStats.totalCleans,
      totalCleaned: cleanerStats.totalCleaned,
      lastCleanTime: cleanerStats.lastCleanTime 
        ? new Date(cleanerStats.lastCleanTime).toLocaleString()
        : '从未清理',
      isRunning: cleanerStats.isRunning
    },
    
    // 缓存统计
    cache: {
      count: cacheStats.count,
      size: cacheStats.sizeFormatted,
      maxSize: cacheStats.maxSize,
      usage: cacheStats.usage,
      hitRate: cacheStats.hitRate
    },
    
    // 建议
    recommendations: generateRecommendations(cacheStats)
  }
}

/**
 * 生成清理建议
 * @param {Object} stats 缓存统计
 * @returns {Array}
 */
function generateRecommendations(stats) {
  const recommendations = []
  
  const usagePercent = (stats.size / cache.CACHE_CONFIG.MAX_SIZE) * 100
  
  // 内存使用建议
  if (usagePercent > 90) {
    recommendations.push({
      level: 'critical',
      message: '缓存使用率过高（>90%），建议立即清理',
      action: '执行 LRU 清理或清空部分缓存'
    })
  } else if (usagePercent > 80) {
    recommendations.push({
      level: 'warning',
      message: '缓存使用率较高（>80%），建议清理',
      action: '执行智能清理'
    })
  }
  
  // 命中率建议
  const hitRate = parseFloat(stats.hitRate)
  if (hitRate < 50) {
    recommendations.push({
      level: 'info',
      message: `缓存命中率较低（${stats.hitRate}），可能需要调整缓存策略`,
      action: '增加缓存时间或预加载关键数据'
    })
  }
  
  // 清理频率建议
  if (cleanerStats.totalCleans === 0) {
    recommendations.push({
      level: 'info',
      message: '从未执行过清理，建议定期清理',
      action: '启动自动清理'
    })
  }
  
  return recommendations
}

/**
 * ========================================
 * 特殊清理
 * ========================================
 */

/**
 * 清理指定前缀的缓存
 * @param {String} prefix 缓存键前缀
 * @returns {Promise<Object>}
 */
async function cleanByPrefix(prefix) {
  console.log(`[CacheCleaner] 🧹 清理前缀: ${prefix}`)
  
  const startTime = Date.now()
  const count = cache.removeByPrefix(prefix)
  const duration = Date.now() - startTime
  
  const result = {
    type: 'prefix',
    prefix: prefix,
    count: count,
    duration: duration,
    timestamp: Date.now()
  }
  
  // 更新统计
  cleanerStats.totalCleans++
  cleanerStats.totalCleaned += count
  cleanerStats.lastCleanTime = Date.now()
  
  console.log(`[CacheCleaner] ✅ 清理完成: ${count} 个, 耗时: ${duration}ms`)
  
  return result
}

/**
 * 清空所有缓存
 * @returns {Promise<Object>}
 */
async function cleanAll() {
  console.log('[CacheCleaner] 🧹 清空所有缓存')
  
  const startTime = Date.now()
  const beforeCount = cache.getStats().count
  
  cache.clear()
  
  const duration = Date.now() - startTime
  
  const result = {
    type: 'all',
    count: beforeCount,
    duration: duration,
    timestamp: Date.now()
  }
  
  // 更新统计
  cleanerStats.totalCleans++
  cleanerStats.totalCleaned += beforeCount
  cleanerStats.lastCleanTime = Date.now()
  
  // 埋点
  logger.trackEvent('cache_clean_all', result)
  
  console.log(`[CacheCleaner] ✅ 清空完成: ${beforeCount} 个, 耗时: ${duration}ms`)
  
  return result
}

// 导出所有功能
module.exports = {
  // 清理策略
  cleanExpired,
  cleanLRU,
  smartClean,
  cleanByPrefix,
  cleanAll,
  
  // 自动清理
  startAutoClean,
  stopAutoClean,
  
  // 统计和报告
  getStats,
  resetStats,
  generateReport,
  
  // 配置
  CLEANER_CONFIG
}

