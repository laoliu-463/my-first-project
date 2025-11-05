# Redis List（列表）命令详解

## 简介
List 是简单的字符串列表，按照插入顺序排序。可以添加元素到列表的头部（左侧）或尾部（右侧）。

## 特点
- **有序**：按插入顺序排列
- **可重复**：允许重复元素
- **双端操作**：支持从两端插入和弹出
- **底层实现**：quicklist（快速列表，ziplist + linkedlist）
- **最大长度**：2^32 - 1 个元素

---

## 一、插入操作命令

### 1. 左侧插入（头部）

```bash
# 从左侧插入一个或多个元素
LPUSH key value1 value2 value3
LPUSH messages "消息3" "消息2" "消息1"
# 结果顺序：消息1 -> 消息2 -> 消息3

# 示例：
LPUSH tasks "任务1"
LPUSH tasks "任务2" "任务3"
# 列表内容：任务3 -> 任务2 -> 任务1

# 仅当列表存在时，从左侧插入
LPUSHX key value
LPUSHX tasks "任务0"
# 如果 tasks 不存在，不执行任何操作
```

### 2. 右侧插入（尾部）

```bash
# 从右侧插入一个或多个元素
RPUSH key value1 value2 value3
RPUSH messages "消息1" "消息2" "消息3"
# 结果顺序：消息1 -> 消息2 -> 消息3

# 示例：
RPUSH logs "日志1"
RPUSH logs "日志2" "日志3"
# 列表内容：日志1 -> 日志2 -> 日志3

# 仅当列表存在时，从右侧插入
RPUSHX key value
RPUSHX logs "日志4"
```

### 3. 指定位置插入

```bash
# 在指定元素前或后插入
LINSERT key BEFORE|AFTER pivot value

# 在"消息2"前面插入
LINSERT messages BEFORE "消息2" "新消息"
# 结果：消息1 -> 新消息 -> 消息2 -> 消息3

# 在"消息2"后面插入
LINSERT messages AFTER "消息2" "另一条消息"
# 结果：消息1 -> 消息2 -> 另一条消息 -> 消息3

# 返回值：
# -1：pivot 不存在
# 0：列表不存在
# >0：插入后列表长度
```

---

## 二、弹出操作命令

### 1. 非阻塞弹出

```bash
# 从左侧弹出元素
LPOP key [count]
LPOP messages
# 返回并删除最左侧的元素

# 从左侧弹出多个元素（Redis 6.2+）
LPOP messages 2
# 返回并删除最左侧的2个元素

# 从右侧弹出元素
RPOP key [count]
RPOP messages
# 返回并删除最右侧的元素

# 从右侧弹出多个元素
RPOP messages 2
```

### 2. 阻塞弹出

```bash
# 从左侧阻塞弹出（用于消息队列）
BLPOP key1 key2 key3 timeout
BLPOP queue:tasks 30
# 如果列表为空，阻塞等待30秒，直到有元素或超时

# 从右侧阻塞弹出
BRPOP key1 key2 key3 timeout
BRPOP queue:tasks 30

# 示例：消息队列消费者
BLPOP queue:email queue:sms 0
# timeout=0 表示永久阻塞，直到有元素

# 多个队列优先级
BLPOP queue:high queue:medium queue:low 10
# 按顺序检查队列，返回第一个非空队列的元素
```

### 3. 弹出并推入

```bash
# 从源列表右侧弹出，推入目标列表左侧
RPOPLPUSH source destination
RPOPLPUSH queue:todo queue:doing
# 原子操作，常用于任务队列

# 阻塞版本
BRPOPLPUSH source destination timeout
BRPOPLPUSH queue:todo queue:doing 30

# 示例：任务处理流程
RPOPLPUSH tasks:pending tasks:processing
# 将待处理任务移到处理中队列

# Redis 6.2+ 新命令
LMOVE source destination LEFT|RIGHT LEFT|RIGHT
LMOVE tasks:pending tasks:processing RIGHT LEFT
# 更灵活的移动方向

BLMOVE source destination LEFT|RIGHT LEFT|RIGHT timeout
BLMOVE tasks:pending tasks:processing RIGHT LEFT 30
```

---

## 三、查询操作命令

### 1. 获取元素

```bash
# 获取指定范围的元素
LRANGE key start stop
LRANGE messages 0 -1    # 获取所有元素
LRANGE messages 0 9     # 获取前10个元素
LRANGE messages -10 -1  # 获取最后10个元素
LRANGE messages 0 2     # 获取前3个元素

# 获取指定索引的元素
LINDEX key index
LINDEX messages 0       # 获取第一个元素
LINDEX messages -1      # 获取最后一个元素
LINDEX messages 5       # 获取第6个元素

# 获取列表长度
LLEN key
LLEN messages
# 返回列表元素数量
```

### 2. 查找元素

```bash
# 获取元素在列表中的位置（Redis 6.0.6+）
LPOS key element [RANK rank] [COUNT num] [MAXLEN len]

# 查找第一个匹配的元素位置
LPOS messages "消息1"
# 返回：0

# 查找第二个匹配的元素位置
LPOS messages "消息1" RANK 2

# 查找所有匹配的元素位置
LPOS messages "消息1" COUNT 0

# 限制搜索范围
LPOS messages "消息1" MAXLEN 100
```

---

## 四、修改操作命令

### 1. 设置元素

```bash
# 设置指定索引位置的元素值
LSET key index value
LSET messages 0 "新消息"
# 将第一个元素设置为"新消息"

LSET messages -1 "最后一条消息"
# 将最后一个元素设置为"最后一条消息"

# 注意：索引必须存在，否则报错
```

### 2. 删除元素

```bash
# 删除指定数量的元素
LREM key count value

# count > 0：从左到右删除 count 个值为 value 的元素
LREM messages 2 "消息1"
# 从左到右删除2个"消息1"

# count < 0：从右到左删除 |count| 个值为 value 的元素
LREM messages -1 "消息1"
# 从右到左删除1个"消息1"

# count = 0：删除所有值为 value 的元素
LREM messages 0 "消息1"
# 删除所有"消息1"

# 返回值：实际删除的元素数量
```

### 3. 修剪列表

```bash
# 保留指定范围的元素，删除其他元素
LTRIM key start stop

# 只保留前100个元素
LTRIM messages 0 99

# 只保留最新的10个元素
LTRIM messages -10 -1

# 清空列表
LTRIM messages 1 0

# 示例：保持最新1000条日志
RPUSH logs "新日志"
LTRIM logs -1000 -1
```

---

## 五、实际应用场景

### 1. 消息队列（简单队列）

```bash
# 生产者：从右侧推入消息
RPUSH queue:email "发送邮件给user1"
RPUSH queue:email "发送邮件给user2"
RPUSH queue:email "发送邮件给user3"

# 消费者：从左侧阻塞弹出消息
BLPOP queue:email 30
# 返回：1) "queue:email" 2) "发送邮件给user1"

# 批量消费
LPOP queue:email 5
# 一次处理5条消息
```

### 2. 最新列表（文章、评论）

```bash
# 发布新文章（插入到头部）
LPUSH articles:latest "article:1001"
LPUSH articles:latest "article:1002"
LPUSH articles:latest "article:1003"

# 获取最新10篇文章
LRANGE articles:latest 0 9

# 保持列表只有100篇文章
LTRIM articles:latest 0 99

# 获取文章总数
LLEN articles:latest
```

### 3. 时间线（微博、朋友圈）

```bash
# 用户发布动态
LPUSH timeline:user:1001 "post:5001"
LPUSH timeline:user:1001 "post:5002"

# 获取用户最新20条动态
LRANGE timeline:user:1001 0 19

# 分页获取（每页10条）
# 第1页
LRANGE timeline:user:1001 0 9
# 第2页
LRANGE timeline:user:1001 10 19
# 第3页
LRANGE timeline:user:1001 20 29
```

### 4. 任务队列（可靠队列）

```bash
# 添加任务到待处理队列
RPUSH tasks:pending "task:1001"
RPUSH tasks:pending "task:1002"

# 工作进程：将任务从待处理移到处理中
RPOPLPUSH tasks:pending tasks:processing
# 返回：task:1001

# 任务处理完成后，从处理中队列删除
LREM tasks:processing 1 "task:1001"

# 任务处理失败，重新放回待处理队列
RPOPLPUSH tasks:processing tasks:pending

# 查看正在处理的任务
LRANGE tasks:processing 0 -1
```

### 5. 排行榜（简单版）

```bash
# 记录用户得分（按时间顺序）
RPUSH scores:game:1 "user:1001:100"
RPUSH scores:game:1 "user:1002:95"
RPUSH scores:game:1 "user:1003:120"

# 获取最新10个得分
LRANGE scores:game:1 -10 -1

# 注意：List 不适合复杂排行榜，建议使用 Sorted Set
```

### 6. 日志记录

```bash
# 记录操作日志
RPUSH logs:user:1001 "2025-10-23 19:00:00 登录"
RPUSH logs:user:1001 "2025-10-23 19:05:00 下单"
RPUSH logs:user:1001 "2025-10-23 19:10:00 支付"

# 获取最近100条日志
LRANGE logs:user:1001 -100 -1

# 保持最新1000条日志
LTRIM logs:user:1001 -1000 -1

# 获取日志总数
LLEN logs:user:1001
```

### 7. 栈和队列实现

```bash
# 栈（LIFO - 后进先出）
LPUSH stack "元素1"
LPUSH stack "元素2"
LPUSH stack "元素3"
LPOP stack  # 返回：元素3

# 队列（FIFO - 先进先出）
RPUSH queue "元素1"
RPUSH queue "元素2"
RPUSH queue "元素3"
LPOP queue  # 返回：元素1

# 双端队列（Deque）
LPUSH deque "左侧元素"
RPUSH deque "右侧元素"
LPOP deque  # 从左侧弹出
RPOP deque  # 从右侧弹出
```

---

## 六、性能优化建议

### 1. 命令选择

```bash
# ✅ 推荐：批量操作
RPUSH logs "log1" "log2" "log3"

# ❌ 避免：多次单个操作
RPUSH logs "log1"
RPUSH logs "log2"
RPUSH logs "log3"

# ✅ 推荐：使用 LRANGE 获取范围
LRANGE messages 0 99

# ❌ 避免：循环使用 LINDEX
for i in range(100):
    LINDEX messages i
```

### 2. 列表大小控制

```bash
# 定期修剪列表，避免无限增长
RPUSH logs "新日志"
LTRIM logs -1000 -1  # 只保留最新1000条

# 或者设置过期时间
RPUSH temp:list "临时数据"
EXPIRE temp:list 3600  # 1小时后过期
```

### 3. 阻塞操作使用

```bash
# ✅ 推荐：设置合理的超时时间
BLPOP queue:tasks 30

# ❌ 避免：永久阻塞（除非确实需要）
BLPOP queue:tasks 0

# ✅ 推荐：多个队列按优先级处理
BLPOP queue:high queue:medium queue:low 10
```

### 4. 大列表处理

```bash
# 对于大列表，分批获取
# ❌ 避免
LRANGE big:list 0 -1  # 一次获取所有元素

# ✅ 推荐
LRANGE big:list 0 999     # 第1批
LRANGE big:list 1000 1999 # 第2批
LRANGE big:list 2000 2999 # 第3批
```

---

## 七、注意事项

### 1. 索引范围

```bash
# 正数索引：从0开始
# 0 = 第1个元素
# 1 = 第2个元素

# 负数索引：从-1开始
# -1 = 最后1个元素
# -2 = 倒数第2个元素

# 超出范围不会报错
LRANGE messages 0 1000  # 如果只有10个元素，返回10个
```

### 2. 性能考虑

```bash
# O(1) 操作：头尾插入和弹出
LPUSH, RPUSH, LPOP, RPOP

# O(N) 操作：中间插入、删除、查找
LINSERT, LREM, LINDEX (中间位置)

# O(N) 操作：范围查询
LRANGE
```

### 3. 内存优化

```bash
# 配置项（redis.conf）
list-max-ziplist-size -2
# -1: 每个节点最多4KB
# -2: 每个节点最多8KB（默认）
# -3: 每个节点最多16KB
# -4: 每个节点最多32KB
# -5: 每个节点最多64KB

list-compress-depth 0
# 0: 不压缩（默认）
# 1: 压缩除了头尾节点
# 2: 压缩除了头尾各2个节点
```

### 4. 原子性

```bash
# 单个命令是原子的
LPUSH queue "task1"

# 多个命令不是原子的，需要使用 Lua 脚本或事务
MULTI
RPOPLPUSH source dest
LREM dest 1 "value"
EXEC
```

---

## 八、命令对比

| 命令 | 说明 | 返回值 | 时间复杂度 |
|------|------|--------|-----------|
| LPUSH | 左侧插入 | 列表长度 | O(1) |
| RPUSH | 右侧插入 | 列表长度 | O(1) |
| LPOP | 左侧弹出 | 弹出的元素 | O(1) |
| RPOP | 右侧弹出 | 弹出的元素 | O(1) |
| BLPOP | 阻塞左侧弹出 | 键名和元素 | O(1) |
| BRPOP | 阻塞右侧弹出 | 键名和元素 | O(1) |
| LRANGE | 范围查询 | 元素数组 | O(S+N) |
| LINDEX | 索引查询 | 元素值 | O(N) |
| LLEN | 获取长度 | 长度 | O(1) |
| LINSERT | 插入元素 | 列表长度 | O(N) |
| LREM | 删除元素 | 删除数量 | O(N) |
| LSET | 设置元素 | OK | O(N) |
| LTRIM | 修剪列表 | OK | O(N) |
| RPOPLPUSH | 弹出并推入 | 元素值 | O(1) |

**注**：
- S = start 偏移量
- N = 列表长度或操作元素数量

---

## 九、最佳实践

### 1. 命名规范

```bash
# 清晰的命名
queue:email           # 邮件队列
queue:sms             # 短信队列
articles:latest       # 最新文章
timeline:user:1001    # 用户时间线
logs:user:1001        # 用户日志
tasks:pending         # 待处理任务
tasks:processing      # 处理中任务
```

### 2. 消息队列模式

```bash
# 简单队列（不可靠）
RPUSH queue "message"
LPOP queue

# 可靠队列（使用备份队列）
RPOPLPUSH queue:main queue:backup
# 处理成功后删除
LREM queue:backup 1 "message"
# 处理失败后重试
RPOPLPUSH queue:backup queue:main
```

### 3. 分页查询

```bash
# 计算分页参数
page_size = 10
page = 2
start = (page - 1) * page_size  # 10
stop = start + page_size - 1     # 19

LRANGE articles:latest 10 19
```

### 4. 限制列表大小

```bash
# 方法1：使用 LTRIM
RPUSH logs "新日志"
LTRIM logs -1000 -1

# 方法2：检查长度后插入
len = LLEN logs
if len >= 1000:
    LPOP logs
RPUSH logs "新日志"
```

---

## 十、与其他数据类型对比

| 场景 | List | Set | Sorted Set |
|------|------|-----|-----------|
| 有序性 | ✅ 插入顺序 | ❌ 无序 | ✅ 分数排序 |
| 重复性 | ✅ 可重复 | ❌ 不重复 | ❌ 不重复 |
| 消息队列 | ✅ 推荐 | ❌ 不适合 | ⚠️ 可以 |
| 最新列表 | ✅ 推荐 | ❌ 不适合 | ⚠️ 可以 |
| 排行榜 | ❌ 不适合 | ❌ 不适合 | ✅ 推荐 |
| 去重 | ❌ 不支持 | ✅ 推荐 | ✅ 推荐 |
| 范围查询 | ✅ 支持 | ❌ 不支持 | ✅ 支持 |

---

**文档版本**: 1.0  
**更新日期**: 2025-10-23  
**适用版本**: Redis 5.0+
