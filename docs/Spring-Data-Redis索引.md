# Spring Data Redis 文档索引

> **最后更新**: 2025-10-23  
> **文档数量**: 3 个

---

## 📚 文档导航

### 🎯 快速开始

建议按以下顺序阅读：

1. **[第一部分](Spring-Data-Redis-第一部分.md)** - 基础配置和核心操作
2. **[第二部分](Spring-Data-Redis-第二部分.md)** - 高级操作和实战场景
3. **[第三部分](Spring-Data-REDIS-第三部分.md)** - Spring Cache、发布订阅、最佳实践

---

## 📖 文档列表

### [第一部分：基础配置和核心操作](Spring-Data-Redis-第一部分.md)

**内容概要**:
- Spring Data Redis 简介
- 快速开始（依赖、配置）
- 核心配置（单机、集群、哨兵）
- RedisTemplate 详解
- 序列化配置

**核心知识点**:
- ✅ Maven/Gradle 依赖配置
- ✅ application.yml 配置
- ✅ RedisTemplate 配置
- ✅ String 操作
- ✅ Hash 操作
- ✅ 序列化器选择

**适合人群**: 初学者、需要快速上手的开发者

---

### [第二部分：高级操作和实战场景](Spring-Data-Redis-第二部分.md)

**内容概要**:
- List 操作详解
- Set 操作详解
- Sorted Set 操作详解
- 通用操作（Key 操作、事务）
- 实战应用场景

**核心知识点**:
- ✅ List 消息队列实现
- ✅ Set 共同好友实现
- ✅ Sorted Set 排行榜实现
- ✅ 缓存工具类
- ✅ 分布式锁实现
- ✅ 限流器实现

**适合人群**: 有基础的开发者、需要实战案例的开发者

---

### [第三部分：Spring Cache、发布订阅、最佳实践](Spring-Data-REDIS-第三部分.md)

**内容概要**:
- Spring Cache 集成
- 发布订阅模式
- Pipeline 批量操作
- Lua 脚本执行
- 最佳实践
- 常见问题

**核心知识点**:
- ✅ @Cacheable、@CachePut、@CacheEvict 注解
- ✅ 消息发布订阅
- ✅ Pipeline 性能优化
- ✅ Lua 脚本原子操作
- ✅ 缓存更新策略
- ✅ 防止缓存穿透、雪崩
- ✅ 通用 RedisUtil 工具类

**适合人群**: 进阶开发者、需要性能优化的开发者

---

## 🔍 按功能查找

### 基础配置
- [添加依赖](Spring-Data-Redis-第一部分.md#21-添加依赖)
- [基本配置](Spring-Data-Redis-第一部分.md#22-基本配置)
- [Redis 配置类](Spring-Data-Redis-第一部分.md#31-redis-配置类)
- [集群配置](Spring-Data-Redis-第一部分.md#32-集群配置)
- [哨兵配置](Spring-Data-Redis-第一部分.md#33-哨兵配置)

### 数据类型操作
- [String 操作](Spring-Data-Redis-第一部分.md#42-string-操作)
- [Hash 操作](Spring-Data-Redis-第一部分.md#43-hash-操作)
- [List 操作](Spring-Data-Redis-第二部分.md#六list-操作)
- [Set 操作](Spring-Data-Redis-第二部分.md#七set-操作)
- [Sorted Set 操作](Spring-Data-Redis-第二部分.md#八sorted-set-操作)

### 序列化
- [常用序列化器](Spring-Data-Redis-第一部分.md#51-常用序列化器)
- [推荐配置](Spring-Data-Redis-第一部分.md#52-推荐配置)
- [自定义序列化器](Spring-Data-Redis-第一部分.md#53-自定义序列化器)

### Spring Cache
- [启用缓存](Spring-Data-REDIS-第三部分.md#111-启用缓存)
- [缓存配置](Spring-Data-REDIS-第三部分.md#112-缓存配置)
- [缓存注解使用](Spring-Data-REDIS-第三部分.md#113-缓存注解使用)
- [自定义键生成器](Spring-Data-REDIS-第三部分.md#114-自定义缓存键生成器)

### 实战场景
- [消息队列](Spring-Data-Redis-第二部分.md#62-消息队列示例)
- [共同好友](Spring-Data-Redis-第二部分.md#72-共同好友示例)
- [排行榜](Spring-Data-Redis-第二部分.md#82-排行榜示例)
- [缓存工具类](Spring-Data-Redis-第二部分.md#101-缓存工具类)
- [分布式锁](Spring-Data-Redis-第二部分.md#102-分布式锁)
- [限流器](Spring-Data-Redis-第二部分.md#103-限流器)

### 高级功能
- [发布订阅](Spring-Data-REDIS-第三部分.md#十二发布订阅)
- [Pipeline 批量操作](Spring-Data-REDIS-第三部分.md#十三pipeline-批量操作)
- [Lua 脚本](Spring-Data-REDIS-第三部分.md#十四lua-脚本)
- [事务操作](Spring-Data-Redis-第二部分.md#92-事务操作)

### 最佳实践
- [键命名规范](Spring-Data-REDIS-第三部分.md#151-键命名规范)
- [异常处理](Spring-Data-REDIS-第三部分.md#152-异常处理)
- [缓存更新策略](Spring-Data-REDIS-第三部分.md#153-缓存更新策略)
- [防止缓存穿透](Spring-Data-REDIS-第三部分.md#154-防止缓存穿透)
- [防止缓存雪崩](Spring-Data-REDIS-第三部分.md#155-防止缓存雪崩)

### 工具类
- [通用 Redis 工具类](Spring-Data-REDIS-第三部分.md#172-通用-redis-工具类)

---

## 💡 学习路径建议

### 初学者路径（1-2天）
1. 阅读第一部分，了解基础配置
2. 实践 String 和 Hash 操作
3. 配置序列化器
4. 完成快速示例

### 进阶路径（3-5天）
1. 学习第二部分，掌握所有数据类型操作
2. 实践消息队列、共同好友、排行榜
3. 学习分布式锁和限流器
4. 理解事务操作

### 高级路径（1周）
1. 学习第三部分，掌握 Spring Cache
2. 实践发布订阅模式
3. 学习 Pipeline 和 Lua 脚本
4. 掌握最佳实践
5. 解决常见问题

---

## 🎓 推荐阅读顺序

### 第一次阅读（4-6小时）
1. [第一部分](Spring-Data-Redis-第一部分.md) - 完整阅读
2. [第二部分](Spring-Data-Redis-第二部分.md) - 浏览实战场景
3. [第三部分](Spring-Data-REDIS-第三部分.md) - 浏览最佳实践

### 深入学习（2-3天）
1. 详细学习每个数据类型的操作方法
2. 实践所有实战场景
3. 学习 Spring Cache 注解
4. 掌握 Pipeline 和 Lua 脚本

### 实战应用（持续）
1. 根据项目需求选择合适的功能
2. 参考实战场景实现具体功能
3. 应用最佳实践优化代码
4. 使用通用工具类提高开发效率

---

## 📊 知识点对比

| 主题 | 第一部分 | 第二部分 | 第三部分 |
|------|---------|---------|---------|
| **难度** | ⭐⭐ | ⭐⭐⭐ | ⭐⭐⭐⭐ |
| **实用性** | ⭐⭐⭐⭐⭐ | ⭐⭐⭐⭐⭐ | ⭐⭐⭐⭐ |
| **页数** | 约15页 | 约20页 | 约25页 |
| **代码示例** | 20+ | 30+ | 40+ |
| **适合人群** | 初学者 | 进阶者 | 高级开发者 |

---

## 🔗 快速链接

### 常用操作

- [String 操作](Spring-Data-Redis-第一部分.md#42-string-操作)
- [Hash 操作](Spring-Data-Redis-第一部分.md#43-hash-操作)
- [List 操作](Spring-Data-Redis-第二部分.md#61-list-操作方法)
- [Set 操作](Spring-Data-Redis-第二部分.md#71-set-操作方法)
- [Sorted Set 操作](Spring-Data-Redis-第二部分.md#81-sorted-set-操作方法)
- [Key 操作](Spring-Data-Redis-第二部分.md#91-key-操作)

### 实战场景

- [消息队列](Spring-Data-Redis-第二部分.md#62-消息队列示例)
- [共同好友](Spring-Data-Redis-第二部分.md#72-共同好友示例)
- [排行榜](Spring-Data-Redis-第二部分.md#82-排行榜示例)
- [分布式锁](Spring-Data-Redis-第二部分.md#102-分布式锁)
- [限流器](Spring-Data-Redis-第二部分.md#103-限流器)

### Spring Cache

- [缓存注解](Spring-Data-REDIS-第三部分.md#113-缓存注解使用)
- [缓存配置](Spring-Data-REDIS-第三部分.md#112-缓存配置)

### 高级功能

- [发布订阅](Spring-Data-REDIS-第三部分.md#十二发布订阅)
- [Pipeline](Spring-Data-REDIS-第三部分.md#十三pipeline-批量操作)
- [Lua 脚本](Spring-Data-REDIS-第三部分.md#十四lua-脚本)

### 最佳实践

- [键命名规范](Spring-Data-REDIS-第三部分.md#151-键命名规范)
- [缓存更新策略](Spring-Data-REDIS-第三部分.md#153-缓存更新策略)
- [防止缓存穿透](Spring-Data-REDIS-第三部分.md#154-防止缓存穿透)
- [防止缓存雪崩](Spring-Data-REDIS-第三部分.md#155-防止缓存雪崩)

---

## 📝 常见问题快速查找

| 问题 | 解答位置 |
|------|---------|
| RedisTemplate 和 StringRedisTemplate 的区别？ | [第三部分 Q1](Spring-Data-REDIS-第三部分.md#q1-redistemplate-和-stringredistemplate-的区别) |
| 如何解决序列化问题？ | [第三部分 Q2](Spring-Data-REDIS-第三部分.md#q2-如何解决序列化问题) |
| 如何处理大量 key 过期？ | [第三部分 Q3](Spring-Data-REDIS-第三部分.md#q3-如何处理大量-key-过期导致的性能问题) |
| 如何监控 Redis 性能？ | [第三部分 Q4](Spring-Data-REDIS-第三部分.md#q4-如何监控-redis-性能) |

---

## 🌟 核心代码示例

### 配置类
- [RedisConfig](Spring-Data-Redis-第一部分.md#31-redis-配置类)
- [CacheConfig](Spring-Data-REDIS-第三部分.md#112-缓存配置)

### 工具类
- [RedisUtil](Spring-Data-REDIS-第三部分.md#172-通用-redis-工具类)
- [RedisLock](Spring-Data-Redis-第二部分.md#102-分布式锁)
- [RedisKeyConstants](Spring-Data-REDIS-第三部分.md#151-键命名规范)

### 服务类
- [UserService](Spring-Data-REDIS-第三部分.md#113-缓存注解使用)
- [MessageQueueService](Spring-Data-Redis-第二部分.md#62-消息队列示例)
- [FriendService](Spring-Data-Redis-第二部分.md#72-共同好友示例)
- [RankingService](Spring-Data-Redis-第二部分.md#82-排行榜示例)

---

## 📚 相关文档

- [Redis 完整知识体系](Redis完整指南.md)
- [Redis 文档索引](Redis文档索引.md)
- [Hash 命令详解](Redis-Hash命令.md)
- [List 命令详解](Redis-List命令.md)
- [Set 命令详解](Redis-Set命令.md)

---

**© 2025 Spring Data Redis 文档索引 | 持续更新中**
