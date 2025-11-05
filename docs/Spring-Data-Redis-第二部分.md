# Spring Data Redis 完整指南（第二部分）

> 接续：[Spring Data Redis 完整指南（第一部分）](Spring-Data-Redis-第一部分.md)

---

## 📚 目录

- [六、List 操作](#六list-操作)
- [七、Set 操作](#七set-操作)
- [八、Sorted Set 操作](#八sorted-set-操作)
- [九、通用操作](#九通用操作)
- [十、实战应用场景](#十实战应用场景)

---

## 六、List 操作

### 6.1 List 操作方法

```java
@Service
public class RedisListService {
    
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    
    /**
     * 左侧推入
     */
    public Long leftPush(String key, Object value) {
        return redisTemplate.opsForList().leftPush(key, value);
    }
    
    /**
     * 左侧推入多个
     */
    public Long leftPushAll(String key, Object... values) {
        return redisTemplate.opsForList().leftPushAll(key, values);
    }
    
    /**
     * 右侧推入
     */
    public Long rightPush(String key, Object value) {
        return redisTemplate.opsForList().rightPush(key, value);
    }
    
    /**
     * 右侧推入多个
     */
    public Long rightPushAll(String key, Object... values) {
        return redisTemplate.opsForList().rightPushAll(key, values);
    }
    
    /**
     * 左侧弹出
     */
    public Object leftPop(String key) {
        return redisTemplate.opsForList().leftPop(key);
    }
    
    /**
     * 右侧弹出
     */
    public Object rightPop(String key) {
        return redisTemplate.opsForList().rightPop(key);
    }
    
    /**
     * 阻塞左侧弹出
     */
    public Object blockingLeftPop(String key, long timeout, TimeUnit unit) {
        return redisTemplate.opsForList().leftPop(key, timeout, unit);
    }
    
    /**
     * 获取范围元素
     */
    public List<Object> range(String key, long start, long end) {
        return redisTemplate.opsForList().range(key, start, end);
    }
    
    /**
     * 获取列表长度
     */
    public Long size(String key) {
        return redisTemplate.opsForList().size(key);
    }
    
    /**
     * 根据索引获取元素
     */
    public Object index(String key, long index) {
        return redisTemplate.opsForList().index(key, index);
    }
    
    /**
     * 根据索引设置元素
     */
    public void set(String key, long index, Object value) {
        redisTemplate.opsForList().set(key, index, value);
    }
    
    /**
     * 删除元素
     */
    public Long remove(String key, long count, Object value) {
        return redisTemplate.opsForList().remove(key, count, value);
    }
    
    /**
     * 修剪列表
     */
    public void trim(String key, long start, long end) {
        redisTemplate.opsForList().trim(key, start, end);
    }
}
```

### 6.2 消息队列示例

```java
@Service
public class MessageQueueService {
    
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    
    private static final String QUEUE_KEY = "queue:messages";
    
    /**
     * 生产消息
     */
    public void produce(String message) {
        redisTemplate.opsForList().rightPush(QUEUE_KEY, message);
    }
    
    /**
     * 消费消息（阻塞）
     */
    public String consume(long timeout) {
        Object message = redisTemplate.opsForList()
            .leftPop(QUEUE_KEY, timeout, TimeUnit.SECONDS);
        return message != null ? message.toString() : null;
    }
    
    /**
     * 获取队列长度
     */
    public Long getQueueSize() {
        return redisTemplate.opsForList().size(QUEUE_KEY);
    }
}
```

---

## 七、Set 操作

### 7.1 Set 操作方法

```java
@Service
public class RedisSetService {
    
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    
    /**
     * 添加元素
     */
    public Long add(String key, Object... values) {
        return redisTemplate.opsForSet().add(key, values);
    }
    
    /**
     * 删除元素
     */
    public Long remove(String key, Object... values) {
        return redisTemplate.opsForSet().remove(key, values);
    }
    
    /**
     * 获取所有元素
     */
    public Set<Object> members(String key) {
        return redisTemplate.opsForSet().members(key);
    }
    
    /**
     * 判断元素是否存在
     */
    public Boolean isMember(String key, Object value) {
        return redisTemplate.opsForSet().isMember(key, value);
    }
    
    /**
     * 获取集合大小
     */
    public Long size(String key) {
        return redisTemplate.opsForSet().size(key);
    }
    
    /**
     * 随机获取元素
     */
    public Object randomMember(String key) {
        return redisTemplate.opsForSet().randomMember(key);
    }
    
    /**
     * 随机获取多个元素
     */
    public List<Object> randomMembers(String key, long count) {
        return redisTemplate.opsForSet().randomMembers(key, count);
    }
    
    /**
     * 随机弹出元素
     */
    public Object pop(String key) {
        return redisTemplate.opsForSet().pop(key);
    }
    
    /**
     * 交集
     */
    public Set<Object> intersect(String key, String otherKey) {
        return redisTemplate.opsForSet().intersect(key, otherKey);
    }
    
    /**
     * 并集
     */
    public Set<Object> union(String key, String otherKey) {
        return redisTemplate.opsForSet().union(key, otherKey);
    }
    
    /**
     * 差集
     */
    public Set<Object> difference(String key, String otherKey) {
        return redisTemplate.opsForSet().difference(key, otherKey);
    }
    
    /**
     * 交集并存储
     */
    public Long intersectAndStore(String key, String otherKey, String destKey) {
        return redisTemplate.opsForSet().intersectAndStore(key, otherKey, destKey);
    }
}
```

### 7.2 共同好友示例

```java
@Service
public class FriendService {
    
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    
    private static final String FOLLOWING_PREFIX = "user:following:";
    
    /**
     * 关注用户
     */
    public void follow(Long userId, Long targetUserId) {
        String key = FOLLOWING_PREFIX + userId;
        redisTemplate.opsForSet().add(key, targetUserId);
    }
    
    /**
     * 取消关注
     */
    public void unfollow(Long userId, Long targetUserId) {
        String key = FOLLOWING_PREFIX + userId;
        redisTemplate.opsForSet().remove(key, targetUserId);
    }
    
    /**
     * 获取关注列表
     */
    public Set<Object> getFollowing(Long userId) {
        String key = FOLLOWING_PREFIX + userId;
        return redisTemplate.opsForSet().members(key);
    }
    
    /**
     * 获取共同关注
     */
    public Set<Object> getCommonFollowing(Long userId1, Long userId2) {
        String key1 = FOLLOWING_PREFIX + userId1;
        String key2 = FOLLOWING_PREFIX + userId2;
        return redisTemplate.opsForSet().intersect(key1, key2);
    }
    
    /**
     * 判断是否关注
     */
    public Boolean isFollowing(Long userId, Long targetUserId) {
        String key = FOLLOWING_PREFIX + userId;
        return redisTemplate.opsForSet().isMember(key, targetUserId);
    }
}
```

---

## 八、Sorted Set 操作

### 8.1 Sorted Set 操作方法

```java
@Service
public class RedisZSetService {
    
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    
    /**
     * 添加元素
     */
    public Boolean add(String key, Object value, double score) {
        return redisTemplate.opsForZSet().add(key, value, score);
    }
    
    /**
     * 删除元素
     */
    public Long remove(String key, Object... values) {
        return redisTemplate.opsForZSet().remove(key, values);
    }
    
    /**
     * 增加分数
     */
    public Double incrementScore(String key, Object value, double delta) {
        return redisTemplate.opsForZSet().incrementScore(key, value, delta);
    }
    
    /**
     * 获取分数
     */
    public Double score(String key, Object value) {
        return redisTemplate.opsForZSet().score(key, value);
    }
    
    /**
     * 获取排名（升序）
     */
    public Long rank(String key, Object value) {
        return redisTemplate.opsForZSet().rank(key, value);
    }
    
    /**
     * 获取排名（降序）
     */
    public Long reverseRank(String key, Object value) {
        return redisTemplate.opsForZSet().reverseRank(key, value);
    }
    
    /**
     * 获取范围元素（升序）
     */
    public Set<Object> range(String key, long start, long end) {
        return redisTemplate.opsForZSet().range(key, start, end);
    }
    
    /**
     * 获取范围元素（降序）
     */
    public Set<Object> reverseRange(String key, long start, long end) {
        return redisTemplate.opsForZSet().reverseRange(key, start, end);
    }
    
    /**
     * 获取范围元素（带分数，升序）
     */
    public Set<ZSetOperations.TypedTuple<Object>> rangeWithScores(String key, long start, long end) {
        return redisTemplate.opsForZSet().rangeWithScores(key, start, end);
    }
    
    /**
     * 获取范围元素（带分数，降序）
     */
    public Set<ZSetOperations.TypedTuple<Object>> reverseRangeWithScores(String key, long start, long end) {
        return redisTemplate.opsForZSet().reverseRangeWithScores(key, start, end);
    }
    
    /**
     * 按分数范围获取元素
     */
    public Set<Object> rangeByScore(String key, double min, double max) {
        return redisTemplate.opsForZSet().rangeByScore(key, min, max);
    }
    
    /**
     * 获取集合大小
     */
    public Long size(String key) {
        return redisTemplate.opsForZSet().size(key);
    }
    
    /**
     * 获取分数范围内元素数量
     */
    public Long count(String key, double min, double max) {
        return redisTemplate.opsForZSet().count(key, min, max);
    }
}
```

### 8.2 排行榜示例

```java
@Service
public class RankingService {
    
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    
    private static final String RANK_KEY = "game:ranking";
    
    /**
     * 更新玩家分数
     */
    public void updateScore(String playerId, double score) {
        redisTemplate.opsForZSet().add(RANK_KEY, playerId, score);
    }
    
    /**
     * 增加玩家分数
     */
    public Double incrementScore(String playerId, double delta) {
        return redisTemplate.opsForZSet().incrementScore(RANK_KEY, playerId, delta);
    }
    
    /**
     * 获取玩家分数
     */
    public Double getScore(String playerId) {
        return redisTemplate.opsForZSet().score(RANK_KEY, playerId);
    }
    
    /**
     * 获取玩家排名（从1开始）
     */
    public Long getRank(String playerId) {
        Long rank = redisTemplate.opsForZSet().reverseRank(RANK_KEY, playerId);
        return rank != null ? rank + 1 : null;
    }
    
    /**
     * 获取前N名
     */
    public Set<ZSetOperations.TypedTuple<Object>> getTopN(int n) {
        return redisTemplate.opsForZSet().reverseRangeWithScores(RANK_KEY, 0, n - 1);
    }
    
    /**
     * 获取排行榜总人数
     */
    public Long getTotalPlayers() {
        return redisTemplate.opsForZSet().size(RANK_KEY);
    }
}
```

---

## 九、通用操作

### 9.1 Key 操作

```java
@Service
public class RedisKeyService {
    
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    
    /**
     * 删除 key
     */
    public Boolean delete(String key) {
        return redisTemplate.delete(key);
    }
    
    /**
     * 批量删除 key
     */
    public Long delete(Collection<String> keys) {
        return redisTemplate.delete(keys);
    }
    
    /**
     * 判断 key 是否存在
     */
    public Boolean hasKey(String key) {
        return redisTemplate.hasKey(key);
    }
    
    /**
     * 设置过期时间
     */
    public Boolean expire(String key, long timeout, TimeUnit unit) {
        return redisTemplate.expire(key, timeout, unit);
    }
    
    /**
     * 设置过期时间（指定时间点）
     */
    public Boolean expireAt(String key, Date date) {
        return redisTemplate.expireAt(key, date);
    }
    
    /**
     * 获取剩余过期时间
     */
    public Long getExpire(String key, TimeUnit unit) {
        return redisTemplate.getExpire(key, unit);
    }
    
    /**
     * 移除过期时间
     */
    public Boolean persist(String key) {
        return redisTemplate.persist(key);
    }
    
    /**
     * 重命名 key
     */
    public void rename(String oldKey, String newKey) {
        redisTemplate.rename(oldKey, newKey);
    }
    
    /**
     * 仅当新 key 不存在时重命名
     */
    public Boolean renameIfAbsent(String oldKey, String newKey) {
        return redisTemplate.renameIfAbsent(oldKey, newKey);
    }
    
    /**
     * 获取 key 的类型
     */
    public DataType type(String key) {
        return redisTemplate.type(key);
    }
    
    /**
     * 查找匹配的 key
     */
    public Set<String> keys(String pattern) {
        return redisTemplate.keys(pattern);
    }
}
```

### 9.2 事务操作

```java
@Service
public class RedisTransactionService {
    
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    
    /**
     * 事务操作示例
     */
    public void executeTransaction() {
        // 开启事务支持
        redisTemplate.setEnableTransactionSupport(true);
        
        try {
            // 开始事务
            redisTemplate.multi();
            
            // 执行操作
            redisTemplate.opsForValue().set("key1", "value1");
            redisTemplate.opsForValue().set("key2", "value2");
            redisTemplate.opsForHash().put("hash1", "field1", "value1");
            
            // 提交事务
            redisTemplate.exec();
        } catch (Exception e) {
            // 回滚事务
            redisTemplate.discard();
            throw e;
        }
    }
    
    /**
     * 使用 SessionCallback 执行事务
     */
    public List<Object> executeWithSession() {
        return redisTemplate.execute(new SessionCallback<List<Object>>() {
            @Override
            public List<Object> execute(RedisOperations operations) throws DataAccessException {
                operations.multi();
                operations.opsForValue().set("key1", "value1");
                operations.opsForValue().set("key2", "value2");
                return operations.exec();
            }
        });
    }
}
```

---

## 十、实战应用场景

### 10.1 缓存工具类

```java
@Component
public class RedisCacheUtil {
    
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    
    /**
     * 缓存基本对象
     */
    public <T> void setCacheObject(String key, T value, long timeout, TimeUnit unit) {
        redisTemplate.opsForValue().set(key, value, timeout, unit);
    }
    
    /**
     * 获取缓存对象
     */
    public <T> T getCacheObject(String key) {
        return (T) redisTemplate.opsForValue().get(key);
    }
    
    /**
     * 缓存列表
     */
    public <T> void setCacheList(String key, List<T> list) {
        redisTemplate.opsForList().rightPushAll(key, list.toArray());
    }
    
    /**
     * 获取缓存列表
     */
    public <T> List<T> getCacheList(String key) {
        return (List<T>) redisTemplate.opsForList().range(key, 0, -1);
    }
    
    /**
     * 缓存 Map
     */
    public <T> void setCacheMap(String key, Map<String, T> map) {
        redisTemplate.opsForHash().putAll(key, map);
    }
    
    /**
     * 获取缓存 Map
     */
    public <T> Map<Object, Object> getCacheMap(String key) {
        return redisTemplate.opsForHash().entries(key);
    }
}
```

### 10.2 分布式锁

```java
@Component
public class RedisLock {
    
    @Autowired
    private StringRedisTemplate stringRedisTemplate;
    
    /**
     * 获取锁
     */
    public boolean tryLock(String key, String value, long timeout, TimeUnit unit) {
        Boolean result = stringRedisTemplate.opsForValue()
            .setIfAbsent(key, value, timeout, unit);
        return result != null && result;
    }
    
    /**
     * 释放锁（使用 Lua 脚本保证原子性）
     */
    public boolean releaseLock(String key, String value) {
        String script = 
            "if redis.call('get', KEYS[1]) == ARGV[1] then " +
            "    return redis.call('del', KEYS[1]) " +
            "else " +
            "    return 0 " +
            "end";
        
        DefaultRedisScript<Long> redisScript = new DefaultRedisScript<>();
        redisScript.setScriptText(script);
        redisScript.setResultType(Long.class);
        
        Long result = stringRedisTemplate.execute(
            redisScript,
            Collections.singletonList(key),
            value
        );
        
        return result != null && result == 1L;
    }
}

// 使用示例
@Service
public class OrderService {
    
    @Autowired
    private RedisLock redisLock;
    
    public void processOrder(String orderId) {
        String lockKey = "lock:order:" + orderId;
        String lockValue = UUID.randomUUID().toString();
        
        try {
            // 尝试获取锁
            if (redisLock.tryLock(lockKey, lockValue, 30, TimeUnit.SECONDS)) {
                // 处理订单逻辑
                // ...
            } else {
                throw new RuntimeException("订单正在处理中");
            }
        } finally {
            // 释放锁
            redisLock.releaseLock(lockKey, lockValue);
        }
    }
}
```

### 10.3 限流器

```java
@Component
public class RedisRateLimiter {
    
    @Autowired
    private StringRedisTemplate stringRedisTemplate;
    
    /**
     * 固定窗口限流
     * @param key 限流键
     * @param limit 限流次数
     * @param window 时间窗口（秒）
     * @return 是否允许访问
     */
    public boolean tryAcquire(String key, int limit, int window) {
        Long count = stringRedisTemplate.opsForValue().increment(key);
        
        if (count == null) {
            return false;
        }
        
        if (count == 1) {
            stringRedisTemplate.expire(key, window, TimeUnit.SECONDS);
        }
        
        return count <= limit;
    }
}

// 使用示例
@RestController
public class ApiController {
    
    @Autowired
    private RedisRateLimiter rateLimiter;
    
    @GetMapping("/api/data")
    public ResponseEntity<?> getData(@RequestParam String userId) {
        String key = "rate:limit:" + userId;
        
        // 每分钟最多100次请求
        if (!rateLimiter.tryAcquire(key, 100, 60)) {
            return ResponseEntity.status(429).body("请求过于频繁");
        }
        
        // 处理业务逻辑
        return ResponseEntity.ok("success");
    }
}
```

---

**继续阅读**: [Spring Data Redis 完整指南（第三部分）](Spring-Data-REDIS-第三部分.md)

**文档版本**: 1.0  
**更新日期**: 2025-10-23
