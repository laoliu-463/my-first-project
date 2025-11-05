/**
 * 缓存预加载工具
 * 
 * 功能：
 * - 应用启动时预加载关键数据
 * - 后台智能预加载
 * - 预加载进度监控
 * - 预加载策略配置
 */

const cache = require('./cache.js')
const productUtil = require('./product.js')
const loginUtil = require('./login.js')
const logger = require('./logger.js')

// 预加载配置
const PRELOAD_CONFIG = {
  // 是否在启动时预加载
  AUTO_PRELOAD_ON_LAUNCH: true,
  
  // 是否在后台预加载
  BACKGROUND_PRELOAD: true,
  
  // 后台预加载间隔（毫秒）
  BACKGROUND_INTERVAL: 5 * 60 * 1000, // 5分钟
  
  // 预加载超时时间
  TIMEOUT: 30 * 1000, // 30秒
  
  // 并发加载数量
  CONCURRENCY: 3
}

// 预加载状态
let preloadStatus = {
  isPreloading: false,
  startTime: null,
  endTime: null,
  progress: 0,
  total: 0,
  completed: 0,
  failed: 0,
  tasks: []
}

/**
 * ========================================
 * 预加载任务定义
 * ========================================
 */

/**
 * 预加载所有商品数据
 */
async function preloadProducts() {
  console.log('[CachePreloader] 预加载商品数据')
  
  try {
    // 1. 加载分类
    const categories = await productUtil.getCategoryList()
    console.log(`[CachePreloader] ✅ 分类预加载完成: ${categories.length} 个`)
    
    // 2. 预加载每个分类的商品（限制并发）
    const batchSize = PRELOAD_CONFIG.CONCURRENCY
    for (let i = 0; i < categories.length; i += batchSize) {
      const batch = categories.slice(i, i + batchSize)
      
      await Promise.all(batch.map(category => 
        productUtil.getProductListByCategoryId(category.id)
          .catch(err => {
            console.warn(`[CachePreloader] 分类 ${category.id} 预加载失败:`, err)
            return []
          })
      ))
      
      // 更新进度
      updateProgress(Math.min(i + batchSize, categories.length), categories.length)
    }
    
    console.log('[CachePreloader] ✅ 商品数据预加载完成')
    return { success: true, count: categories.length }
  } catch (err) {
    console.error('[CachePreloader] ❌ 商品数据预加载失败:', err)
    return { success: false, error: err }
  }
}

/**
 * 预加载用户数据
 */
async function preloadUserData() {
  console.log('[CachePreloader] 预加载用户数据')
  
  try {
    // 检查登录状态
    if (!loginUtil.checkLoginStatus()) {
      console.log('[CachePreloader] ⚠️ 用户未登录，跳过预加载')
      return { success: true, skipped: true }
    }
    
    // 加载用户信息
    await loginUtil.getUserInfo()
    
    console.log('[CachePreloader] ✅ 用户数据预加载完成')
    return { success: true }
  } catch (err) {
    console.error('[CachePreloader] ❌ 用户数据预加载失败:', err)
    return { success: false, error: err }
  }
}

/**
 * 预加载购物车数据
 */
async function preloadCartData() {
  console.log('[CachePreloader] 预加载购物车数据')
  
  try {
    // 检查登录状态
    if (!loginUtil.checkLoginStatus()) {
      console.log('[CachePreloader] ⚠️ 用户未登录，跳过预加载')
      return { success: true, skipped: true }
    }
    
    const cart = require('./cart.js')
    await cart.getCartList()
    
    console.log('[CachePreloader] ✅ 购物车数据预加载完成')
    return { success: true }
  } catch (err) {
    console.error('[CachePreloader] ❌ 购物车数据预加载失败:', err)
    return { success: false, error: err }
  }
}

/**
 * ========================================
 * 预加载执行
 * ========================================
 */

/**
 * 执行预加载
 * @param {Array} tasks 预加载任务列表
 * @returns {Promise<Object>}
 */
async function executePreload(tasks = null) {
  if (preloadStatus.isPreloading) {
    console.log('[CachePreloader] ⚠️ 预加载正在进行中')
    return { success: false, message: '预加载正在进行中' }
  }
  
  // 默认任务列表
  if (!tasks) {
    tasks = [
      { name: 'products', handler: preloadProducts, priority: 1 },
      { name: 'userData', handler: preloadUserData, priority: 2 },
      { name: 'cartData', handler: preloadCartData, priority: 3 }
    ]
  }
  
  // 按优先级排序
  tasks.sort((a, b) => a.priority - b.priority)
  
  // 初始化状态
  preloadStatus = {
    isPreloading: true,
    startTime: Date.now(),
    endTime: null,
    progress: 0,
    total: tasks.length,
    completed: 0,
    failed: 0,
    tasks: tasks.map(t => ({ name: t.name, status: 'pending' }))
  }
  
  console.log('[CachePreloader] 🚀 开始预加载, 任务数:', tasks.length)
  
  const results = {}
  
  // 执行任务
  for (let i = 0; i < tasks.length; i++) {
    const task = tasks[i]
    
    console.log(`[CachePreloader] 执行任务 ${i + 1}/${tasks.length}: ${task.name}`)
    preloadStatus.tasks[i].status = 'loading'
    
    try {
      const result = await Promise.race([
        task.handler(),
        timeout(PRELOAD_CONFIG.TIMEOUT)
      ])
      
      results[task.name] = result
      
      if (result.success) {
        preloadStatus.completed++
        preloadStatus.tasks[i].status = 'completed'
        console.log(`[CachePreloader] ✅ 任务完成: ${task.name}`)
      } else if (result.skipped) {
        preloadStatus.completed++
        preloadStatus.tasks[i].status = 'skipped'
        console.log(`[CachePreloader] ⏭️ 任务跳过: ${task.name}`)
      } else {
        preloadStatus.failed++
        preloadStatus.tasks[i].status = 'failed'
        console.log(`[CachePreloader] ❌ 任务失败: ${task.name}`)
      }
    } catch (err) {
      preloadStatus.failed++
      preloadStatus.tasks[i].status = 'failed'
      results[task.name] = { success: false, error: err }
      console.error(`[CachePreloader] ❌ 任务异常: ${task.name}`, err)
    }
    
    // 更新进度
    updateProgress(i + 1, tasks.length)
  }
  
  // 完成
  preloadStatus.isPreloading = false
  preloadStatus.endTime = Date.now()
  
  const duration = preloadStatus.endTime - preloadStatus.startTime
  
  console.log('[CachePreloader] ✅ 预加载完成')
  console.log('   耗时:', duration, 'ms')
  console.log('   成功:', preloadStatus.completed)
  console.log('   失败:', preloadStatus.failed)
  
  // 埋点
  logger.trackEvent('cache_preload_completed', {
    duration: duration,
    total: preloadStatus.total,
    completed: preloadStatus.completed,
    failed: preloadStatus.failed
  })
  
  return {
    success: true,
    duration: duration,
    results: results,
    stats: {
      total: preloadStatus.total,
      completed: preloadStatus.completed,
      failed: preloadStatus.failed
    }
  }
}

/**
 * 应用启动时预加载
 */
async function preloadOnLaunch() {
  if (!PRELOAD_CONFIG.AUTO_PRELOAD_ON_LAUNCH) {
    console.log('[CachePreloader] 启动预加载已禁用')
    return
  }
  
  console.log('[CachePreloader] 📱 应用启动，开始预加载')
  
  try {
    const result = await executePreload()
    console.log('[CachePreloader] 📱 应用启动预加载完成:', result)
  } catch (err) {
    console.error('[CachePreloader] 📱 应用启动预加载失败:', err)
  }
}

/**
 * 后台预加载
 */
let backgroundTimer = null

function startBackgroundPreload() {
  if (!PRELOAD_CONFIG.BACKGROUND_PRELOAD) {
    console.log('[CachePreloader] 后台预加载已禁用')
    return
  }
  
  console.log('[CachePreloader] 🔄 启动后台预加载')
  
  // 清除现有定时器
  if (backgroundTimer) {
    clearInterval(backgroundTimer)
  }
  
  // 设置定时器
  backgroundTimer = setInterval(() => {
    console.log('[CachePreloader] 🔄 执行后台预加载')
    
    executePreload()
      .then(result => {
        console.log('[CachePreloader] 🔄 后台预加载完成:', result)
      })
      .catch(err => {
        console.error('[CachePreloader] 🔄 后台预加载失败:', err)
      })
  }, PRELOAD_CONFIG.BACKGROUND_INTERVAL)
}

function stopBackgroundPreload() {
  if (backgroundTimer) {
    clearInterval(backgroundTimer)
    backgroundTimer = null
    console.log('[CachePreloader] 🛑 停止后台预加载')
  }
}

/**
 * ========================================
 * 工具函数
 * ========================================
 */

/**
 * 超时Promise
 */
function timeout(ms) {
  return new Promise((_, reject) => {
    setTimeout(() => reject(new Error('预加载超时')), ms)
  })
}

/**
 * 更新进度
 */
function updateProgress(completed, total) {
  preloadStatus.progress = Math.floor((completed / total) * 100)
  console.log(`[CachePreloader] 进度: ${completed}/${total} (${preloadStatus.progress}%)`)
}

/**
 * 获取预加载状态
 */
function getStatus() {
  return {
    ...preloadStatus,
    duration: preloadStatus.endTime 
      ? preloadStatus.endTime - preloadStatus.startTime 
      : Date.now() - (preloadStatus.startTime || Date.now())
  }
}

/**
 * 智能预加载（根据用户行为）
 */
async function smartPreload(options = {}) {
  console.log('[CachePreloader] 🧠 智能预加载')
  
  const tasks = []
  
  // 根据选项决定预加载内容
  if (options.products !== false) {
    tasks.push({ name: 'products', handler: preloadProducts, priority: 1 })
  }
  
  if (options.userData && loginUtil.checkLoginStatus()) {
    tasks.push({ name: 'userData', handler: preloadUserData, priority: 2 })
  }
  
  if (options.cartData && loginUtil.checkLoginStatus()) {
    tasks.push({ name: 'cartData', handler: preloadCartData, priority: 3 })
  }
  
  if (tasks.length === 0) {
    console.log('[CachePreloader] ⚠️ 没有需要预加载的任务')
    return { success: true, message: '没有需要预加载的任务' }
  }
  
  return executePreload(tasks)
}

// 导出所有功能
module.exports = {
  // 预加载执行
  executePreload,
  preloadOnLaunch,
  smartPreload,
  
  // 后台预加载
  startBackgroundPreload,
  stopBackgroundPreload,
  
  // 预加载任务
  preloadProducts,
  preloadUserData,
  preloadCartData,
  
  // 状态查询
  getStatus,
  
  // 配置
  PRELOAD_CONFIG
}

