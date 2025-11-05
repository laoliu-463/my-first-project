# Redis Set（集合）命令详解

## 简介
Set 是 string 类型的无序集合，集合成员是唯一的，不允许重复。Set 是通过哈希表实现的，所以添加、删除、查找的时间复杂度都是 O(1)。

## 特点
- **无序**：元素没有顺序
- **唯一性**：自动去重，不允许重复元素
- **高效**：添加、删除、查找都是 O(1)
- **集合运算**：支持交集、并集、差集
- **最大元素数**：2^32 - 1 个元素

---

## 一、基本操作命令

### 1. 添加元素

```bash
# 添加一个或多个元素
SADD key member1 member2 member3
SADD tags:article:1 "Java" "Redis" "MySQL"
# 返回：成功添加的元素数量（已存在的元素不计入）

# 示例：
SADD users:online "user:1001"
# 返回：1（成功添加1个元素）

SADD users:online "user:1001"
# 返回：0（元素已存在，未添加）

SADD users:online "user:1002" "user:1003" "user:1004"
# 返回：3（成功添加3个元素）
```

### 2. 删除元素

```bash
# 删除一个或多个元素
SREM key member1 member2 member3
SREM tags:article:1 "MySQL"
# 返回：成功删除的元素数量

# 示例：
SREM users:online "user:1001"
# 返回：1（成功删除1个元素）

SREM users:online "user:9999"
# 返回：0（元素不存在）

SREM users:online "user:1002" "user:1003"
# 返回：2（成功删除2个元素）
```

### 3. 查询元素

```bash
# 获取所有元素
SMEMBERS key
SMEMBERS tags:article:1
# 返回：1) "Java" 2) "Redis" 3) "MySQL"

# 判断元素是否存在
SISMEMBER key member
SISMEMBER tags:article:1 "Java"
# 返回：1（存在）或 0（不存在）

# 获取集合元素数量
SCARD key
SCARD tags:article:1
# 返回：3

# 判断多个元素是否存在（Redis 6.2+）
SMISMEMBER key member1 member2 member3
SMISMEMBER tags:article:1 "Java" "Python" "Redis"
# 返回：1) 1 2) 0 3) 1
```

---

## 二、随机操作命令

### 1. 随机获取元素

```bash
# 随机获取一个元素（不删除）
SRANDMEMBER key
SRANDMEMBER users:online
# 返回：随机一个在线用户

# 随机获取多个元素（不删除）
SRANDMEMBER key count

# count > 0：返回 count 个不重复的元素
SRANDMEMBER users:online 3
# 返回：3个不重复的随机用户

# count < 0：返回 |count| 个元素，可能重复
SRANDMEMBER users:online -5
# 返回：5个随机用户（可能重复）
```

### 2. 随机弹出元素

```bash
# 随机弹出一个元素（删除）
SPOP key
SPOP lottery:users
# 返回并删除一个随机元素

# 随机弹出多个元素（Redis 3.2+）
SPOP key count
SPOP lottery:users 3
# 返回并删除3个随机元素

# 示例：抽奖
SADD lottery:users "user:1001" "user:1002" "user:1003" "user:1004" "user:1005"
SPOP lottery:users 1
# 返回：1) "user:1003"（中奖用户）
```

---

## 三、集合运算命令

### 1. 交集运算

```bash
# 获取多个集合的交集
SINTER key1 key2 key3
SINTER tags:article:1 tags:article:2
# 返回：两篇文章共同的标签

# 示例：共同好友
SADD user:1001:following "user:1" "user:2" "user:3" "user:4"
SADD user:1002:following "user:2" "user:3" "user:5" "user:6"
SINTER user:1001:following user:1002:following
# 返回：1) "user:2" 2) "user:3"（共同关注）

# 将交集结果存储到新集合
SINTERSTORE destination key1 key2 key3
SINTERSTORE common:friends user:1001:following user:1002:following
# 返回：交集元素数量
```

### 2. 并集运算

```bash
# 获取多个集合的并集
SUNION key1 key2 key3
SUNION tags:article:1 tags:article:2
# 返回：两篇文章所有的标签（去重）

# 示例：所有关注的人
SADD user:1001:following "user:1" "user:2" "user:3"
SADD user:1002:following "user:2" "user:3" "user:4"
SUNION user:1001:following user:1002:following
# 返回：1) "user:1" 2) "user:2" 3) "user:3" 4) "user:4"

# 将并集结果存储到新集合
SUNIONSTORE destination key1 key2 key3
SUNIONSTORE all:tags tags:article:1 tags:article:2 tags:article:3
# 返回：并集元素数量
```

### 3. 差集运算

```bash
# 获取多个集合的差集
SDIFF key1 key2 key3
SDIFF tags:article:1 tags:article:2
# 返回：article:1 有但 article:2 没有的标签

# 示例：A关注但B未关注的人
SADD user:1001:following "user:1" "user:2" "user:3" "user:4"
SADD user:1002:following "user:2" "user:3"
SDIFF user:1001:following user:1002:following
# 返回：1) "user:1" 2) "user:4"

# 将差集结果存储到新集合
SDIFFSTORE destination key1 key2 key3
SDIFFSTORE unique:tags tags:article:1 tags:article:2
# 返回：差集元素数量
```

---

## 四、移动操作命令

```bash
# 将元素从一个集合移动到另一个集合
SMOVE source destination member
SMOVE tags:article:1 tags:article:2 "Redis"
# 返回：1（成功）或 0（失败）

# 示例：将用户从待审核移到已通过
SMOVE users:pending users:approved "user:1001"
```

---

## 五、扫描命令

```bash
# 迭代集合中的元素（用于大集合）
SSCAN key cursor [MATCH pattern] [COUNT count]

# 扫描所有元素
SSCAN users:online 0
# 返回：1) "下一个游标" 2) 元素列表

# 模糊匹配元素
SSCAN users:online 0 MATCH "user:100*" COUNT 10
# 返回：匹配 user:100* 的元素

# 示例：分批处理大集合
cursor = 0
while True:
    cursor, data = SSCAN big:set cursor COUNT 100
    # 处理 data
    if cursor == 0:
        break
```

---

## 六、实际应用场景

### 1. 标签系统

```bash
# 为文章添加标签
SADD article:1001:tags "Java" "Redis" "数据库" "后端"
SADD article:1002:tags "Redis" "缓存" "性能优化"
SADD article:1003:tags "Java" "Spring" "微服务"

# 获取文章所有标签
SMEMBERS article:1001:tags

# 查找有"Redis"标签的文章（需要反向索引）
SADD tag:Redis:articles "article:1001" "article:1002"
SMEMBERS tag:Redis:articles

# 查找同时有"Java"和"Redis"标签的文章
SINTER tag:Java:articles tag:Redis:articles
```

### 2. 共同好友/关注

```bash
# 用户A关注的人
SADD user:A:following "user:1" "user:2" "user:3" "user:4" "user:5"

# 用户B关注的人
SADD user:B:following "user:2" "user:3" "user:6" "user:7"

# 查找共同关注
SINTER user:A:following user:B:following
# 返回：1) "user:2" 2) "user:3"

# A关注但B未关注的人
SDIFF user:A:following user:B:following
# 返回：1) "user:1" 2) "user:4" 3) "user:5"

# B关注但A未关注的人（推荐关注）
SDIFF user:B:following user:A:following
# 返回：1) "user:6" 2) "user:7"

# 获取关注数
SCARD user:A:following
# 返回：5

# 判断是否关注
SISMEMBER user:A:following "user:2"
# 返回：1（已关注）
```

### 3. 点赞/收藏功能

```bash
# 用户点赞文章
SADD article:1001:likes "user:1001"
SADD article:1001:likes "user:1002"
SADD article:1001:likes "user:1003"

# 获取点赞数
SCARD article:1001:likes
# 返回：3

# 判断用户是否点赞
SISMEMBER article:1001:likes "user:1001"
# 返回：1（已点赞）

# 取消点赞
SREM article:1001:likes "user:1001"

# 获取所有点赞用户
SMEMBERS article:1001:likes

# 用户收藏的文章
SADD user:1001:favorites "article:1001" "article:1002" "article:1003"
SCARD user:1001:favorites
# 返回：3（收藏了3篇文章）
```

### 4. 抽奖系统

```bash
# 添加参与抽奖的用户
SADD lottery:2025-10-23 "user:1001" "user:1002" "user:1003" "user:1004" "user:1005"

# 查看参与人数
SCARD lottery:2025-10-23
# 返回：5

# 抽取1个一等奖
SPOP lottery:2025-10-23 1
# 返回：1) "user:1003"

# 抽取2个二等奖
SPOP lottery:2025-10-23 2
# 返回：1) "user:1001" 2) "user:1005"

# 查看剩余参与者
SMEMBERS lottery:2025-10-23
# 返回：1) "user:1002" 2) "user:1004"

# 不删除的随机抽取（预览）
SRANDMEMBER lottery:2025-10-23 3
```

### 5. 在线用户统计

```bash
# 用户上线
SADD users:online "user:1001"
SADD users:online "user:1002"
SADD users:online "user:1003"

# 用户下线
SREM users:online "user:1001"

# 获取在线用户数
SCARD users:online
# 返回：2

# 判断用户是否在线
SISMEMBER users:online "user:1002"
# 返回：1（在线）

# 获取所有在线用户
SMEMBERS users:online

# 按时间段统计（使用多个集合）
SADD users:online:2025-10-23:19 "user:1001" "user:1002"
SADD users:online:2025-10-23:20 "user:1002" "user:1003"

# 19点和20点都在线的用户
SINTER users:online:2025-10-23:19 users:online:2025-10-23:20
```

### 6. 去重功能

```bash
# 记录访问过的IP
SADD visited:ips "192.168.1.1"
SADD visited:ips "192.168.1.2"
SADD visited:ips "192.168.1.1"  # 重复，不会添加

# 获取独立访客数（UV）
SCARD visited:ips
# 返回：2

# 记录用户浏览过的商品
SADD user:1001:viewed "product:1001" "product:1002" "product:1003"

# 去重后的浏览记录
SMEMBERS user:1001:viewed
```

### 7. 权限管理

```bash
# 用户拥有的权限
SADD user:1001:permissions "user:read" "user:write" "article:read" "article:write"

# 角色拥有的权限
SADD role:admin:permissions "user:read" "user:write" "user:delete" "article:read" "article:write" "article:delete"
SADD role:editor:permissions "article:read" "article:write"

# 检查用户是否有某权限
SISMEMBER user:1001:permissions "article:write"
# 返回：1（有权限）

# 获取用户所有权限
SMEMBERS user:1001:permissions

# 用户和角色的所有权限（并集）
SUNION user:1001:permissions role:editor:permissions
```

### 8. 推荐系统（基于标签）

```bash
# 用户A喜欢的标签
SADD user:A:interests "Java" "Redis" "MySQL" "Spring"

# 用户B喜欢的标签
SADD user:B:interests "Redis" "MongoDB" "Docker" "Kubernetes"

# 共同兴趣
SINTER user:A:interests user:B:interests
# 返回：1) "Redis"

# 推荐给A的标签（B有但A没有的）
SDIFF user:B:interests user:A:interests
# 返回：1) "MongoDB" 2) "Docker" 3) "Kubernetes"

# 文章标签
SADD article:1001:tags "Java" "Redis" "Spring"
SADD article:1002:tags "Redis" "Docker" "Kubernetes"

# 推荐文章（标签匹配度）
SINTER user:A:interests article:1001:tags
# 返回：3个匹配（Java, Redis, Spring）

SINTER user:A:interests article:1002:tags
# 返回：1个匹配（Redis）
```

---

## 七、性能优化建议

### 1. 命令选择

```bash
# ✅ 推荐：批量添加
SADD tags "tag1" "tag2" "tag3"

# ❌ 避免：多次单个添加
SADD tags "tag1"
SADD tags "tag2"
SADD tags "tag3"

# ✅ 推荐：使用 SISMEMBER 判断存在
SISMEMBER tags "tag1"

# ❌ 避免：获取所有元素再判断
members = SMEMBERS tags
if "tag1" in members:
    # ...
```

### 2. 大集合处理

```bash
# 对于大集合，使用 SSCAN 而不是 SMEMBERS
# ❌ 避免
SMEMBERS big:set  # 一次返回所有元素，可能阻塞

# ✅ 推荐
SSCAN big:set 0 COUNT 100  # 分批获取

# 示例：分批处理
cursor = 0
while True:
    cursor, members = SSCAN big:set cursor COUNT 1000
    # 处理 members
    if cursor == 0:
        break
```

### 3. 集合运算优化

```bash
# 对于频繁的集合运算，考虑缓存结果
# 计算并缓存共同好友
SINTERSTORE cache:common:A:B user:A:following user:B:following
EXPIRE cache:common:A:B 3600  # 缓存1小时

# 使用缓存
SMEMBERS cache:common:A:B
```

### 4. 内存优化

```bash
# 配置项（redis.conf）
set-max-intset-entries 512
# 当集合元素都是整数且数量不超过512时，使用 intset 编码（节省内存）
# 超过后转换为 hashtable 编码

# 示例：整数集合（内存优化）
SADD user:ids 1001 1002 1003  # 使用 intset
SADD user:ids "user:1001"     # 转换为 hashtable
```

---

## 八、注意事项

### 1. 无序性

```bash
# Set 是无序的，每次 SMEMBERS 返回的顺序可能不同
SADD myset "a" "b" "c"
SMEMBERS myset
# 可能返回：1) "c" 2) "a" 3) "b"
# 或者：1) "b" 2) "c" 3) "a"

# 如果需要有序，使用 Sorted Set
```

### 2. 唯一性

```bash
# Set 自动去重
SADD myset "a" "a" "a"
SCARD myset
# 返回：1（只有一个元素）
```

### 3. 集合运算性能

```bash
# 集合运算的时间复杂度
SINTER: O(N*M)  # N是最小集合的元素数，M是集合数量
SUNION: O(N)    # N是所有集合的元素总数
SDIFF: O(N)     # N是所有集合的元素总数

# 对于大集合，运算可能耗时
# 建议：
# 1. 使用 *STORE 命令异步计算
# 2. 在业务低峰期计算
# 3. 缓存计算结果
```

### 4. 内存使用

```bash
# Set 占用内存较多，注意控制集合大小
# 对于大量小集合，考虑使用 Hash 或其他数据结构

# 示例：用户标签
# ❌ 不推荐（每个用户一个 Set）
SADD user:1001:tags "tag1" "tag2"
SADD user:1002:tags "tag3" "tag4"
# ... 100万个用户 = 100万个 Set

# ✅ 推荐（使用 Hash 或反向索引）
HSET user:1001 tags "tag1,tag2"
SADD tag:tag1:users "user:1001"
```

---

## 九、命令对比

| 命令 | 说明 | 返回值 | 时间复杂度 |
|------|------|--------|-----------|
| SADD | 添加元素 | 成功添加的数量 | O(N) |
| SREM | 删除元素 | 成功删除的数量 | O(N) |
| SMEMBERS | 获取所有元素 | 元素数组 | O(N) |
| SISMEMBER | 判断存在 | 1或0 | O(1) |
| SCARD | 获取数量 | 元素数量 | O(1) |
| SPOP | 随机弹出 | 元素值 | O(1) |
| SRANDMEMBER | 随机获取 | 元素值 | O(N) |
| SINTER | 交集 | 元素数组 | O(N*M) |
| SUNION | 并集 | 元素数组 | O(N) |
| SDIFF | 差集 | 元素数组 | O(N) |
| SMOVE | 移动元素 | 1或0 | O(1) |
| SSCAN | 迭代扫描 | 游标和数据 | O(1) |

**注**：
- N = 元素数量
- M = 集合数量

---

## 十、最佳实践

### 1. 命名规范

```bash
# 清晰的命名
user:1001:following       # 用户关注列表
user:1001:followers       # 用户粉丝列表
article:1001:likes        # 文章点赞用户
article:1001:tags         # 文章标签
tag:Java:articles         # 标签对应的文章（反向索引）
users:online              # 在线用户
lottery:2025-10-23        # 抽奖参与者
```

### 2. 双向关系维护

```bash
# 用户A关注用户B
SADD user:A:following "user:B"  # A的关注列表
SADD user:B:followers "user:A"  # B的粉丝列表

# 用户A取消关注用户B
SREM user:A:following "user:B"
SREM user:B:followers "user:A"

# 使用 Lua 脚本保证原子性
```

### 3. 反向索引

```bash
# 正向索引：文章 -> 标签
SADD article:1001:tags "Java" "Redis"

# 反向索引：标签 -> 文章
SADD tag:Java:articles "article:1001"
SADD tag:Redis:articles "article:1001"

# 查找有某标签的文章
SMEMBERS tag:Java:articles
```

### 4. 缓存集合运算结果

```bash
# 频繁查询的集合运算，缓存结果
SINTERSTORE cache:common:A:B user:A:following user:B:following
EXPIRE cache:common:A:B 3600

# 下次查询直接使用缓存
EXISTS cache:common:A:B
if exists:
    SMEMBERS cache:common:A:B
else:
    # 重新计算
```

---

## 十一、与其他数据类型对比

| 场景 | Set | List | Sorted Set | Hash |
|------|-----|------|-----------|------|
| 去重 | ✅ 自动去重 | ❌ 可重复 | ✅ 自动去重 | ❌ 不适用 |
| 有序性 | ❌ 无序 | ✅ 有序 | ✅ 有序 | ❌ 无序 |
| 集合运算 | ✅ 支持 | ❌ 不支持 | ⚠️ 部分支持 | ❌ 不支持 |
| 随机获取 | ✅ 支持 | ❌ 不支持 | ❌ 不支持 | ❌ 不支持 |
| 标签系统 | ✅ 推荐 | ❌ 不适合 | ⚠️ 可以 | ❌ 不适合 |
| 共同好友 | ✅ 推荐 | ❌ 不适合 | ❌ 不适合 | ❌ 不适合 |
| 点赞收藏 | ✅ 推荐 | ❌ 不适合 | ⚠️ 可以 | ❌ 不适合 |
| 抽奖 | ✅ 推荐 | ⚠️ 可以 | ❌ 不适合 | ❌ 不适合 |

---

## 十二、常见问题

### Q1: Set 和 List 如何选择？

```bash
# 使用 Set 的场景：
- 需要去重
- 需要集合运算（交集、并集、差集）
- 不关心顺序
- 需要快速判断元素是否存在

# 使用 List 的场景：
- 需要保持顺序
- 允许重复元素
- 需要按索引访问
- 实现队列或栈
```

### Q2: 如何实现排序的 Set？

```bash
# 使用 Sorted Set
ZADD sorted:set 1 "member1"
ZADD sorted:set 2 "member2"
ZADD sorted:set 3 "member3"

# 或者获取 Set 后在应用层排序
members = SMEMBERS myset
sorted_members = sorted(members)
```

### Q3: 如何统计多个集合的交集数量？

```bash
# 方法1：计算交集后获取数量
SINTERSTORE temp:result set1 set2 set3
SCARD temp:result
DEL temp:result

# 方法2：使用 Lua 脚本
# 避免创建临时集合
```

---

**文档版本**: 1.0  
**更新日期**: 2025-10-23  
**适用版本**: Redis 5.0+
