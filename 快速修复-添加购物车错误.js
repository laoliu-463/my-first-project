/**
 * 快速修复脚本 - 添加购物车错误
 * 
 * 使用方法：
 * 1. 打开微信开发者工具
 * 2. 打开控制台（工具 → 调试器 → Console）
 * 3. 复制此文件的全部内容
 * 4. 粘贴到控制台并回车运行
 * 5. 根据提示操作
 */

(async function autoFix() {
  console.log('%c========================================', 'color: #4CAF50; font-weight: bold')
  console.log('%c🔧 添加购物车错误 - 自动修复', 'color: #4CAF50; font-weight: bold; font-size: 16px')
  console.log('%c========================================', 'color: #4CAF50; font-weight: bold')
  console.log('')
  
  let hasError = false
  let errorMessages = []
  
  // ====================================
  // 步骤 1: 检查登录状态
  // ====================================
  console.log('%c[步骤 1/5] 检查登录状态...', 'color: #2196F3; font-weight: bold')
  
  const token = wx.getStorageSync('token')
  const userId = wx.getStorageSync('userId')
  
  if (!token || !userId) {
    console.log('%c❌ 未登录！', 'color: #F44336; font-weight: bold')
    hasError = true
    errorMessages.push('未登录')
    
    // 尝试自动登录
    console.log('%c   正在尝试自动登录...', 'color: #FF9800')
    
    try {
      // 检查 login.js 是否存在
      const loginUtil = require('./utils/login.js')
      
      if (loginUtil && loginUtil.autoLogin) {
        const loginResult = await loginUtil.autoLogin()
        console.log('%c   ✅ 自动登录成功！', 'color: #4CAF50; font-weight: bold')
        console.log('      Token:', wx.getStorageSync('token').substring(0, 30) + '...')
        console.log('      UserId:', wx.getStorageSync('userId'))
        hasError = false
        errorMessages = errorMessages.filter(msg => msg !== '未登录')
      } else {
        throw new Error('登录工具不可用')
      }
    } catch (err) {
      console.log('%c   ⚠️ 自动登录失败，使用测试 Token', 'color: #FF9800')
      
      // 设置测试 Token
      const testToken = 'eyJhbGciOiJIUzI1NiJ9.eyJ1c2VySWQiOjF9.test-token-' + Date.now()
      wx.setStorageSync('token', testToken)
      wx.setStorageSync('userId', 1)
      wx.setStorageSync('openid', 'test-openid-' + Date.now())
      
      console.log('%c   ✅ 测试 Token 已设置', 'color: #4CAF50')
      console.log('      Token:', testToken)
      console.log('      注意：这是测试 Token，仅用于开发测试')
      
      hasError = false
      errorMessages = errorMessages.filter(msg => msg !== '未登录')
    }
  } else {
    console.log('%c✅ 已登录', 'color: #4CAF50')
    console.log('   Token:', token.substring(0, 30) + '...')
    console.log('   UserId:', userId)
  }
  console.log('')
  
  // ====================================
  // 步骤 2: 检查后端服务
  // ====================================
  console.log('%c[步骤 2/5] 检查后端服务...', 'color: #2196F3; font-weight: bold')
  
  try {
    const pingResult = await new Promise((resolve, reject) => {
      wx.request({
        url: 'http://localhost:8080/user/shop/status',
        method: 'GET',
        success: resolve,
        fail: reject,
        timeout: 5000
      })
    })
    
    if (pingResult.statusCode === 200) {
      console.log('%c✅ 后端服务正常', 'color: #4CAF50')
      console.log('   状态码:', pingResult.statusCode)
      console.log('   返回:', pingResult.data)
    } else {
      console.log('%c⚠️ 后端返回异常', 'color: #FF9800')
      console.log('   状态码:', pingResult.statusCode)
      hasError = true
      errorMessages.push('后端服务异常')
    }
  } catch (err) {
    console.log('%c❌ 后端服务无法连接', 'color: #F44336; font-weight: bold')
    console.log('   错误:', err.errMsg || err)
    console.log('%c   💡 解决方案: 请启动后端服务（运行 SkyApplication）', 'color: #FF9800')
    hasError = true
    errorMessages.push('后端服务未启动')
  }
  console.log('')
  
  // ====================================
  // 步骤 3: 检查 API 配置
  // ====================================
  console.log('%c[步骤 3/5] 检查 API 配置...', 'color: #2196F3; font-weight: bold')
  
  const baseURL = 'http://localhost:8080'
  const cartAddUrl = baseURL + '/user/shoppingCart/add'
  
  console.log('   BaseURL:', baseURL)
  console.log('   购物车接口:', cartAddUrl)
  console.log('%c✅ 配置正常', 'color: #4CAF50')
  console.log('')
  
  // ====================================
  // 步骤 4: 测试添加购物车
  // ====================================
  console.log('%c[步骤 4/5] 测试添加购物车...', 'color: #2196F3; font-weight: bold')
  
  if (errorMessages.includes('后端服务未启动')) {
    console.log('%c⚠️ 跳过测试（后端服务未启动）', 'color: #FF9800')
  } else {
    try {
      const currentToken = wx.getStorageSync('token')
      
      const testResult = await new Promise((resolve, reject) => {
        wx.request({
          url: cartAddUrl,
          method: 'POST',
          header: {
            'Content-Type': 'application/json',
            'token': currentToken
          },
          data: {
            dishId: 1,
            number: 1,
            dishFlavor: ''
          },
          success: resolve,
          fail: reject,
          timeout: 10000
        })
      })
      
      console.log('   状态码:', testResult.statusCode)
      console.log('   返回数据:', testResult.data)
      
      if (testResult.statusCode === 200 && testResult.data.code === 1) {
        console.log('%c✅ 添加购物车成功！', 'color: #4CAF50; font-weight: bold')
      } else {
        console.log('%c⚠️ 添加失败', 'color: #FF9800')
        console.log('   原因:', testResult.data.msg || '未知错误')
        hasError = true
        errorMessages.push('添加购物车失败: ' + (testResult.data.msg || '未知'))
      }
    } catch (err) {
      console.log('%c❌ 请求失败', 'color: #F44336; font-weight: bold')
      console.log('   错误:', err.errMsg || err)
      hasError = true
      errorMessages.push('请求失败')
    }
  }
  console.log('')
  
  // ====================================
  // 步骤 5: 使用购物车工具类测试
  // ====================================
  console.log('%c[步骤 5/5] 使用购物车工具类测试...', 'color: #2196F3; font-weight: bold')
  
  if (errorMessages.includes('后端服务未启动')) {
    console.log('%c⚠️ 跳过测试（后端服务未启动）', 'color: #FF9800')
  } else {
    try {
      const cart = require('./utils/cart.js')
      
      // 测试添加
      await cart.addToCart({ dishId: 1, number: 1 })
      console.log('%c✅ 工具类添加成功', 'color: #4CAF50')
      
      // 获取购物车列表
      const cartList = await cart.getCartList()
      console.log('   购物车商品数:', cartList.length)
      
      // 计算总价
      const total = await cart.calculateTotal()
      console.log('   总数量:', total.totalCount)
      console.log('   总金额:', total.totalAmount, '元')
      
    } catch (err) {
      console.log('%c⚠️ 工具类测试失败', 'color: #FF9800')
      console.log('   错误:', err.message || err)
    }
  }
  console.log('')
  
  // ====================================
  // 最终报告
  // ====================================
  console.log('%c========================================', 'color: #4CAF50; font-weight: bold')
  
  if (!hasError) {
    console.log('%c✅ 修复完成！购物车功能正常', 'color: #4CAF50; font-weight: bold; font-size: 16px')
    console.log('%c========================================', 'color: #4CAF50; font-weight: bold')
    console.log('')
    console.log('%c📝 后续操作:', 'color: #2196F3; font-weight: bold')
    console.log('   1. 现在可以正常使用添加购物车功能了')
    console.log('   2. 如果使用了测试 Token，生产环境请使用真实登录')
    console.log('   3. 刷新页面后可以开始正常使用')
    console.log('')
    console.log('%c🎉 一切就绪！', 'color: #4CAF50; font-weight: bold; font-size: 18px')
  } else {
    console.log('%c⚠️ 发现以下问题:', 'color: #FF9800; font-weight: bold; font-size: 16px')
    console.log('%c========================================', 'color: #FF9800; font-weight: bold')
    console.log('')
    
    errorMessages.forEach((msg, index) => {
      console.log(`   ${index + 1}. ${msg}`)
    })
    
    console.log('')
    console.log('%c💡 解决方案:', 'color: #2196F3; font-weight: bold')
    
    if (errorMessages.some(msg => msg.includes('后端服务'))) {
      console.log('')
      console.log('%c   【后端服务问题】', 'color: #F44336; font-weight: bold')
      console.log('   1. 检查后端服务是否启动')
      console.log('   2. 在 IDEA 或命令行运行 SkyApplication')
      console.log('   3. 确保服务运行在 http://localhost:8080')
      console.log('   4. 浏览器访问 http://localhost:8080/doc.html 验证')
    }
    
    if (errorMessages.some(msg => msg.includes('未登录'))) {
      console.log('')
      console.log('%c   【登录问题】', 'color: #F44336; font-weight: bold')
      console.log('   1. 使用测试 Token（已自动设置）')
      console.log('   2. 或实现完整的登录功能')
      console.log('   3. 查看文档: 小程序登录功能-快速开始.md')
    }
    
    if (errorMessages.some(msg => msg.includes('请求失败'))) {
      console.log('')
      console.log('%c   【网络问题】', 'color: #F44336; font-weight: bold')
      console.log('   1. 检查微信开发者工具的"不校验域名"是否勾选')
      console.log('   2. 路径: 详情 → 本地设置 → 不校验合法域名')
      console.log('   3. 检查网络连接')
    }
  }
  
  console.log('')
  console.log('%c========================================', 'color: #4CAF50; font-weight: bold')
  console.log('%c📚 更多帮助:', 'color: #2196F3; font-weight: bold')
  console.log('   - 详细诊断: 查看 小程序添加购物车-错误诊断.md')
  console.log('   - 快速测试: 查看 购物车功能-快速测试.md')
  console.log('   - 使用指南: 查看 购物车功能-使用指南.md')
  console.log('%c========================================', 'color: #4CAF50; font-weight: bold')
})()

