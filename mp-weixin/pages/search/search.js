/**
 * 商品搜索页面
 */

const productUtil = require('../../utils/product.js')
const logger = require('../../utils/logger.js')

// 搜索历史最大保存数量
const MAX_HISTORY = 10

Page({
  /**
   * 页面数据
   */
  data: {
    keyword: '', // 搜索关键词
    autoFocus: true, // 自动聚焦
    searching: false, // 搜索中
    searched: false, // 已搜索
    searchResults: [], // 搜索结果
    searchHistory: [], // 搜索历史
    hotKeywords: [ // 热门搜索
      '宫保鸡丁',
      '鱼香肉丝',
      '麻婆豆腐',
      '水煮鱼',
      '红烧肉',
      '回锅肉'
    ],
    
    // 商品详情弹窗
    detailVisible: false,
    currentProduct: null
  },

  /**
   * 页面加载
   */
  onLoad(options) {
    console.log('[Search] 页面加载')
    
    // 加载搜索历史
    this.loadSearchHistory()
    
    // 如果有传入关键词，直接搜索
    if (options.keyword) {
      this.setData({
        keyword: options.keyword,
        autoFocus: false
      })
      this.performSearch(options.keyword)
    }
    
    // 埋点
    logger.trackPageView('search_page')
  },

  /**
   * 加载搜索历史
   */
  loadSearchHistory() {
    try {
      const history = wx.getStorageSync('searchHistory') || []
      this.setData({
        searchHistory: history
      })
    } catch (err) {
      console.error('[Search] 加载搜索历史失败:', err)
    }
  },

  /**
   * 保存搜索历史
   */
  saveSearchHistory(keyword) {
    try {
      let history = wx.getStorageSync('searchHistory') || []
      
      // 如果已存在，先移除
      history = history.filter(item => item !== keyword)
      
      // 添加到开头
      history.unshift(keyword)
      
      // 限制最大数量
      if (history.length > MAX_HISTORY) {
        history = history.slice(0, MAX_HISTORY)
      }
      
      wx.setStorageSync('searchHistory', history)
      
      this.setData({
        searchHistory: history
      })
    } catch (err) {
      console.error('[Search] 保存搜索历史失败:', err)
    }
  },

  /**
   * 清除搜索历史
   */
  handleClearHistory() {
    wx.showModal({
      title: '提示',
      content: '确定要清空搜索历史吗？',
      success: (res) => {
        if (res.confirm) {
          wx.removeStorageSync('searchHistory')
          this.setData({
            searchHistory: []
          })
          
          wx.showToast({
            title: '已清空',
            icon: 'success'
          })
        }
      }
    })
  },

  /**
   * 输入框输入
   */
  handleInput(e) {
    this.setData({
      keyword: e.detail.value
    })
  },

  /**
   * 清除输入
   */
  handleClear() {
    this.setData({
      keyword: '',
      searched: false,
      searchResults: []
    })
  },

  /**
   * 搜索按钮点击
   */
  handleSearch() {
    const { keyword } = this.data
    
    if (!keyword || keyword.trim() === '') {
      wx.showToast({
        title: '请输入搜索关键词',
        icon: 'none'
      })
      return
    }
    
    this.performSearch(keyword.trim())
  },

  /**
   * 执行搜索
   */
  performSearch(keyword) {
    console.log('[Search] 搜索:', keyword)
    
    this.setData({
      searching: true,
      searched: false
    })
    
    productUtil.searchProducts(keyword)
      .then((results) => {
        console.log('[Search] 搜索完成, 结果数:', results.length)
        
        this.setData({
          searching: false,
          searched: true,
          searchResults: results
        })
        
        // 保存搜索历史
        this.saveSearchHistory(keyword)
        
        // 埋点
        logger.trackEvent('search_completed', {
          keyword: keyword,
          resultCount: results.length
        })
      })
      .catch((err) => {
        console.error('[Search] 搜索失败:', err)
        
        this.setData({
          searching: false,
          searched: true,
          searchResults: []
        })
        
        wx.showToast({
          title: '搜索失败',
          icon: 'none'
        })
      })
  },

  /**
   * 历史记录点击
   */
  handleHistoryClick(e) {
    const keyword = e.currentTarget.dataset.keyword
    
    this.setData({
      keyword: keyword
    })
    
    this.performSearch(keyword)
  },

  /**
   * 热门搜索点击
   */
  handleHotClick(e) {
    const keyword = e.currentTarget.dataset.keyword
    
    this.setData({
      keyword: keyword
    })
    
    this.performSearch(keyword)
  },

  /**
   * 商品详情
   */
  handleProductDetail(e) {
    const { product } = e.detail
    
    this.setData({
      currentProduct: product,
      detailVisible: true
    })
  },

  /**
   * 选择规格
   */
  handleSelectSpec(e) {
    const { product } = e.detail
    
    this.setData({
      currentProduct: product,
      detailVisible: true
    })
  },

  /**
   * 商品添加成功
   */
  handleProductAdd(e) {
    console.log('[Search] 商品添加:', e.detail)
  },

  /**
   * 商品删除成功
   */
  handleProductSubtract(e) {
    console.log('[Search] 商品删除:', e.detail)
  },

  /**
   * 关闭商品详情
   */
  handleDetailClose() {
    this.setData({
      detailVisible: false,
      currentProduct: null
    })
  },

  /**
   * 详情页添加成功
   */
  handleDetailAdd(e) {
    console.log('[Search] 详情页添加:', e.detail)
  },

  /**
   * 详情页删除成功
   */
  handleDetailSubtract(e) {
    console.log('[Search] 详情页删除:', e.detail)
  }
})

