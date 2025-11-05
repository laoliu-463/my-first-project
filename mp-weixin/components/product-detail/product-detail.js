/**
 * 商品详情弹窗组件
 * 
 * 功能：
 * - 展示商品详情
 * - 选择规格（菜品）
 * - 查看套餐包含的菜品
 * - 加入购物车
 */

const cart = require('../../utils/cart.js')
const productUtil = require('../../utils/product.js')

Component({
  /**
   * 组件属性
   */
  properties: {
    // 是否显示
    visible: {
      type: Boolean,
      value: false
    },
    
    // 商品数据
    product: {
      type: Object,
      value: {},
      observer: function(newVal) {
        if (newVal && newVal.id) {
          console.log('[ProductDetail] 商品数据更新:', newVal.name)
          this.loadProductDetail()
        }
      }
    }
  },

  /**
   * 组件数据
   */
  data: {
    selectedFlavors: {}, // 已选择的规格 { 规格名: 选项值 }
    setmealDishes: [], // 套餐包含的菜品
    cartQuantity: 0 // 购物车中的数量
  },

  /**
   * 组件方法
   */
  methods: {
    /**
     * 加载商品详情
     */
    loadProductDetail() {
      const { product } = this.data
      
      // 重置状态
      this.setData({
        selectedFlavors: {},
        setmealDishes: [],
        cartQuantity: 0
      })
      
      // 如果是套餐，加载套餐详情
      if (product.type === 2) {
        productUtil.getSetmealDetail(product.id)
          .then((dishes) => {
            console.log('[ProductDetail] 套餐详情加载成功')
            this.setData({
              setmealDishes: dishes
            })
          })
          .catch((err) => {
            console.error('[ProductDetail] 套餐详情加载失败:', err)
          })
      }
      
      // 查询购物车中的数量
      this.loadCartQuantity()
    },
    
    /**
     * 加载购物车数量
     */
    loadCartQuantity() {
      const { product, selectedFlavors } = this.data
      
      cart.getCartList()
        .then((cartList) => {
          let totalQuantity = 0
          
          cartList.forEach(item => {
            // 菜品匹配
            if (product.type === 1 && item.dishId === product.id) {
              // 如果有选中的规格，需要规格也匹配
              const flavorStr = this.buildFlavorString()
              if (!flavorStr || item.dishFlavor === flavorStr) {
                totalQuantity += item.number
              }
            }
            
            // 套餐匹配
            if (product.type === 2 && item.setmealId === product.id) {
              totalQuantity += item.number
            }
          })
          
          this.setData({
            cartQuantity: totalQuantity
          })
        })
        .catch((err) => {
          console.error('[ProductDetail] 加载购物车数量失败:', err)
        })
    },
    
    /**
     * 规格选择
     */
    handleFlavorSelect(e) {
      const { flavorName, option } = e.currentTarget.dataset
      console.log('[ProductDetail] 选择规格:', flavorName, option)
      
      const { selectedFlavors } = this.data
      
      // 更新选中的规格
      selectedFlavors[flavorName] = option
      
      this.setData({
        selectedFlavors: selectedFlavors
      })
      
      // 重新加载购物车数量
      this.loadCartQuantity()
    },
    
    /**
     * 构建规格字符串
     * @returns {String} 例如: "微辣,不要葱"
     */
    buildFlavorString() {
      const { product, selectedFlavors } = this.data
      
      if (!product.flavors || product.flavors.length === 0) {
        return ''
      }
      
      const flavors = []
      product.flavors.forEach(flavor => {
        if (selectedFlavors[flavor.name]) {
          flavors.push(selectedFlavors[flavor.name])
        }
      })
      
      return flavors.join(',')
    },
    
    /**
     * 检查是否已选择所有必选规格
     * @returns {Boolean}
     */
    checkAllFlavorsSelected() {
      const { product, selectedFlavors } = this.data
      
      if (!product.flavors || product.flavors.length === 0) {
        return true
      }
      
      return product.flavors.every(flavor => {
        return selectedFlavors[flavor.name] !== undefined
      })
    },
    
    /**
     * 添加到购物车
     */
    handleAdd() {
      const { product, selectedFlavors } = this.data
      console.log('[ProductDetail] 添加到购物车')
      
      // 如果是菜品且有规格，检查是否已选择
      if (product.type === 1 && product.flavors && product.flavors.length > 0) {
        if (!this.checkAllFlavorsSelected()) {
          wx.showToast({
            title: '请选择规格',
            icon: 'none',
            duration: 2000
          })
          return
        }
      }
      
      // 构建参数
      const params = product.type === 2
        ? {
            setmealId: product.id,
            number: 1
          }
        : {
            dishId: product.id,
            number: 1,
            dishFlavor: this.buildFlavorString()
          }
      
      // 添加到购物车
      cart.addToCart(params)
        .then(() => {
          console.log('[ProductDetail] ✅ 添加成功')
          
          // 更新购物车数量
          this.loadCartQuantity()
          
          // 触发添加成功事件
          this.triggerEvent('add', {
            product: product,
            params: params,
            success: true
          })
        })
        .catch((err) => {
          console.error('[ProductDetail] ❌ 添加失败:', err)
          
          // 触发添加失败事件
          this.triggerEvent('add', {
            product: product,
            params: params,
            success: false,
            error: err
          })
        })
    },
    
    /**
     * 从购物车减少
     */
    handleSubtract() {
      const { product } = this.data
      console.log('[ProductDetail] 从购物车减少')
      
      // 构建参数
      const params = product.type === 2
        ? {
            setmealId: product.id
          }
        : {
            dishId: product.id,
            dishFlavor: this.buildFlavorString()
          }
      
      // 从购物车删除
      cart.removeFromCart(params)
        .then(() => {
          console.log('[ProductDetail] ✅ 删除成功')
          
          // 更新购物车数量
          this.loadCartQuantity()
          
          // 触发删除成功事件
          this.triggerEvent('subtract', {
            product: product,
            params: params,
            success: true
          })
        })
        .catch((err) => {
          console.error('[ProductDetail] ❌ 删除失败:', err)
          
          // 触发删除失败事件
          this.triggerEvent('subtract', {
            product: product,
            params: params,
            success: false,
            error: err
          })
        })
    },
    
    /**
     * 关闭弹窗
     */
    handleClose() {
      console.log('[ProductDetail] 关闭弹窗')
      
      this.triggerEvent('close')
    },
    
    /**
     * 阻止冒泡
     */
    stopPropagation() {
      // 阻止点击弹窗内容时关闭
    }
  }
})

