/**
 * API接口封装
 * 
 * 注意：此文件用于兼容编译后的vendor.js
 * 实际使用建议使用 utils/api.js
 */

// 引入配置
const baseURL = 'http://localhost:8080'

/**
 * 通用请求方法
 */
function request(url, method = 'GET', data = {}) {
  return new Promise((resolve, reject) => {
    // 获取Token
    const token = wx.getStorageSync('token') || ''
    
    // 如果没有token且不是登录接口，先提示登录
    if (!token && !url.includes('/user/user/login')) {
      console.warn('[API] 未登录，跳转登录')
      wx.showModal({
        title: '提示',
        content: '请先登录',
        showCancel: false,
        success: () => {
          wx.reLaunch({
            url: '/pages/login/login'
          })
        }
      })
      reject({ code: 0, msg: '未登录' })
      return
    }
    
    console.log('[API Request]', method, url, data, 'token:', token ? '✓' : '✗')
    
    wx.request({
      url: baseURL + url,
      method: method,
      data: data,
      header: {
        'Content-Type': 'application/json',
        'token': token
      },
      success: (res) => {
        console.log('[API Response]', url, res)
        
        if (res.statusCode === 200) {
          if (res.data && res.data.code === 1) {
            resolve(res)
          } else if (res.data && res.data.code === 0) {
            // 处理业务错误
            const errorMsg = res.data.msg || '请求失败'
            console.error('[API Error]', url, errorMsg)
            wx.showToast({
              title: errorMsg,
              icon: 'none',
              duration: 2000
            })
            reject(res.data)
          } else {
            console.error('[API] 响应格式错误:', res)
            wx.showToast({
              title: '响应格式错误',
              icon: 'none'
            })
            reject(res)
          }
        } else if (res.statusCode === 401) {
          // Token过期，自动重新登录
          console.warn('[API] Token过期(401)，尝试自动登录...')
          
          // 引入登录工具
          const loginUtil = require('../utils/login.js')
          
          // 自动登录
          loginUtil.autoLogin()
            .then(() => {
              console.log('[API] 自动登录成功，重试请求...')
              // 登录成功后重试原请求
              request(url, method, data).then(resolve).catch(reject)
            })
            .catch((err) => {
              console.error('[API] 自动登录失败:', err)
              wx.showToast({
                title: '登录已过期，请重新登录',
                icon: 'none',
                duration: 2000
              })
              reject({ code: 0, msg: '登录已过期' })
            })
        } else {
          console.error('[API] HTTP错误:', res.statusCode, res)
          wx.showToast({
            title: `请求失败(${res.statusCode})`,
            icon: 'none'
          })
          reject(res)
        }
      },
      fail: (err) => {
        console.error('[API Fail]', url, err)
        wx.showModal({
          title: '网络错误',
          content: '无法连接到服务器，请检查：\n1. 后端服务是否启动\n2. 网络是否正常\n3. 域名配置是否正确',
          showCancel: false
        })
        reject(err)
      }
    })
  })
}

/**
 * 用户登录
 */
function userLogin(params) {
  return request('/user/user/login', 'POST', params)
}

/**
 * 获取分类列表
 */
function getCategoryList(params) {
  return request('/user/category/list', 'GET', params)
}

/**
 * 根据分类查询菜品
 */
function dishListByCategoryId(params) {
  return request('/user/dish/list', 'GET', params)
}

/**
 * 文件下载
 */
function commonDownload(params) {
  return request('/admin/common/download', 'GET', params)
}

/**
 * 添加购物车（旧版本，兼容性）
 */
function addShoppingCart(params) {
  return request('/user/shoppingCart/add', 'POST', params)
}

/**
 * 新增购物车（新版本）
 */
function newAddShoppingCartAdd(params) {
  return request('/user/shoppingCart/add', 'POST', params)
}

/**
 * 查询套餐列表
 */
function querySetmeaList(params) {
  return request('/user/setmeal/list', 'GET', params)
}

/**
 * 获取购物车列表
 */
function getShoppingCartList(params) {
  return request('/user/shoppingCart/list', 'GET', params)
}

/**
 * 编辑购物车
 */
function editHoppingCart(params) {
  return request('/user/shoppingCart/update', 'PUT', params)
}

/**
 * 购物车减少商品
 */
function newShoppingCartSub(params) {
  return request('/user/shoppingCart/sub', 'POST', params)
}

/**
 * 删除购物车
 */
function delShoppingCart(params) {
  return request('/user/shoppingCart/clean', 'DELETE', params)
}

/**
 * 查询订单列表
 */
function queryOrderUserPage(params) {
  return request('/user/order/page', 'GET', params)
}

/**
 * 提交订单
 */
function submitOrderSubmit(params) {
  return request('/user/order/submit', 'POST', params)
}

/**
 * 查询地址列表
 */
function queryAddressBookList(params) {
  return request('/user/addressBook/list', 'GET', params)
}

/**
 * 设置默认地址
 */
function putAddressBookDefault(params) {
  return request('/user/addressBook/default', 'PUT', params)
}

/**
 * 新增地址
 */
function addAddressBook(params) {
  return request('/user/addressBook', 'POST', params)
}

/**
 * 编辑地址
 */
function editAddressBook(params) {
  return request('/user/addressBook', 'PUT', params)
}

/**
 * 删除地址
 */
function delAddressBook(params) {
  return request('/user/addressBook', 'DELETE', params)
}

/**
 * 根据ID查询地址
 */
function queryAddressBookById(id) {
  return request('/user/addressBook/' + id, 'GET')
}

/**
 * 再来一单
 */
function oneOrderAgain(id) {
  return request('/user/order/repetition/' + id, 'POST')
}

/**
 * 获取默认地址
 */
function getAddressBookDefault(params) {
  return request('/user/addressBook/default', 'GET', params)
}

/**
 * 根据ID查询套餐菜品
 */
function querySetmealDishById(id) {
  return request('/user/setmeal/dish/' + id, 'GET')
}

/**
 * 查询店铺状态
 */
function getShopStatus(params) {
  return request('/user/shop/status', 'GET', params)
}

/**
 * 获取店铺电话
 */
function getShopPhone(params) {
  return request('/user/shop/phone', 'GET', params)
}

/**
 * 分页查询订单
 */
function getOrderPage(params) {
  return request('/user/order/historyOrders', 'GET', params)
}

/**
 * 查询订单详情
 */
function getOrderDetail(id) {
  return request('/user/order/orderDetail/' + id, 'GET')
}

/**
 * 取消订单
 */
function cancelOrder(id) {
  return request('/user/order/cancel/' + id, 'PUT')
}

/**
 * 催单
 */
function reminderOrder(id) {
  return request('/user/order/reminder/' + id, 'GET')
}

/**
 * 订单支付
 */
function paymentOrder(params) {
  return request('/user/order/payment', 'PUT', params)
}

/**
 * 再来一单
 */
function repetitionOrder(id) {
  return request('/user/order/repetition/' + id, 'POST')
}

// 导出所有方法
module.exports = {
  userLogin,
  getCategoryList,
  dishListByCategoryId,
  commonDownload,
  addShoppingCart,
  newAddShoppingCartAdd,
  querySetmeaList,
  getShoppingCartList,
  editHoppingCart,
  newShoppingCartSub,
  delShoppingCart,
  queryOrderUserPage,
  submitOrderSubmit,
  queryAddressBookList,
  putAddressBookDefault,
  addAddressBook,
  editAddressBook,
  delAddressBook,
  queryAddressBookById,
  oneOrderAgain,
  getAddressBookDefault,
  querySetmealDishById,
  getShopStatus,
  getShopPhone,
  getOrderPage,
  getOrderDetail,
  cancelOrder,
  reminderOrder,
  paymentOrder,
  repetitionOrder
}

