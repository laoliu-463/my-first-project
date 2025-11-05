# Redis Hash（哈希）命令详解

## 简介
Hash 是一个 string 类型的 field 和 value 的映射表，特别适合用于存储对象。

## 特点
- 适合存储对象
- 可以单独修改某个字段
- 节省内存空间
- 每个 Hash 可以存储 2^32 - 1 个键值对

---

## 一、基本操作命令

### 1. 设置字段

```bash
# 设置单个字段
HSET key field value
HSET user:1001 name "张三"
HSET user:1001 age 25

# 设置多个字段（Redis 4.0+，推荐使用）
HSET key field1 value1 field2 value2 field3 value3
HSET user:1001 name "张三" age 25 email "zhangsan@example.com"

# 批量设置（已废弃，建议使用 HSET）
HMSET key field1 value1 field2 value2
HMSET user:1001 name "张三" age 25 city "北京"

# 仅当字段不存在时设置
HSETNX key field value
HSETNX user:1001 phone "13800138000"
# 返回：1（设置成功）或 0（字段已存在）
```

### 2. 获取字段

```bash
# 获取单个字段的值
HGET key field
HGET user:1001 name
# 返回："张三"

# 批量获取多个字段的值
HMGET key field1 field2 field3
HMGET user:1001 name age email
# 返回：1) "张三" 2) "25" 3) "zhangsan@example.com"

# 获取所有字段和值
HGETALL key
HGETALL user:1001
# 返回：1) "name" 2) "张三" 3) "age" 4) "25" 5) "email" 6) "zhangsan@example.com"

# 获取所有字段名
HKEYS key
HKEYS user:1001
# 返回：1) "name" 2) "age" 3) "email"

# 获取所有字段值
HVALS key
HVALS user:1001
# 返回：1) "张三" 2) "25" 3) "zhangsan@example.com"
```

### 3. 查询信息

```bash
# 获取字段数量
HLEN key
HLEN user:1001
# 返回：3

# 判断字段是否存在
HEXISTS key field
HEXISTS user:1001 email
# 返回：1（存在）或 0（不存在）

# 获取字段值的字符串长度
HSTRLEN key field
HSTRLEN user:1001 name
# 返回：6（"张三"的字节长度）
```

---

## 二、数值操作命令

### 1. 整数增减

```bash
# 字段值增加（整数）
HINCRBY key field increment
HINCRBY user:1001 age 1           # 年龄+1
HINCRBY user:1001 score 10        # 积分+10
HINCRBY product:1001 stock -1     # 库存-1

# 示例：
HSET product:1001 stock 100
HINCRBY product:1001 stock -5     # 扣减5个库存
HGET product:1001 stock           # 返回：95
```

### 2. 浮点数增减

```bash
# 字段值增加（浮点数）
HINCRBYFLOAT key field increment
HINCRBYFLOAT product:1001 price 0.5      # 价格+0.5
HINCRBYFLOAT user:1001 balance -10.5     # 余额-10.5
HINCRBYFLOAT product:1001 rating 0.1     # 评分+0.1

# 示例：
HSET user:1001 balance 100.00
HINCRBYFLOAT user:1001 balance -25.50    # 扣款25.50
HGET user:1001 balance                   # 返回：74.5
```

---

## 三、删除操作命令

```bash
# 删除一个或多个字段
HDEL key field1 field2 field3
HDEL user:1001 email
HDEL user:1001 phone address city

# 删除整个哈希表
DEL key
DEL user:1001
```

---

## 四、扫描命令

```bash
# 迭代哈希表中的键值对（用于大数据量）
HSCAN key cursor [MATCH pattern] [COUNT count]

# 示例：
HSCAN user:1001 0 MATCH "addr*" COUNT 10
# 返回：下一个游标和匹配的字段

# 扫描所有字段
HSCAN user:1001 0
# 返回：1) "0" 2) 1) "name" 2) "张三" 3) "age" 4) "25"

# 模糊匹配字段
HSCAN user:1001 0 MATCH "phone*"
# 返回所有以 phone 开头的字段
```

---

## 五、实际应用场景

### 1. 用户信息存储

```bash
# 存储用户完整信息
HSET user:1001 name "张三" age 25 email "zhangsan@example.com" phone "13800138000" city "北京"

# 获取用户信息
HGETALL user:1001

# 更新单个字段
HSET user:1001 city "上海"

# 增加用户积分
HINCRBY user:1001 points 100
```

### 2. 商品信息管理

```bash
# 存储商品信息
HSET product:1001 name "iPhone 15" price 5999 stock 100 category "手机" brand "Apple"

# 查询商品价格和库存
HMGET product:1001 price stock

# 扣减库存
HINCRBY product:1001 stock -1

# 更新价格
HSET product:1001 price 5899
```

### 3. 购物车实现

```bash
# 添加商品到购物车（field=商品ID，value=数量）
HSET cart:user:1001 product:1001 2    # 商品1001，数量2
HSET cart:user:1001 product:1002 1    # 商品1002，数量1
HSET cart:user:1001 product:1003 3    # 商品1003，数量3

# 增加商品数量
HINCRBY cart:user:1001 product:1001 1  # 商品1001数量+1

# 减少商品数量
HINCRBY cart:user:1001 product:1002 -1

# 获取购物车所有商品
HGETALL cart:user:1001

# 获取购物车商品总数
HLEN cart:user:1001

# 删除购物车中的商品
HDEL cart:user:1001 product:1003

# 清空购物车
DEL cart:user:1001
```

### 4. 对象缓存

```bash
# 缓存文章对象
HSET article:1001 title "Redis入门" author "张三" content "..." views 1000 likes 50

# 增加浏览量
HINCRBY article:1001 views 1

# 增加点赞数
HINCRBY article:1001 likes 1

# 获取文章标题和作者
HMGET article:1001 title author
```

### 5. 统计信息

```bash
# 网站统计
HSET stats:2025-10-23 pv 10000 uv 5000 orders 200 revenue 50000

# 增加今日PV
HINCRBY stats:2025-10-23 pv 1

# 增加今日订单数
HINCRBY stats:2025-10-23 orders 1

# 增加今日收入
HINCRBYFLOAT stats:2025-10-23 revenue 99.99

# 获取今日统计
HGETALL stats:2025-10-23
```

---

## 六、性能优化建议

### 1. 使用场景选择

```bash
# ✅ 适合使用 Hash 的场景
- 存储对象（用户、商品、文章等）
- 购物车
- 配置信息
- 统计数据

# ❌ 不适合使用 Hash 的场景
- 需要设置单个字段过期时间（Hash 只能整体过期）
- 需要对字段进行复杂查询
- 字段数量特别少（1-2个，用 String 更好）
```

### 2. 命令选择

```bash
# ✅ 推荐
HSET key field1 value1 field2 value2  # Redis 4.0+ 支持多字段

# ⚠️ 不推荐（已废弃）
HMSET key field1 value1 field2 value2

# ✅ 批量获取
HMGET key field1 field2 field3

# ❌ 避免
HGET key field1
HGET key field2
HGET key field3
```

### 3. 大 Hash 处理

```bash
# 对于大 Hash（字段数超过1000），使用 HSCAN 而不是 HGETALL
HSCAN key 0 COUNT 100

# 避免使用 HGETALL 获取大量数据
# ❌ HGETALL user:1001  （如果字段很多）
# ✅ HMGET user:1001 field1 field2 field3  （只获取需要的字段）
```

---

## 七、注意事项

### 1. 内存使用

```bash
# Hash 在字段数量较少时，使用 ziplist 编码，节省内存
# 配置项：
hash-max-ziplist-entries 512  # 最大字段数
hash-max-ziplist-value 64     # 最大值大小

# 超过阈值后，转换为 hashtable 编码
```

### 2. 过期时间

```bash
# Hash 只能设置整体过期时间，不能单独设置字段过期
HSET user:1001 name "张三" age 25
EXPIRE user:1001 3600  # 整个 Hash 1小时后过期

# 如果需要字段级别的过期，考虑使用多个 String
SET user:1001:name "张三" EX 3600
SET user:1001:age "25" EX 7200
```

### 3. 原子性

```bash
# HINCRBY 是原子操作，适合并发场景
HINCRBY product:1001 stock -1  # 线程安全的库存扣减

# 多个 HSET 不是原子的，如需原子性，使用 Lua 脚本
```

---

## 八、命令对比

| 命令 | 说明 | 返回值 | 时间复杂度 |
|------|------|--------|-----------|
| HSET | 设置字段 | 新增返回1，更新返回0 | O(1) |
| HGET | 获取字段 | 字段值或nil | O(1) |
| HMGET | 批量获取 | 值数组 | O(N) |
| HGETALL | 获取所有 | 字段值数组 | O(N) |
| HDEL | 删除字段 | 删除的字段数 | O(N) |
| HLEN | 字段数量 | 数量 | O(1) |
| HEXISTS | 字段存在 | 1或0 | O(1) |
| HINCRBY | 整数增加 | 增加后的值 | O(1) |
| HINCRBYFLOAT | 浮点增加 | 增加后的值 | O(1) |
| HSCAN | 迭代扫描 | 游标和数据 | O(1) |

---

## 九、最佳实践

### 1. 命名规范

```bash
# 使用冒号分隔，层次清晰
user:1001:profile
product:category:1:item:1001
cart:user:1001
order:2025:10:23:1001
```

### 2. 合理拆分

```bash
# ✅ 好的设计
HSET user:1001:basic name "张三" age 25
HSET user:1001:contact email "..." phone "..."
HSET user:1001:address province "..." city "..."

# ❌ 不好的设计
HSET user:1001 name "张三" age 25 email "..." phone "..." province "..." city "..."
# 字段太多，不便于管理
```

### 3. 配合过期时间

```bash
# 缓存用户信息，1小时过期
HSET cache:user:1001 name "张三" age 25
EXPIRE cache:user:1001 3600
```

---

**文档版本**: 1.0  
**更新日期**: 2025-10-23  
**适用版本**: Redis 5.0+
