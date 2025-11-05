/**
 * 小程序配置文件
 * 
 * 说明：
 * - 根据不同环境配置不同的后端API地址
 * - 上线时请修改 ENV 变量为 'production'
 */

// 环境配置
const config = {
  // 开发环境
  development: {
    baseURL: 'http://localhost:8080',
    timeout: 10000,
    env: 'dev'
  },
  
  // 测试环境
  test: {
    baseURL: 'https://test.your-api.com',
    timeout: 10000,
    env: 'test'
  },
  
  // 生产环境
  production: {
    baseURL: 'https://api.your-api.com',
    timeout: 5000,
    env: 'prod'
  }
}

// 当前环境（开发时使用 development，上线改为 production）
const ENV = 'development'

// 导出当前环境的配置
module.exports = config[ENV]

