
require('./common/runtime.js')
require('./common/vendor.js')
require('./common/main.js')

// ========== 微信登录功能 ==========
const loginUtil = require('./utils/login.js')

console.log('=================================')
console.log('🚀 苍穹外卖小程序启动')
console.log('=================================')

// 清除旧的Token（解决401问题）
console.log('🔄 清除旧的登录信息...')
wx.removeStorageSync('token')
wx.removeStorageSync('userId')
wx.removeStorageSync('openid')
wx.removeStorageSync('loginTime')

// 强制重新登录
console.log('🔐 开始重新登录...')
loginUtil.wxLogin()
  .then(() => {
    console.log('✅ 登录成功！')
    
    // 打印登录信息摘要
    const summary = loginUtil.getLoginSummary()
    console.log('📊 登录状态:', summary)
  })
  .catch((err) => {
    console.error('❌ 登录失败:', err)
    console.log('提示: 可以继续浏览商品，下单时会要求登录')
  })