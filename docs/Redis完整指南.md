# Redis 完整知识体系

> **版本**: 1.0  
> **更新日期**: 2025-10-23  
> **适用版本**: Redis 5.0+

---

## 📚 目录

- [一、Redis 简介](#一redis-简介)
- [二、五大数据类型](#二五大数据类型)
  - [2.1 String（字符串）](#21-string字符串)
  - [2.2 Hash（哈希）](#22-hash哈希)
  - [2.3 List（列表）](#23-list列表)
  - [2.4 Set（集合）](#24-set集合)
  - [2.5 Sorted Set（有序集合）](#25-sorted-set有序集合)
- [三、数据类型选择指南](#三数据类型选择指南)
- [四、常用命令速查](#四常用命令速查)
- [五、实战应用场景](#五实战应用场景)
- [六、性能优化](#六性能优化)
- [七、最佳实践](#七最佳实践)
- [八、常见问题](#八常见问题)

---

## 一、Redis 简介

### 1.1 什么是 Redis

Redis（Remote Dictionary Server）是一个开源的内存数据结构存储系统，可以用作：
- **数据库**
- **缓存**
- **消息队列**
- **分布式锁**

### 1.2 核心特性

| 特性 | 说明 |
|------|------|
| **高性能** | 基于内存，读写速度极快（10万+ QPS） |
| **持久化** | 支持 RDB 和 AOF 两种持久化方式 |
| **多数据类型** | String、Hash、List、Set、Sorted Set |
| **原子性** | 所有操作都是原子性的 |
| **主从复制** | 支持主从复制，实现读写分离 |
| **集群** | 支持 Redis Cluster，实现分布式 |

### 1.3 应用场景

```
✅ 缓存系统          ✅ 消息队列
✅ 计数器            ✅ 排行榜
✅ 分布式锁          ✅ 限流
✅ Session 共享      ✅ 实时统计
```

---

## 二、五大数据类型

### 2.1 String（字符串）

#### 特点
- 最基本的数据类型
- 二进制安全，可存储任何数据
- 最大 512MB
- 支持数值操作

#### 核心命令

```bash
# 基本操作
SET key value              # 设置值
GET key                    # 获取值
MSET k1 v1 k2 v2          # 批量设置
MGET k1 k2                # 批量获取

# 过期时间
SETEX key seconds value    # 设置值和过期时间
EXPIRE key seconds         # 设置过期时间
TTL key                    # 查看剩余时间

# 数值操作
INCR key                   # 自增1
INCRBY key increment       # 增加指定值
DECR key                   # 自减1
```

#### 典型应用

| 场景 | 示例 |
|------|------|
| **缓存** | `SET cache:user:1001 '{"name":"张三"}' EX 3600` |
| **计数器** | `INCR page:view:count` |
| **分布式锁** | `SET lock:order:1001 "uuid" NX EX 30` |
| **Session** | `SETEX session:token 3600 "user_data"` |

#### 时间复杂度
- SET/GET: O(1)
- MSET/MGET: O(N)

---

### 2.2 Hash（哈希）

#### 特点
- 键值对集合
- 适合存储对象
- 可单独修改字段
- 节省内存

#### 核心命令

```bash
# 基本操作
HSET key field value           # 设置字段
HGET key field                 # 获取字段
HMSET key f1 v1 f2 v2         # 批量设置
HMGET key f1 f2               # 批量获取
HGETALL key                    # 获取所有

# 查询操作
HKEYS key                      # 获取所有字段名
HVALS key                      # 获取所有值
HLEN key                       # 字段数量
HEXISTS key field              # 字段是否存在

# 数值操作
HINCRBY key field increment    # 整数增加
HINCRBYFLOAT key field incr    # 浮点数增加
```

#### 典型应用

| 场景 | 示例 |
|------|------|
| **用户信息** | `HSET user:1001 name "张三" age 25` |
| **商品信息** | `HSET product:1001 name "iPhone" price 5999` |
| **购物车** | `HSET cart:user:1001 product:1 2` |
| **统计数据** | `HINCRBY stats:2025-10-23 pv 1` |

#### 时间复杂度
- HSET/HGET: O(1)
- HGETALL: O(N)

---

### 2.3 List（列表）

#### 特点
- 有序列表
- 允许重复元素
- 支持双端操作
- 底层是 quicklist

#### 核心命令

```bash
# 插入操作
LPUSH key value1 value2        # 左侧插入
RPUSH key value1 value2        # 右侧插入
LINSERT key BEFORE|AFTER pivot value

# 弹出操作
LPOP key [count]               # 左侧弹出
RPOP key [count]               # 右侧弹出
BLPOP key timeout              # 阻塞左侧弹出
BRPOP key timeout              # 阻塞右侧弹出

# 查询操作
LRANGE key start stop          # 范围查询
LINDEX key index               # 索引查询
LLEN key                       # 列表长度

# 修改操作
LSET key index value           # 设置元素
LREM key count value           # 删除元素
LTRIM key start stop           # 修剪列表
```

#### 典型应用

| 场景 | 示例 |
|------|------|
| **消息队列** | `RPUSH queue:email "msg"` + `BLPOP queue:email 30` |
| **最新列表** | `LPUSH articles:latest "article:1001"` |
| **时间线** | `LPUSH timeline:user:1001 "post:5001"` |
| **任务队列** | `RPOPLPUSH tasks:pending tasks:processing` |

#### 时间复杂度
- LPUSH/RPUSH/LPOP/RPOP: O(1)
- LRANGE: O(S+N)
- LINDEX: O(N)

---

### 2.4 Set（集合）

#### 特点
- 无序集合
- 元素唯一（自动去重）
- 支持集合运算
- 高效查找

#### 核心命令

```bash
# 基本操作
SADD key member1 member2       # 添加元素
SREM key member1 member2       # 删除元素
SMEMBERS key                   # 获取所有元素
SISMEMBER key member           # 判断存在
SCARD key                      # 元素数量

# 随机操作
SRANDMEMBER key [count]        # 随机获取（不删除）
SPOP key [count]               # 随机弹出（删除）

# 集合运算
SINTER key1 key2               # 交集
SUNION key1 key2               # 并集
SDIFF key1 key2                # 差集
SINTERSTORE dest k1 k2         # 交集并存储
```

#### 典型应用

| 场景 | 示例 |
|------|------|
| **标签系统** | `SADD article:1001:tags "Java" "Redis"` |
| **共同好友** | `SINTER user:A:following user:B:following` |
| **点赞收藏** | `SADD article:1001:likes "user:1001"` |
| **抽奖** | `SPOP lottery:users 1` |
| **去重** | `SADD visited:ips "192.168.1.1"` |

#### 时间复杂度
- SADD/SREM/SISMEMBER: O(1)
- SINTER: O(N*M)
- SUNION/SDIFF: O(N)

---

### 2.5 Sorted Set（有序集合）

#### 特点
- 有序集合
- 元素唯一
- 每个元素关联分数
- 按分数排序

#### 核心命令

```bash
# 基本操作
ZADD key score member          # 添加元素
ZREM key member                # 删除元素
ZSCORE key member              # 获取分数
ZINCRBY key increment member   # 增加分数

# 排名查询
ZRANK key member               # 获取排名（升序）
ZREVRANK key member            # 获取排名（降序）

# 范围查询
ZRANGE key start stop [WITHSCORES]       # 按索引（升序）
ZREVRANGE key start stop [WITHSCORES]    # 按索引（降序）
ZRANGEBYSCORE key min max [WITHSCORES]   # 按分数（升序）
ZREVRANGEBYSCORE key max min             # 按分数（降序）

# 统计操作
ZCARD key                      # 元素数量
ZCOUNT key min max             # 分数范围内元素数量
```

#### 典型应用

| 场景 | 示例 |
|------|------|
| **排行榜** | `ZADD game:rank 1000 "player:1"` |
| **延时队列** | `ZADD delay:queue timestamp "task:1"` |
| **优先级队列** | `ZADD priority:queue 1 "high_task"` |
| **热搜榜** | `ZINCRBY search:hot 1 "关键词"` |

#### 时间复杂度
- ZADD/ZREM/ZSCORE: O(log(N))
- ZRANGE/ZREVRANGE: O(log(N)+M)
- ZRANK: O(log(N))

---

## 三、数据类型选择指南

### 3.1 选择流程图

```
需要存储数据
    ├─ 简单的键值对？
    │   └─ 是 → String
    │
    ├─ 存储对象？
    │   └─ 是 → Hash
    │
    ├─ 需要有序？
    │   ├─ 是，按插入顺序 → List
    │   └─ 是，按分数排序 → Sorted Set
    │
    ├─ 需要去重？
    │   ├─ 是，无序 → Set
    │   └─ 是，有序 → Sorted Set
    │
    └─ 需要集合运算？
        └─ 是 → Set
```

### 3.2 对比表

| 特性 | String | Hash | List | Set | Sorted Set |
|------|--------|------|------|-----|-----------|
| **有序性** | - | ❌ | ✅ 插入顺序 | ❌ | ✅ 分数排序 |
| **重复性** | - | - | ✅ | ❌ | ❌ |
| **适合场景** | 缓存、计数 | 对象存储 | 队列、列表 | 去重、集合运算 | 排行榜 |
| **时间复杂度** | O(1) | O(1) | O(1)~O(N) | O(1) | O(log(N)) |

---

## 四、常用命令速查

### 4.1 通用命令

```bash
# 键操作
DEL key                        # 删除键
EXISTS key                     # 检查存在
EXPIRE key seconds             # 设置过期
TTL key                        # 查看剩余时间
PERSIST key                    # 移除过期
RENAME key newkey              # 重命名
TYPE key                       # 查看类型

# 数据库操作
SELECT index                   # 切换数据库
FLUSHDB                        # 清空当前库
FLUSHALL                       # 清空所有库
DBSIZE                         # 键数量

# 服务器操作
PING                           # 测试连接
INFO                           # 服务器信息
CONFIG GET parameter           # 获取配置
SAVE                           # 同步保存
BGSAVE                         # 异步保存
```

### 4.2 命令分类速查

#### 缓存相关
```bash
SET cache:key value EX 3600
GET cache:key
DEL cache:key
```

#### 计数相关
```bash
INCR counter:key
INCRBY counter:key 10
GET counter:key
```

#### 队列相关
```bash
RPUSH queue:name "task"
BLPOP queue:name 30
LLEN queue:name
```

#### 集合相关
```bash
SADD set:key "member"
SISMEMBER set:key "member"
SINTER set:key1 set:key2
```

#### 排行榜相关
```bash
ZADD rank:key score member
ZREVRANGE rank:key 0 9 WITHSCORES
ZRANK rank:key member
```

---

## 五、实战应用场景

### 5.1 缓存系统

```bash
# 用户信息缓存
SET cache:user:1001 '{"name":"张三","age":25}' EX 3600

# 商品信息缓存
HSET cache:product:1001 name "iPhone" price 5999 stock 100
EXPIRE cache:product:1001 1800

# 热门数据缓存
ZADD cache:hot:products 1000 "product:1001"
ZREVRANGE cache:hot:products 0 9
```

### 5.2 消息队列

```bash
# 生产者
RPUSH queue:email "发送邮件给user1"

# 消费者
BLPOP queue:email 30

# 可靠队列
RPOPLPUSH queue:pending queue:processing
# 处理完成后
LREM queue:processing 1 "task"
```

### 5.3 分布式锁

```bash
# 获取锁
SET lock:order:1001 "uuid-123" NX EX 30

# 释放锁（Lua 脚本）
if redis.call("get", KEYS[1]) == ARGV[1] then
    return redis.call("del", KEYS[1])
else
    return 0
end
```

### 5.4 限流

```bash
# 固定窗口限流
SET rate:limit:user:1001 0 EX 60
INCR rate:limit:user:1001
count = GET rate:limit:user:1001
if count > 100:
    # 限流
```

### 5.5 排行榜

```bash
# 游戏排行榜
ZADD game:rank 1000 "player:1"
ZINCRBY game:rank 50 "player:1"

# 获取前10名
ZREVRANGE game:rank 0 9 WITHSCORES

# 获取玩家排名
ZREVRANK game:rank "player:1"
```

### 5.6 购物车

```bash
# 添加商品
HSET cart:user:1001 product:1001 2
HSET cart:user:1001 product:1002 1

# 增加数量
HINCRBY cart:user:1001 product:1001 1

# 获取购物车
HGETALL cart:user:1001

# 删除商品
HDEL cart:user:1001 product:1002
```

### 5.7 社交功能

```bash
# 关注
SADD user:A:following "user:B"
SADD user:B:followers "user:A"

# 共同关注
SINTER user:A:following user:B:following

# 推荐关注
SDIFF user:B:following user:A:following

# 粉丝数
SCARD user:A:followers
```

### 5.8 统计分析

```bash
# 网站统计
HSET stats:2025-10-23 pv 10000 uv 5000 orders 200
HINCRBY stats:2025-10-23 pv 1
HINCRBYFLOAT stats:2025-10-23 revenue 99.99

# UV 统计（使用 Set）
SADD uv:2025-10-23 "user:1001"
SCARD uv:2025-10-23
```

---

## 六、性能优化

### 6.1 命令优化

#### 批量操作
```bash
# ✅ 推荐
MSET key1 value1 key2 value2 key3 value3

# ❌ 避免
SET key1 value1
SET key2 value2
SET key3 value3
```

#### Pipeline
```python
# 使用 Pipeline 减少网络往返
pipe = redis.pipeline()
pipe.set('key1', 'value1')
pipe.set('key2', 'value2')
pipe.set('key3', 'value3')
pipe.execute()
```

### 6.2 内存优化

#### 设置过期时间
```bash
# 避免内存溢出
SET cache:key value EX 3600
EXPIRE key 3600
```

#### 使用合适的数据类型
```bash
# ✅ 小对象使用 Hash
HSET user:1001 name "张三" age 25

# ❌ 避免使用多个 String
SET user:1001:name "张三"
SET user:1001:age 25
```

### 6.3 大 Key 处理

```bash
# 避免使用 KEYS *
# ✅ 使用 SCAN
SCAN 0 MATCH pattern COUNT 100

# 避免一次获取大量数据
# ❌ HGETALL big:hash
# ✅ HSCAN big:hash 0 COUNT 100

# ❌ SMEMBERS big:set
# ✅ SSCAN big:set 0 COUNT 100
```

### 6.4 慢查询优化

```bash
# 查看慢查询
SLOWLOG GET 10

# 设置慢查询阈值（微秒）
CONFIG SET slowlog-log-slower-than 10000
```

---

## 七、最佳实践

### 7.1 键命名规范

```bash
# 使用冒号分隔，层次清晰
user:1001:profile
product:category:1:item:1001
cache:user:1001
session:token:abc123
queue:email
lock:order:1001
```

### 7.2 过期时间策略

```bash
# 缓存：设置合理的过期时间
SET cache:user:1001 data EX 3600

# 避免同时过期（加随机值）
expire_time = 3600 + random(0, 300)
SET cache:key data EX expire_time

# Session：根据业务设置
SET session:token data EX 7200
```

### 7.3 数据一致性

```bash
# 缓存更新策略
# 1. 先更新数据库，再删除缓存
UPDATE database
DEL cache:key

# 2. 使用 Lua 脚本保证原子性
EVAL script numkeys key [key ...] arg [arg ...]
```

### 7.4 安全建议

```bash
# 1. 设置密码
CONFIG SET requirepass "your_password"

# 2. 绑定 IP
bind 127.0.0.1

# 3. 禁用危险命令
rename-command FLUSHALL ""
rename-command FLUSHDB ""
rename-command KEYS ""

# 4. 使用 SSL/TLS
```

### 7.5 监控指标

```bash
# 内存使用
INFO memory

# 命令统计
INFO stats

# 客户端连接
INFO clients

# 持久化状态
INFO persistence

# 主从复制
INFO replication
```

---

## 八、常见问题

### Q1: 缓存穿透、击穿、雪崩如何解决？

**缓存穿透**（查询不存在的数据）
```bash
# 解决方案1：缓存空值
if data is None:
    SET cache:key "null" EX 60

# 解决方案2：布隆过滤器
```

**缓存击穿**（热点数据过期）
```bash
# 解决方案：互斥锁
if not exists cache:key:
    if SET lock:key "1" NX EX 10:
        data = get_from_db()
        SET cache:key data EX 3600
        DEL lock:key
```

**缓存雪崩**（大量缓存同时过期）
```bash
# 解决方案：过期时间加随机值
expire_time = 3600 + random(0, 300)
SET cache:key data EX expire_time
```

### Q2: Redis 持久化如何选择？

| 方式 | 优点 | 缺点 | 适用场景 |
|------|------|------|---------|
| **RDB** | 文件小、恢复快 | 可能丢失数据 | 数据备份、灾难恢复 |
| **AOF** | 数据完整性好 | 文件大、恢复慢 | 数据安全性要求高 |
| **混合** | 兼顾两者优点 | 配置复杂 | 生产环境推荐 |

### Q3: 如何保证 Redis 高可用？

```
1. 主从复制（读写分离）
2. 哨兵模式（自动故障转移）
3. Redis Cluster（分布式集群）
```

### Q4: String 和 Hash 如何选择？

```bash
# 使用 String：
- 简单的键值对
- 需要设置单个字段过期时间
- 数据量小

# 使用 Hash：
- 存储对象
- 需要单独修改字段
- 节省内存
```

### Q5: List 和 Set 如何选择？

```bash
# 使用 List：
- 需要保持顺序
- 允许重复元素
- 实现队列或栈

# 使用 Set：
- 需要去重
- 需要集合运算
- 不关心顺序
```

---

## 九、参考资料

### 官方文档
- [Redis 官网](https://redis.io/)
- [Redis 命令参考](https://redis.io/commands)
- [Redis 中文文档](http://www.redis.cn/)

### 学习资源
- Redis 设计与实现
- Redis 深度历险
- Redis 开发与运维

### 工具推荐
- **Redis Desktop Manager** - 图形化管理工具
- **redis-cli** - 命令行工具
- **RedisInsight** - 官方可视化工具

---

## 十、快速参考卡片

### 数据类型速记

```
String  → 缓存、计数器、分布式锁
Hash    → 对象存储、购物车
List    → 消息队列、最新列表、时间线
Set     → 标签、共同好友、去重、抽奖
Sorted Set → 排行榜、延时队列、优先级队列
```

### 时间复杂度速记

```
O(1)     → SET, GET, HSET, HGET, SADD, SISMEMBER
O(log N) → ZADD, ZREM, ZSCORE
O(N)     → KEYS, SMEMBERS, HGETALL, LRANGE
O(N*M)   → SINTER
```

### 命令前缀速记

```
L → List (LPUSH, LPOP, LRANGE)
R → Right (RPUSH, RPOP)
H → Hash (HSET, HGET, HGETALL)
S → Set (SADD, SREM, SMEMBERS)
Z → Sorted Set (ZADD, ZRANGE, ZRANK)
```

---

**文档维护**: 定期更新，保持与 Redis 最新版本同步  
**反馈建议**: 欢迎提出改进意见

---

**© 2025 Redis 完整知识体系 | 版本 1.0**
