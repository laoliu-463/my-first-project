/**
 * API接口封装
 * 
 * 说明：
 * - 统一管理所有接口地址
 * - 提供语义化的接口调用方法
 * - 便于维护和管理
 */

const request = require('./request.js')

/**
 * ========================================
 * 用户相关接口
 * ========================================
 */

/**
 * 用户登录
 * @param {String} code 微信登录code
 * @returns {Promise}
 */
function userLogin(code) {
  return request.post('/user/user/login', { code })
}

/**
 * 获取用户信息
 * @returns {Promise}
 */
function getUserInfo() {
  return request.get('/user/user/info')
}

/**
 * 获取微信授权手机号
 * @param {String} code 微信授权code
 * @returns {Promise}
 */
function getPhoneNumber(code) {
  return request.post('/user/user/getPhoneNumber', { code })
}

/**
 * ========================================
 * 商品分类相关接口
 * ========================================
 */

/**
 * 查询分类列表
 * @param {Number} type 分类类型：1-菜品分类 2-套餐分类
 * @returns {Promise}
 */
function getCategoryList(type) {
  return request.get('/user/category/list', { type })
}

/**
 * ========================================
 * 菜品相关接口
 * ========================================
 */

/**
 * 根据分类id查询菜品
 * @param {Number} categoryId 分类ID
 * @returns {Promise}
 */
function getDishListByCategoryId(categoryId) {
  console.log('[API] 查询菜品列表, 分类ID:', categoryId)
  return request.get('/user/dish/list', { categoryId }, {
    showLoading: false
  })
}

/**
 * 搜索菜品
 * @param {String} name 菜品名称
 * @returns {Promise}
 */
function searchDishes(name) {
  console.log('[API] 搜索菜品:', name)
  return request.get('/user/dish/search', { name }, {
    showLoading: true,
    loadingText: '搜索中...'
  })
}

/**
 * ========================================
 * 套餐相关接口
 * ========================================
 */

/**
 * 根据分类id查询套餐
 * @param {Number} categoryId 分类ID
 * @returns {Promise}
 */
function getSetmealListByCategoryId(categoryId) {
  console.log('[API] 查询套餐列表, 分类ID:', categoryId)
  return request.get('/user/setmeal/list', { categoryId }, {
    showLoading: false
  })
}

/**
 * 根据id查询套餐详情
 * @param {Number} id 套餐ID
 * @returns {Promise}
 */
function getSetmealDetail(id) {
  console.log('[API] 查询套餐详情, ID:', id)
  return request.get(`/user/setmeal/dish/${id}`, {}, {
    showLoading: true,
    loadingText: '加载中...'
  })
}

/**
 * ========================================
 * 购物车相关接口
 * ========================================
 */

/**
 * 添加购物车
 * @param {Object} data {dishId, setmealId, dishFlavor, number}
 * @returns {Promise}
 */
function addShoppingCart(data) {
  console.log('[API] 添加购物车:', data)
  return request.post('/user/shoppingCart/add', data, {
    showLoading: true,
    loadingText: '添加中...'
  })
}

/**
 * 查看购物车
 * @returns {Promise<Array>}
 */
function getShoppingCartList() {
  console.log('[API] 获取购物车列表')
  return request.get('/user/shoppingCart/list', {}, {
    showLoading: false
  })
}

/**
 * 清空购物车
 * @returns {Promise}
 */
function cleanShoppingCart() {
  console.log('[API] 清空购物车')
  return request.del('/user/shoppingCart/clean', {}, {
    showLoading: true,
    loadingText: '清空中...'
  })
}

/**
 * 删除购物车中一个商品（减少数量）
 * @param {Object} data {dishId, setmealId, dishFlavor}
 * @returns {Promise}
 */
function subShoppingCart(data) {
  console.log('[API] 删除购物车商品:', data)
  return request.post('/user/shoppingCart/sub', data, {
    showLoading: false
  })
}

/**
 * ========================================
 * 地址簿相关接口
 * ========================================
 */

/**
 * 查询当前登录用户的所有地址信息
 * @returns {Promise}
 */
function getAddressList() {
  return request.get('/user/addressBook/list')
}

/**
 * 新增地址
 * @param {Object} data 地址信息
 * @returns {Promise}
 */
function addAddress(data) {
  return request.post('/user/addressBook', data)
}

/**
 * 根据id修改地址
 * @param {Object} data 地址信息（包含id）
 * @returns {Promise}
 */
function updateAddress(data) {
  return request.put('/user/addressBook', data)
}

/**
 * 根据id删除地址
 * @param {Number} id 地址ID
 * @returns {Promise}
 */
function deleteAddress(id) {
  return request.delete(`/user/addressBook`, { id })
}

/**
 * 查询默认地址
 * @returns {Promise}
 */
function getDefaultAddress() {
  return request.get('/user/addressBook/default')
}

/**
 * 设置默认地址
 * @param {Number} id 地址ID
 * @returns {Promise}
 */
function setDefaultAddress(id) {
  return request.put(`/user/addressBook/default`, { id })
}

/**
 * 根据id查询地址
 * @param {Number} id 地址ID
 * @returns {Promise}
 */
function getAddressById(id) {
  return request.get(`/user/addressBook/${id}`)
}

/**
 * ========================================
 * 订单相关接口
 * ========================================
 */

/**
 * 用户下单
 * @param {Object} data 订单数据
 * @returns {Promise}
 */
function submitOrder(data) {
  return request.post('/user/order/submit', data)
}

/**
 * 订单支付
 * @param {Object} data {orderNumber}
 * @returns {Promise}
 */
function payOrder(data) {
  return request.put('/user/order/payment', data)
}

/**
 * 查询订单详情
 * @param {Number} id 订单ID
 * @returns {Promise}
 */
function getOrderDetail(id) {
  return request.get(`/user/order/orderDetail/${id}`)
}

/**
 * 查询历史订单
 * @param {Number} page 页码
 * @param {Number} pageSize 每页记录数
 * @param {Number} status 订单状态 1待付款 2待接单 3已接单 4派送中 5已完成 6已取消
 * @returns {Promise}
 */
function getHistoryOrders(page = 1, pageSize = 10, status = null) {
  return request.get('/user/order/historyOrders', { page, pageSize, status })
}

/**
 * 再来一单
 * @param {Number} id 订单ID
 * @returns {Promise}
 */
function repetitionOrder(id) {
  return request.post(`/user/order/repetition/${id}`)
}

/**
 * 取消订单
 * @param {Number} id 订单ID
 * @returns {Promise}
 */
function cancelOrder(id) {
  return request.put(`/user/order/cancel/${id}`)
}

/**
 * 催单
 * @param {Number} id 订单ID
 * @returns {Promise}
 */
function reminderOrder(id) {
  return request.get(`/user/order/reminder/${id}`)
}

/**
 * ========================================
 * 店铺相关接口
 * ========================================
 */

/**
 * 查询店铺营业状态
 * @returns {Promise}
 */
function getShopStatus() {
  return request.get('/user/shop/status')
}

/**
 * ========================================
 * 文件上传接口
 * ========================================
 */

/**
 * 上传文件
 * @param {String} filePath 文件路径
 * @returns {Promise}
 */
function uploadFile(filePath) {
  return request.upload('/admin/common/upload', filePath)
}

// 导出所有API
module.exports = {
  // 用户相关
  userLogin,
  getUserInfo,
  getPhoneNumber,
  
  // 分类相关
  getCategoryList,
  
  // 菜品相关
  getDishListByCategoryId,
  searchDishes,
  
  // 套餐相关
  getSetmealListByCategoryId,
  getSetmealDetail,
  
  // 购物车相关
  addShoppingCart,
  getShoppingCartList,
  cleanShoppingCart,
  subShoppingCart,
  
  // 地址簿相关
  getAddressList,
  addAddress,
  updateAddress,
  deleteAddress,
  getDefaultAddress,
  setDefaultAddress,
  getAddressById,
  
  // 订单相关
  submitOrder,
  payOrder,
  getOrderDetail,
  getHistoryOrders,
  repetitionOrder,
  cancelOrder,
  reminderOrder,
  
  // 店铺相关
  getShopStatus,
  
  // 文件上传
  uploadFile
}

