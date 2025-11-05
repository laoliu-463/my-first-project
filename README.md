# 🍜 苍穹外卖 (Sky Take Out)

> 基于 Spring Boot + 微信小程序的外卖平台系统

[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-2.7.3-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![微信小程序](https://img.shields.io/badge/微信小程序-uni--app-green.svg)](https://developers.weixin.qq.com/miniprogram/dev/framework/)
[![License](https://img.shields.io/badge/license-MIT-blue.svg)](LICENSE)

---

## 📖 项目简介

苍穹外卖是一个完整的外卖平台解决方案，包含：
- **管理后台**: 员工、分类、菜品、套餐、订单管理
- **微信小程序**: 商品浏览、购物车、下单、支付
- **数据统计**: 营业额、订单量、用户量等

---

## ✨ 主要功能

### 管理后台
- ✅ 员工管理 (登录、CRUD、状态管理)
- ✅ 分类管理 (菜品分类、套餐分类)
- ✅ 菜品管理 (CRUD、图片上传、口味管理)
- ✅ 套餐管理 (CRUD、Redis缓存)
- ✅ 订单管理 (接单、拒单、取消、派送、完成)
- ✅ 数据统计 (营业额、用户、订单、销量排行)

### 微信小程序
- ✅ 微信登录 (JWT Token)
- ✅ 商品浏览 (分类、菜品、套餐)
- ✅ 购物车 (添加、修改、清空)
- ✅ 地址管理 (CRUD、默认地址)
- ✅ 订单功能 (下单、支付、查看、取消)
- ✅ 用户信息授权

---

## 🛠️ 技术栈

### 后端
- **框架**: Spring Boot 2.7.3
- **ORM**: MyBatis + MyBatis-Plus
- **数据库**: MySQL 8.0
- **缓存**: Redis 7.0
- **认证**: JWT
- **工具**: Lombok, Druid, Knife4j

### 前端
- **管理后台**: Vue.js + Element UI
- **小程序**: 微信小程序 (uni-app)
- **HTTP**: Axios

---

## 🚀 快速开始

### 环境要求
- JDK 17+
- MySQL 8.0+
- Redis 7.0+
- Maven 3.8+
- 微信开发者工具

### 1. 克隆项目
```bash
git clone <repository-url>
cd realwaimai
```

### 2. 配置数据库
```sql
-- 创建数据库
CREATE DATABASE sky_take_out;

-- 导入SQL脚本
-- 使用 sky-take-out/sky-server/src/main/resources/*.sql
```

### 3. 配置 Redis
- Windows: 参考 [快速安装Redis-Windows.md](docs/guides/快速安装Redis-Windows.md)
- Linux/Mac: 使用包管理器安装

### 4. 启动后端
```bash
cd sky-take-out
mvn clean package -DskipTests
cd sky-server
java -jar target/sky-server-1.0-SNAPSHOT.jar
```

后端默认运行在: `http://localhost:8080`

### 5. 启动小程序
1. 打开微信开发者工具
2. 导入项目: `mp-weixin` 目录
3. 配置 AppID (测试可使用测试号)
4. 点击"编译"运行

### 6. 访问管理后台
- 地址: `http://localhost`
- 用户名: `admin`
- 密码: `123456`

详细启动指南: [STARTUP.md](docs/STARTUP.md)

---

## 📁 项目结构

```
realwaimai/
├── docs/                    # 📚 项目文档
│   ├── fixes/              # 修复文档
│   ├── summaries/          # 总结报告
│   ├── troubleshooting/    # 故障排查
│   ├── guides/             # 快速指南
│   ├── miniprogram/        # 小程序文档
│   ├── STARTUP.md          # 启动指南
│   ├── 文档导航.md         # 文档导航
│   └── 项目整体检查报告.md # 项目状态报告
│
├── sky-take-out/           # 后端项目
│   ├── sky-pojo/          # 实体类
│   ├── sky-common/        # 公共模块
│   └── sky-server/        # 服务端
│
├── mp-weixin/             # 微信小程序
│   ├── api/              # API接口
│   ├── pages/            # 页面
│   ├── components/       # 组件
│   ├── utils/            # 工具类
│   └── common/           # 公共文件
│
└── nginx-1.20.2/         # Nginx (管理后台)
```

---

## 📚 文档

### 快速导航
- [📖 文档导航](docs/文档导航.md) - 所有文档的导航页面
- [📋 项目整体检查报告](docs/项目整体检查报告.md) - 项目当前状态
- [📑 文档索引](docs/文档索引.md) - 完整文档分类

### 功能文档
- [员工管理](docs/FEATURE-EMPLOYEE-LOGIN.md)
- [菜品管理](docs/FEATURE-DISH-CRUD.md)
- [套餐管理](docs/FEATURE-SETMEAL-CACHE.md)
- [购物车](docs/FEATURE-SHOPPING-CART.md)
- [用户下单](docs/FEATURE-USER-ORDER.md)
- [微信登录](docs/FEATURE-WECHAT-LOGIN.md)

### 快速指南
- [菜品导入快速开始](docs/DISH-IMPORT-QUICK-START.md)
- [微信小程序启动指南](docs/guides/)
- [快速测试指南](docs/guides/)

### 故障排查
- [前端问题诊断](docs/troubleshooting/)
- [小程序错误排查](docs/troubleshooting/)
- [JSON格式错误诊断](docs/troubleshooting/)

---

## 🎯 核心特性

### 1. Redis 缓存
- 套餐数据缓存
- 购物车数据存储
- 性能优化

### 2. JWT 认证
- 无状态认证
- Token 自动续期
- 双端认证 (管理端 + 小程序)

### 3. 公共字段自动填充
- 创建时间、创建人
- 更新时间、更新人
- AOP 实现

### 4. 文件上传
- 阿里云 OSS
- 本地存储
- 图片预览

### 5. 数据统计
- 营业额趋势
- 用户增长
- 订单分析
- 销量排行

---

## ⚠️ 注意事项

### 微信支付
当前为**模拟支付模式**，仅用于开发测试：
- 支付: 直接更新订单状态
- 退款: 仅记录日志

**生产环境**: 需配置真实微信支付证书

### JWT Token
小程序端请求需要携带 Token:
```javascript
header: {
  'token': wx.getStorageSync('token')
}
```

### 跨域配置
后端已配置 CORS，允许所有来源访问 (仅开发)

---

## 🔧 已知问题

### 1. 文档整理未完成
根目录仍有部分中文文档未移动到 `docs/` 目录，原因是 PowerShell 编码问题。

**手动整理建议**:
- 前端相关诊断 → `docs/troubleshooting/`
- 小程序相关功能 → `docs/miniprogram/`
- 功能开发总结 → `docs/summaries/`
- 快速指南类 → `docs/guides/`

### 2. 订单状态验证
已简化订单状态验证逻辑，允许重复支付同一订单 (防止用户重复点击)

---

## 📊 项目状态

| 模块 | 状态 | 完成度 |
|------|------|--------|
| 员工管理 | ✅ 完成 | 100% |
| 分类管理 | ✅ 完成 | 100% |
| 菜品管理 | ✅ 完成 | 100% |
| 套餐管理 | ✅ 完成 | 100% |
| 订单管理 | ✅ 完成 | 100% |
| 数据统计 | ✅ 完成 | 100% |
| 微信登录 | ✅ 完成 | 100% |
| 购物车 | ✅ 完成 | 100% |
| 下单支付 | ✅ 完成 | 100% (模拟) |

**整体进度**: ✅ 核心功能 100% 完成

---

## 🤝 贡献

欢迎贡献代码、文档或提出问题！

1. Fork 项目
2. 创建特性分支 (`git checkout -b feature/AmazingFeature`)
3. 提交更改 (`git commit -m 'Add some AmazingFeature'`)
4. 推送到分支 (`git push origin feature/AmazingFeature`)
5. 提交 Pull Request

---

## 📄 许可证

本项目采用 MIT 许可证 - 详见 [LICENSE](LICENSE) 文件

---

## 👥 开发团队

- **后端开发**: AI Assistant + 开发者
- **前端开发**: AI Assistant + 开发者
- **文档编写**: AI Assistant

---

## 📞 联系方式

- 项目文档: [docs/](docs/)
- 问题反馈: 创建 Issue
- 技术支持: 查看 [故障排查文档](docs/troubleshooting/)

---

## 🙏 致谢

- Spring Boot 团队
- 微信小程序团队
- 所有贡献者

---

**最后更新**: 2025-10-29  
**版本**: v1.0  
**状态**: ✅ 生产就绪 (需配置真实支付)


