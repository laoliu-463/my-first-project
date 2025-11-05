# Redis 常用数据类型详解

## 目录
- [1. String（字符串）](#1-string字符串)
- [2. Hash（哈希）](#2-hash哈希)
- [3. List（列表）](#3-list列表)
- [4. Set（集合）](#4-set集合)
- [5. Sorted Set（有序集合）](#5-sorted-set有序集合)
- [6. 应用场景总结](#6-应用场景总结)

---

## 1. String（字符串）

### 简介
String 是 Redis 最基本的数据类型，一个 key 对应一个 value。String 类型是二进制安全的，可以包含任何数据，比如 jpg 图片或者序列化的对象。

### 特点
- 最大存储 512MB
- 二进制安全
- 可以存储字符串、整数、浮点数

### 常用命令

```bash
# 设置值
SET key value
SET user:1:name "张三"

# 获取值
GET key
GET user:1:name

# 设置并返回旧值
GETSET key value

# 批量设置
MSET key1 value1 key2 value2
MSET user:1:name "张三" user:1:age "25"

# 批量获取
MGET key1 key2
MGET user:1:name user:1:age

# 设置过期时间（秒）
SETEX key seconds value
SETEX session:token 3600 "abc123"

# 仅当 key 不存在时设置
SETNX key value
SETNX lock:order:1001 "locked"

# 追加字符串
APPEND key value
APPEND user:1:name "先生"

# 获取字符串长度
STRLEN key

# 数值操作
INCR key              # 自增 1
INCRBY key increment  # 增加指定值
DECR key              # 自减 1
DECRBY key decrement  # 减少指定值
INCRBYFLOAT key increment  # 增加浮点数

# 示例：计数器
INCR page:view:count
INCRBY user:1:score 10
INCRBYFLOAT product:1:rating 0.5

# 设置过期时间（毫秒）
PSETEX key milliseconds value
PSETEX cache:data 5000 "临时数据"

# 获取子字符串
GETRANGE key start end
SET message "Hello World"
GETRANGE message 0 4      # 返回 "Hello"
GETRANGE message -5 -1    # 返回 "World"

# 替换字符串的一部分
SETRANGE key offset value
SET message "Hello World"
SETRANGE message 6 "Redis"  # 变成 "Hello Redis"

# 获取并设置新值（原子操作）
GETSET key value
GETSET counter 0          # 获取旧值并设置为0

# 同时设置多个键值对（原子操作）
MSETNX key1 value1 key2 value2
MSETNX user:2:name "李四" user:2:age "30"  # 只有所有key都不存在时才设置

# 删除键
DEL key
DEL user:1:name

# 检查键是否存在
EXISTS key
EXISTS user:1:name

# 设置键的过期时间
EXPIRE key seconds
EXPIRE session:token 3600

# 设置键的过期时间（毫秒）
PEXPIRE key milliseconds
PEXPIRE cache:data 5000

# 设置键的过期时间戳（秒）
EXPIREAT key timestamp
EXPIREAT session:token 1698048000

# 设置键的过期时间戳（毫秒）
PEXPIREAT key milliseconds-timestamp

# 查看键的剩余生存时间（秒）
TTL key
TTL session:token

# 查看键的剩余生存时间（毫秒）
PTTL key
PTTL cache:data

# 移除键的过期时间（设为永久）
PERSIST key
PERSIST user:1:name

# 重命名键
RENAME key newkey
RENAME old:key new:key

# 仅当新键不存在时重命名
RENAMENX key newkey

# 返回键的数据类型
TYPE key
TYPE user:1:name
```

### 高级用法示例

```bash
# 1. 分布式锁（推荐使用 SET 的 NX 和 EX 选项）
SET lock:order:1001 "uuid-123" NX EX 30
# NX: 仅当键不存在时设置
# EX: 设置过期时间（秒）
# PX: 设置过期时间（毫秒）

# 2. 计数器限流
SET rate:limit:user:1001 0 EX 60
INCR rate:limit:user:1001
GET rate:limit:user:1001  # 检查是否超过限制

# 3. 缓存对象（JSON 格式）
SET cache:user:1001 '{"name":"张三","age":25,"email":"zhangsan@example.com"}' EX 3600

# 4. 位操作（用于统计）
SETBIT online:users 1001 1    # 标记用户1001在线
GETBIT online:users 1001      # 检查用户1001是否在线
BITCOUNT online:users         # 统计在线用户数

# 5. 原子性操作（库存扣减）
SET product:1001:stock 100
DECRBY product:1001:stock 1   # 扣减库存
GET product:1001:stock        # 检查剩余库存
```

### 应用场景
1. **缓存**：缓存用户信息、商品信息等
2. **计数器**：点赞数、浏览量、库存数量
3. **分布式锁**：使用 SETNX 实现
4. **Session 共享**：存储用户会话信息
5. **限流**：配合过期时间实现接口限流

---

## 2. Hash（哈希）

### 简介
Hash 是一个 string 类型的 field 和 value 的映射表，特别适合用于存储对象。

### 特点
- 适合存储对象
- 可以单独修改某个字段
- 节省内存空间

### 常用命令

```bash
# 设置单个字段
HSET key field value
HSET user:1 name "张三"
HSET user:1 age 25

# 获取单个字段
HGET key field
HGET user:1 name

# 批量设置
HMSET key field1 value1 field2 value2
HMSET user:1 name "张三" age 25 email "zhangsan@example.com"

# 批量获取
HMGET key field1 field2
HMGET user:1 name age

# 获取所有字段和值
HGETALL key
HGETALL user:1

# 获取所有字段名
HKEYS key
HKEYS user:1

# 获取所有值
HVALS key
HVALS user:1

# 判断字段是否存在
HEXISTS key field
HEXISTS user:1 email

# 删除字段
HDEL key field1 field2
HDEL user:1 email

# 获取字段数量
HLEN key
HLEN user:1

# 字段值增加
HINCRBY key field increment
HINCRBY user:1 age 1
HINCRBY product:1001 stock -1

# 仅当字段不存在时设置
HSETNX key field value
```

### 应用场景
1. **用户信息存储**：存储用户详细信息
2. **商品信息**：存储商品属性
3. **购物车**：field 为商品 ID，value 为数量
4. **对象缓存**：缓存复杂对象

### 示例：购物车

```bash
# 添加商品到购物车
HSET cart:user:1001 product:1 2    # 商品1，数量2
HSET cart:user:1001 product:2 1    # 商品2，数量1

# 增加商品数量
HINCRBY cart:user:1001 product:1 1

# 获取购物车所有商品
HGETALL cart:user:1001

# 删除商品
HDEL cart:user:1001 product:2
```

---

## 3. List（列表）

### 简介
List 是简单的字符串列表，按照插入顺序排序。可以添加元素到列表的头部或尾部。

### 特点
- 有序
- 可重复
- 支持双端操作
- 底层是链表实现

### 常用命令

```bash
# 左侧插入（头部）
LPUSH key value1 value2
LPUSH message:queue "消息1" "消息2"

# 右侧插入（尾部）
RPUSH key value1 value2
RPUSH message:queue "消息3"

# 左侧弹出
LPOP key
LPOP message:queue

# 右侧弹出
RPOP key
RPOP message:queue

# 阻塞式弹出（用于消息队列）
BLPOP key timeout
BLPOP message:queue 30

BRPOP key timeout
BRPOP message:queue 30

# 获取列表长度
LLEN key
LLEN message:queue

# 获取指定范围元素
LRANGE key start stop
LRANGE message:queue 0 -1    # 获取所有
LRANGE message:queue 0 9     # 获取前10条

# 获取指定索引元素
LINDEX key index
LINDEX message:queue 0

# 设置指定索引元素
LSET key index value
LSET message:queue 0 "新消息"

# 在指定元素前/后插入
LINSERT key BEFORE|AFTER pivot value
LINSERT message:queue BEFORE "消息1" "新消息"

# 删除指定元素
LREM key count value
LREM message:queue 1 "消息1"  # 删除1个"消息1"

# 保留指定范围元素
LTRIM key start stop
LTRIM message:queue 0 99      # 只保留前100条
```

### 应用场景
1. **消息队列**：LPUSH + BRPOP 实现
2. **最新列表**：文章列表、评论列表
3. **排行榜**：配合 LRANGE 获取 Top N
4. **时间线**：微博、朋友圈
5. **任务队列**：异步任务处理

### 示例：最新文章列表

```bash
# 发布新文章（插入到头部）
LPUSH articles:latest "文章ID:1001"

# 获取最新10篇文章
LRANGE articles:latest 0 9

# 保持列表只有100篇文章
LTRIM articles:latest 0 99
```

---

## 4. Set（集合）

### 简介
Set 是 string 类型的无序集合，集合成员是唯一的。

### 特点
- 无序
- 不重复
- 支持集合运算（交集、并集、差集）

### 常用命令

```bash
# 添加元素
SADD key member1 member2
SADD tags:article:1 "Java" "Redis" "MySQL"

# 获取所有元素
SMEMBERS key
SMEMBERS tags:article:1

# 判断元素是否存在
SISMEMBER key member
SISMEMBER tags:article:1 "Java"

# 获取集合元素数量
SCARD key
SCARD tags:article:1

# 删除元素
SREM key member1 member2
SREM tags:article:1 "MySQL"

# 随机获取元素
SRANDMEMBER key count
SRANDMEMBER tags:article:1 2

# 随机弹出元素
SPOP key count
SPOP tags:article:1 1

# 移动元素到另一个集合
SMOVE source destination member

# 集合运算
# 交集
SINTER key1 key2
SINTER tags:article:1 tags:article:2

# 并集
SUNION key1 key2
SUNION tags:article:1 tags:article:2

# 差集
SDIFF key1 key2
SDIFF tags:article:1 tags:article:2

# 交集并存储
SINTERSTORE destination key1 key2

# 并集并存储
SUNIONSTORE destination key1 key2

# 差集并存储
SDIFFSTORE destination key1 key2
```

### 应用场景
1. **标签系统**：文章标签、商品标签
2. **共同好友**：使用交集运算
3. **推荐系统**：基于标签的推荐
4. **去重**：利用集合的唯一性
5. **抽奖系统**：使用 SPOP 随机抽取
6. **点赞/收藏**：记录用户行为

### 示例：共同关注

```bash
# 用户A关注的人
SADD user:A:following "user:1" "user:2" "user:3"

# 用户B关注的人
SADD user:B:following "user:2" "user:3" "user:4"

# 查找共同关注
SINTER user:A:following user:B:following

# 查找A关注但B未关注的人
SDIFF user:A:following user:B:following
```

---

## 5. Sorted Set（有序集合）

### 简介
Sorted Set 是 Set 的升级版，每个元素都会关联一个 double 类型的分数（score），Redis 通过分数为集合中的成员进行排序。

### 特点
- 有序
- 不重复
- 每个元素关联一个分数
- 按分数排序

### 常用命令

```bash
# 添加元素
ZADD key score1 member1 score2 member2
ZADD rank:score 100 "user:1" 95 "user:2" 88 "user:3"

# 获取元素分数
ZSCORE key member
ZSCORE rank:score "user:1"

# 增加元素分数
ZINCRBY key increment member
ZINCRBY rank:score 5 "user:1"

# 获取元素排名（从小到大）
ZRANK key member
ZRANK rank:score "user:1"

# 获取元素排名（从大到小）
ZREVRANK key member
ZREVRANK rank:score "user:1"

# 获取指定范围元素（按分数从小到大）
ZRANGE key start stop [WITHSCORES]
ZRANGE rank:score 0 9 WITHSCORES

# 获取指定范围元素（按分数从大到小）
ZREVRANGE key start stop [WITHSCORES]
ZREVRANGE rank:score 0 9 WITHSCORES

# 按分数范围获取元素
ZRANGEBYSCORE key min max [WITHSCORES] [LIMIT offset count]
ZRANGEBYSCORE rank:score 90 100 WITHSCORES

# 按分数范围获取元素（从大到小）
ZREVRANGEBYSCORE key max min [WITHSCORES]
ZREVRANGEBYSCORE rank:score 100 90 WITHSCORES

# 获取集合元素数量
ZCARD key
ZCARD rank:score

# 获取指定分数范围内的元素数量
ZCOUNT key min max
ZCOUNT rank:score 90 100

# 删除元素
ZREM key member1 member2
ZREM rank:score "user:1"

# 删除指定排名范围的元素
ZREMRANGEBYRANK key start stop
ZREMRANGEBYRANK rank:score 0 2

# 删除指定分数范围的元素
ZREMRANGEBYSCORE key min max
ZREMRANGEBYSCORE rank:score 0 60
```

### 应用场景
1. **排行榜**：游戏排行、销量排行
2. **延时队列**：使用时间戳作为分数
3. **优先级队列**：任务优先级
4. **热搜榜**：搜索热度排名
5. **带权重的推荐**：根据权重排序

### 示例：游戏排行榜

```bash
# 添加玩家分数
ZADD game:rank 1000 "player:1" 950 "player:2" 1200 "player:3"

# 玩家得分增加
ZINCRBY game:rank 50 "player:1"

# 获取前10名
ZREVRANGE game:rank 0 9 WITHSCORES

# 获取某玩家排名
ZREVRANK game:rank "player:1"

# 获取分数在900-1000之间的玩家
ZRANGEBYSCORE game:rank 900 1000 WITHSCORES

# 获取总人数
ZCARD game:rank
```

---

## 6. 应用场景总结

### 数据类型选择指南

| 数据类型 | 适用场景 | 典型应用 |
|---------|---------|---------|
| **String** | 简单的 key-value 存储 | 缓存、计数器、Session、分布式锁 |
| **Hash** | 对象存储 | 用户信息、商品信息、购物车 |
| **List** | 有序列表 | 消息队列、最新列表、时间线 |
| **Set** | 无序不重复集合 | 标签、共同好友、去重、抽奖 |
| **Sorted Set** | 有序不重复集合 | 排行榜、延时队列、优先级队列 |

### 实际项目中的应用

#### 1. 外卖系统示例

```bash
# 用户信息（Hash）
HMSET user:1001 name "张三" phone "13800138000" address "北京市朝阳区"

# 商家营业状态（String）
SET shop:1:status "营业中"
SETEX shop:1:status 3600 "营业中"  # 1小时后过期

# 菜品分类（List）
LPUSH category:hot "宫保鸡丁" "麻婆豆腐" "鱼香肉丝"

# 用户收藏的商家（Set）
SADD user:1001:favorites "shop:1" "shop:2" "shop:3"

# 菜品销量排行（Sorted Set）
ZADD dish:sales 1000 "dish:1" 800 "dish:2" 1200 "dish:3"
```

#### 2. 缓存策略

```bash
# 缓存用户信息，设置过期时间
SETEX cache:user:1001 3600 '{"name":"张三","age":25}'

# 缓存商品列表
HMSET cache:product:1001 name "iPhone" price "5999" stock "100"
EXPIRE cache:product:1001 1800

# 缓存热门搜索词
ZINCRBY search:hot 1 "外卖"
ZREVRANGE search:hot 0 9  # 获取热搜前10
```

#### 3. 分布式锁

```bash
# 获取锁
SET lock:order:1001 "uuid-123" NX EX 30

# 释放锁（使用 Lua 脚本保证原子性）
if redis.call("get", KEYS[1]) == ARGV[1] then
    return redis.call("del", KEYS[1])
else
    return 0
end
```

### 性能优化建议

1. **合理设置过期时间**：避免内存溢出
2. **使用批量操作**：MGET、MSET、HMGET、HMSET
3. **避免大 key**：单个 key 的 value 不要太大
4. **使用 Pipeline**：减少网络往返次数
5. **选择合适的数据类型**：根据业务场景选择

### 注意事项

1. **内存管理**
   - 设置最大内存限制
   - 配置内存淘汰策略
   - 定期清理过期数据

2. **键命名规范**
   - 使用冒号分隔：`user:1001:profile`
   - 见名知意：`cache:product:1001`
   - 避免过长的键名

3. **安全性**
   - 设置密码
   - 绑定 IP
   - 禁用危险命令（FLUSHALL、FLUSHDB）

---

## 参考资料

- [Redis 官方文档](https://redis.io/documentation)
- [Redis 命令参考](https://redis.io/commands)
- [Redis 最佳实践](https://redis.io/topics/best-practices)

---

**文档版本**: 1.0  
**更新日期**: 2025-10-23  
**适用版本**: Redis 5.0+
