/**
 * 购物车列表组件
 */

const cart = require('../../utils/cart.js')
const logger = require('../../utils/logger.js')

Component({
  properties: {
    // 是否自动加载购物车
    autoLoad: {
      type: Boolean,
      value: true
    }
  },

  data: {
    cartList: [],
    totalAmount: '0.00',
    totalCount: 0,
    itemCount: 0
  },

  lifetimes: {
    attached() {
      console.log('[CartList] 组件加载')
      
      if (this.properties.autoLoad) {
        this.loadCartList()
      }
      
      // 监听购物车变化
      this.setupCartListener()
    },

    detached() {
      console.log('[CartList] 组件卸载')
      
      // 取消监听
      cart.offCartChange()
    }
  },

  methods: {
    /**
     * 加载购物车列表
     */
    loadCartList() {
      console.log('[CartList] 加载购物车列表')
      
      wx.showLoading({
        title: '加载中...',
        mask: true
      })
      
      cart.getCartList(true)
        .then((list) => {
          wx.hideLoading()
          
          this.setData({ cartList: list })
          
          // 计算总价
          this.calculateTotal()
        })
        .catch((err) => {
          wx.hideLoading()
          
          console.error('[CartList] 加载失败:', err)
          
          wx.showToast({
            title: '加载失败，请重试',
            icon: 'none'
          })
        })
    },

    /**
     * 设置购物车监听
     */
    setupCartListener() {
      cart.onCartChange(() => {
        console.log('[CartList] 购物车已变化，重新加载')
        this.loadCartList()
      })
    },

    /**
     * 计算总价
     */
    calculateTotal() {
      cart.calculateTotal(this.data.cartList)
        .then((result) => {
          this.setData({
            totalAmount: result.totalAmount,
            totalCount: result.totalCount,
            itemCount: result.itemCount
          })
        })
    },

    /**
     * 增加商品
     */
    handleAdd(e) {
      const item = e.currentTarget.dataset.item
      
      console.log('[CartList] 增加商品:', item)
      
      cart.addToCart({
        dishId: item.dishId,
        setmealId: item.setmealId,
        dishFlavor: item.dishFlavor
      })
      .then(() => {
        // 添加成功会触发 cartChange 事件，自动刷新列表
      })
      .catch((err) => {
        console.error('[CartList] 添加失败:', err)
      })
    },

    /**
     * 减少商品
     */
    handleSub(e) {
      const item = e.currentTarget.dataset.item
      
      console.log('[CartList] 减少商品:', item)
      
      cart.removeFromCart({
        dishId: item.dishId,
        setmealId: item.setmealId,
        dishFlavor: item.dishFlavor
      })
      .then(() => {
        // 删除成功会触发 cartChange 事件，自动刷新列表
      })
      .catch((err) => {
        console.error('[CartList] 删除失败:', err)
      })
    },

    /**
     * 清空购物车
     */
    handleClear() {
      console.log('[CartList] 清空购物车')
      
      cart.clearCart()
        .then(() => {
          // 清空成功会触发 cartChange 事件，自动刷新列表
        })
        .catch((err) => {
          console.error('[CartList] 清空失败:', err)
        })
    },

    /**
     * 去结算
     */
    handleCheckout() {
      console.log('[CartList] 去结算')
      
      if (this.data.cartList.length === 0) {
        wx.showToast({
          title: '购物车是空的',
          icon: 'none'
        })
        return
      }
      
      // 埋点
      logger.trackEvent('点击去结算', {
        itemCount: this.data.itemCount,
        totalCount: this.data.totalCount,
        totalAmount: this.data.totalAmount
      })
      
      // 触发事件，通知父组件
      this.triggerEvent('checkout', {
        cartList: this.data.cartList,
        totalAmount: this.data.totalAmount,
        totalCount: this.data.totalCount
      })
      
      // 或者直接跳转
      // wx.navigateTo({
      //   url: '/pages/order/index'
      // })
    },

    /**
     * 刷新购物车（供外部调用）
     */
    refresh() {
      this.loadCartList()
    }
  }
})

