/**
 * 商品列表组件
 * 
 * 功能：
 * - 展示商品列表
 * - 支持加减商品数量
 * - 支持选择规格
 * - 支持点击查看详情
 */

const cart = require('../../utils/cart.js')
const { eventEmitter, EVENTS } = require('../../utils/event.js')

Component({
  /**
   * 组件属性
   */
  properties: {
    // 商品列表数据
    productList: {
      type: Array,
      value: [],
      observer: function(newVal) {
        console.log('[ProductList] 商品列表更新, 数量:', newVal.length)
        this.mergeCartData()
      }
    },
    
    // 是否显示加载状态
    loading: {
      type: Boolean,
      value: false
    }
  },

  /**
   * 组件数据
   */
  data: {
    cartData: {} // 购物车数据 { dishId/setmealId: quantity }
  },

  /**
   * 生命周期
   */
  lifetimes: {
    attached() {
      console.log('[ProductList] 组件加载')
      
      // 监听购物车变化
      eventEmitter.on(EVENTS.CART_UPDATED, this.onCartChange.bind(this))
      
      // 初始化购物车数据
      this.loadCartData()
    },
    
    detached() {
      console.log('[ProductList] 组件卸载')
      
      // 取消监听
      eventEmitter.off(EVENTS.CART_UPDATED, this.onCartChange.bind(this))
    }
  },

  /**
   * 组件方法
   */
  methods: {
    /**
     * 加载购物车数据
     */
    loadCartData() {
      console.log('[ProductList] 加载购物车数据')
      
      cart.getCartList()
        .then((cartList) => {
          const cartData = {}
          
          cartList.forEach(item => {
            const key = item.dishId ? `dish_${item.dishId}_${item.dishFlavor || ''}` : `setmeal_${item.setmealId}`
            cartData[key] = item.number
          })
          
          this.setData({ cartData })
          this.mergeCartData()
        })
        .catch((err) => {
          console.error('[ProductList] 加载购物车失败:', err)
        })
    },
    
    /**
     * 合并购物车数据到商品列表
     */
    mergeCartData() {
      const { productList, cartData } = this.data
      
      const mergedList = productList.map(product => {
        const key = product.type === 2 
          ? `setmeal_${product.id}` 
          : `dish_${product.id}_`
        
        // 查找购物车中的数量
        let cartQuantity = 0
        Object.keys(cartData).forEach(cartKey => {
          if (cartKey.startsWith(key)) {
            cartQuantity += cartData[cartKey] || 0
          }
        })
        
        return {
          ...product,
          cartQuantity: cartQuantity
        }
      })
      
      this.setData({
        productList: mergedList
      })
    },
    
    /**
     * 购物车变化监听
     */
    onCartChange() {
      console.log('[ProductList] 购物车已更新，重新加载')
      this.loadCartData()
    },
    
    /**
     * 商品项点击
     */
    handleItemClick(e) {
      const product = e.currentTarget.dataset.product
      console.log('[ProductList] 商品点击:', product.name)
      
      // 触发商品详情事件
      this.triggerEvent('detail', {
        product: product
      })
    },
    
    /**
     * 选择规格
     */
    handleSelectSpec(e) {
      const product = e.currentTarget.dataset.product
      console.log('[ProductList] 选择规格:', product.name)
      
      // 触发选择规格事件
      this.triggerEvent('selectspec', {
        product: product
      })
    },
    
    /**
     * 添加商品
     */
    handleAdd(e) {
      const product = e.currentTarget.dataset.product
      console.log('[ProductList] 添加商品:', product.name)
      
      // 判断是菜品还是套餐
      const params = product.type === 2
        ? { setmealId: product.id, number: 1 }
        : { dishId: product.id, number: 1, dishFlavor: '' }
      
      // 添加到购物车
      cart.addToCart(params)
        .then(() => {
          console.log('[ProductList] ✅ 添加成功')
          
          // 触发添加成功事件
          this.triggerEvent('add', {
            product: product,
            success: true
          })
        })
        .catch((err) => {
          console.error('[ProductList] ❌ 添加失败:', err)
          
          // 触发添加失败事件
          this.triggerEvent('add', {
            product: product,
            success: false,
            error: err
          })
        })
    },
    
    /**
     * 减少商品
     */
    handleSubtract(e) {
      const product = e.currentTarget.dataset.product
      console.log('[ProductList] 减少商品:', product.name)
      
      // 判断是菜品还是套餐
      const params = product.type === 2
        ? { setmealId: product.id }
        : { dishId: product.id, dishFlavor: '' }
      
      // 从购物车删除
      cart.removeFromCart(params)
        .then(() => {
          console.log('[ProductList] ✅ 删除成功')
          
          // 触发删除成功事件
          this.triggerEvent('subtract', {
            product: product,
            success: true
          })
        })
        .catch((err) => {
          console.error('[ProductList] ❌ 删除失败:', err)
          
          // 触发删除失败事件
          this.triggerEvent('subtract', {
            product: product,
            success: false,
            error: err
          })
        })
    }
  }
})

