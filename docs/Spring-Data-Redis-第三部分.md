# Spring Data Redis 完整指南（第三部分）

> 接续：[Spring Data Redis 完整指南（第二部分）](Spring-Data-Redis-第二部分.md)

---

## 📚 目录

- [十一、Spring Cache 集成](#十一spring-cache-集成)
- [十二、发布订阅](#十二发布订阅)
- [十三、Pipeline 批量操作](#十三pipeline-批量操作)
- [十四、Lua 脚本](#十四lua-脚本)
- [十五、最佳实践](#十五最佳实践)
- [十六、常见问题](#十六常见问题)

---

## 十一、Spring Cache 集成

### 11.1 启用缓存

```java
@SpringBootApplication
@EnableCaching  // 启用缓存
public class Application {
    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }
}
```

### 11.2 缓存配置

```java
@Configuration
@EnableCaching
public class CacheConfig {
    
    @Bean
    public RedisCacheManager cacheManager(RedisConnectionFactory factory) {
        // 默认缓存配置
        RedisCacheConfiguration defaultConfig = RedisCacheConfiguration.defaultCacheConfig()
            .entryTtl(Duration.ofHours(1))  // 默认过期时间1小时
            .serializeKeysWith(RedisSerializationContext.SerializationPair
                .fromSerializer(new StringRedisSerializer()))
            .serializeValuesWith(RedisSerializationContext.SerializationPair
                .fromSerializer(new GenericJackson2JsonRedisSerializer()))
            .disableCachingNullValues();  // 不缓存空值
        
        // 自定义缓存配置
        Map<String, RedisCacheConfiguration> cacheConfigurations = new HashMap<>();
        
        // 用户缓存：30分钟过期
        cacheConfigurations.put("users", defaultConfig.entryTtl(Duration.ofMinutes(30)));
        
        // 商品缓存：1小时过期
        cacheConfigurations.put("products", defaultConfig.entryTtl(Duration.ofHours(1)));
        
        // 订单缓存：10分钟过期
        cacheConfigurations.put("orders", defaultConfig.entryTtl(Duration.ofMinutes(10)));
        
        return RedisCacheManager.builder(factory)
            .cacheDefaults(defaultConfig)
            .withInitialCacheConfigurations(cacheConfigurations)
            .transactionAware()
            .build();
    }
}
```

### 11.3 缓存注解使用

```java
@Service
public class UserService {
    
    @Autowired
    private UserMapper userMapper;
    
    /**
     * @Cacheable: 查询时使用缓存
     * - value: 缓存名称
     * - key: 缓存键（支持 SpEL 表达式）
     * - unless: 条件不缓存
     */
    @Cacheable(value = "users", key = "#id", unless = "#result == null")
    public User getUserById(Long id) {
        return userMapper.selectById(id);
    }
    
    /**
     * @CachePut: 更新缓存
     * - 方法总是会执行
     * - 将返回值更新到缓存
     */
    @CachePut(value = "users", key = "#user.id")
    public User updateUser(User user) {
        userMapper.updateById(user);
        return user;
    }
    
    /**
     * @CacheEvict: 删除缓存
     * - allEntries: 是否清空所有缓存
     * - beforeInvocation: 是否在方法执行前清除
     */
    @CacheEvict(value = "users", key = "#id")
    public void deleteUser(Long id) {
        userMapper.deleteById(id);
    }
    
    /**
     * 清空所有用户缓存
     */
    @CacheEvict(value = "users", allEntries = true)
    public void clearAllUsers() {
        // 清空所有用户缓存
    }
    
    /**
     * @Caching: 组合多个缓存操作
     */
    @Caching(
        evict = {
            @CacheEvict(value = "users", key = "#user.id"),
            @CacheEvict(value = "userList", allEntries = true)
        }
    )
    public void updateUserAndClearList(User user) {
        userMapper.updateById(user);
    }
}
```

### 11.4 自定义缓存键生成器

```java
@Component
public class CustomKeyGenerator implements KeyGenerator {
    
    @Override
    public Object generate(Object target, Method method, Object... params) {
        StringBuilder sb = new StringBuilder();
        sb.append(target.getClass().getSimpleName()).append(":");
        sb.append(method.getName()).append(":");
        
        for (Object param : params) {
            sb.append(param.toString()).append(":");
        }
        
        return sb.toString();
    }
}

// 使用自定义键生成器
@Service
public class ProductService {
    
    @Cacheable(value = "products", keyGenerator = "customKeyGenerator")
    public Product getProduct(Long id, String type) {
        // ...
    }
}
```

---

## 十二、发布订阅

### 12.1 消息监听器配置

```java
@Configuration
public class RedisMessageConfig {
    
    /**
     * 配置消息监听器容器
     */
    @Bean
    public RedisMessageListenerContainer container(RedisConnectionFactory factory,
                                                   MessageListenerAdapter listenerAdapter) {
        RedisMessageListenerContainer container = new RedisMessageListenerContainer();
        container.setConnectionFactory(factory);
        
        // 订阅频道
        container.addMessageListener(listenerAdapter, new PatternTopic("channel:*"));
        
        return container;
    }
    
    /**
     * 配置消息监听适配器
     */
    @Bean
    public MessageListenerAdapter listenerAdapter(RedisMessageListener listener) {
        return new MessageListenerAdapter(listener, "onMessage");
    }
}
```

### 12.2 消息监听器

```java
@Component
public class RedisMessageListener {
    
    /**
     * 接收消息
     */
    public void onMessage(Message message, byte[] pattern) {
        String channel = new String(message.getChannel());
        String body = new String(message.getBody());
        
        System.out.println("收到消息 - 频道: " + channel + ", 内容: " + body);
        
        // 处理消息
        handleMessage(channel, body);
    }
    
    private void handleMessage(String channel, String message) {
        // 根据频道处理不同的消息
        if (channel.startsWith("channel:order")) {
            // 处理订单消息
        } else if (channel.startsWith("channel:user")) {
            // 处理用户消息
        }
    }
}
```

### 12.3 消息发布

```java
@Service
public class RedisPublisher {
    
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    
    /**
     * 发布消息
     */
    public void publish(String channel, Object message) {
        redisTemplate.convertAndSend(channel, message);
    }
}

// 使用示例
@Service
public class OrderService {
    
    @Autowired
    private RedisPublisher publisher;
    
    public void createOrder(Order order) {
        // 创建订单
        // ...
        
        // 发布订单创建消息
        publisher.publish("channel:order:created", order);
    }
}
```

---

## 十三、Pipeline 批量操作

### 13.1 Pipeline 基本使用

```java
@Service
public class RedisPipelineService {
    
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    
    /**
     * 批量设置值
     */
    public void batchSet(Map<String, Object> data) {
        redisTemplate.executePipelined(new RedisCallback<Object>() {
            @Override
            public Object doInRedis(RedisConnection connection) throws DataAccessException {
                StringRedisConnection stringConn = (StringRedisConnection) connection;
                
                data.forEach((key, value) -> {
                    stringConn.set(key, value.toString());
                });
                
                return null;
            }
        });
    }
    
    /**
     * 批量获取值
     */
    public List<Object> batchGet(List<String> keys) {
        return redisTemplate.executePipelined(new RedisCallback<Object>() {
            @Override
            public Object doInRedis(RedisConnection connection) throws DataAccessException {
                StringRedisConnection stringConn = (StringRedisConnection) connection;
                
                keys.forEach(stringConn::get);
                
                return null;
            }
        });
    }
    
    /**
     * 批量操作（混合命令）
     */
    public List<Object> batchOperations() {
        return redisTemplate.executePipelined(new SessionCallback<Object>() {
            @Override
            public Object execute(RedisOperations operations) throws DataAccessException {
                operations.opsForValue().set("key1", "value1");
                operations.opsForValue().get("key1");
                operations.opsForHash().put("hash1", "field1", "value1");
                operations.opsForList().leftPush("list1", "item1");
                return null;
            }
        });
    }
}
```

---

## 十四、Lua 脚本

### 14.1 Lua 脚本执行

```java
@Service
public class RedisLuaService {
    
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    
    /**
     * 执行 Lua 脚本 - 原子性扣减库存
     */
    public Long decrStock(String key, int quantity) {
        String script = 
            "local stock = redis.call('get', KEYS[1]) " +
            "if not stock or tonumber(stock) < tonumber(ARGV[1]) then " +
            "    return -1 " +
            "end " +
            "return redis.call('decrby', KEYS[1], ARGV[1])";
        
        DefaultRedisScript<Long> redisScript = new DefaultRedisScript<>();
        redisScript.setScriptText(script);
        redisScript.setResultType(Long.class);
        
        return redisTemplate.execute(
            redisScript,
            Collections.singletonList(key),
            String.valueOf(quantity)
        );
    }
    
    /**
     * 执行 Lua 脚本 - 限流
     */
    public Boolean rateLimiter(String key, int limit, int window) {
        String script =
            "local current = redis.call('incr', KEYS[1]) " +
            "if current == 1 then " +
            "    redis.call('expire', KEYS[1], ARGV[2]) " +
            "end " +
            "if current > tonumber(ARGV[1]) then " +
            "    return 0 " +
            "end " +
            "return 1";
        
        DefaultRedisScript<Long> redisScript = new DefaultRedisScript<>();
        redisScript.setScriptText(script);
        redisScript.setResultType(Long.class);
        
        Long result = redisTemplate.execute(
            redisScript,
            Collections.singletonList(key),
            String.valueOf(limit),
            String.valueOf(window)
        );
        
        return result != null && result == 1L;
    }
    
    /**
     * 从文件加载 Lua 脚本
     */
    public Object executeScriptFromFile(String scriptPath, List<String> keys, Object... args) {
        DefaultRedisScript<Object> redisScript = new DefaultRedisScript<>();
        redisScript.setLocation(new ClassPathResource(scriptPath));
        redisScript.setResultType(Object.class);
        
        return redisTemplate.execute(redisScript, keys, args);
    }
}
```

### 14.2 Lua 脚本文件示例

```lua
-- scripts/stock.lua
-- 原子性扣减库存

local key = KEYS[1]
local quantity = tonumber(ARGV[1])

local stock = redis.call('get', key)

if not stock then
    return -1  -- 商品不存在
end

stock = tonumber(stock)

if stock < quantity then
    return -2  -- 库存不足
end

redis.call('decrby', key, quantity)
return stock - quantity  -- 返回剩余库存
```

---

## 十五、最佳实践

### 15.1 键命名规范

```java
public class RedisKeyConstants {
    
    // 使用冒号分隔，层次清晰
    public static final String USER_PREFIX = "user:";
    public static final String USER_INFO = "user:info:";
    public static final String USER_SESSION = "user:session:";
    
    public static final String PRODUCT_PREFIX = "product:";
    public static final String PRODUCT_INFO = "product:info:";
    public static final String PRODUCT_STOCK = "product:stock:";
    
    public static final String ORDER_PREFIX = "order:";
    public static final String ORDER_INFO = "order:info:";
    
    public static final String CACHE_PREFIX = "cache:";
    public static final String LOCK_PREFIX = "lock:";
    
    /**
     * 生成用户信息键
     */
    public static String getUserInfoKey(Long userId) {
        return USER_INFO + userId;
    }
    
    /**
     * 生成商品库存键
     */
    public static String getProductStockKey(Long productId) {
        return PRODUCT_STOCK + productId;
    }
}
```

### 15.2 异常处理

```java
@Service
public class SafeRedisService {
    
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    
    /**
     * 安全的获取操作
     */
    public Object safeGet(String key) {
        try {
            return redisTemplate.opsForValue().get(key);
        } catch (Exception e) {
            log.error("Redis get error, key: {}", key, e);
            return null;
        }
    }
    
    /**
     * 安全的设置操作
     */
    public boolean safeSet(String key, Object value, long timeout, TimeUnit unit) {
        try {
            redisTemplate.opsForValue().set(key, value, timeout, unit);
            return true;
        } catch (Exception e) {
            log.error("Redis set error, key: {}", key, e);
            return false;
        }
    }
}
```

### 15.3 缓存更新策略

```java
@Service
public class CacheUpdateService {
    
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    
    @Autowired
    private UserMapper userMapper;
    
    /**
     * Cache Aside 模式（旁路缓存）
     * 推荐：先更新数据库，再删除缓存
     */
    public void updateUser(User user) {
        // 1. 更新数据库
        userMapper.updateById(user);
        
        // 2. 删除缓存
        String key = "user:info:" + user.getId();
        redisTemplate.delete(key);
    }
    
    /**
     * 查询时的缓存策略
     */
    public User getUser(Long userId) {
        String key = "user:info:" + userId;
        
        // 1. 先查缓存
        User user = (User) redisTemplate.opsForValue().get(key);
        
        if (user != null) {
            return user;
        }
        
        // 2. 缓存未命中，查数据库
        user = userMapper.selectById(userId);
        
        if (user != null) {
            // 3. 写入缓存
            redisTemplate.opsForValue().set(key, user, 30, TimeUnit.MINUTES);
        }
        
        return user;
    }
}
```

### 15.4 防止缓存穿透

```java
@Service
public class CachePenetrationService {
    
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    
    @Autowired
    private ProductMapper productMapper;
    
    /**
     * 缓存空对象防止缓存穿透
     */
    public Product getProduct(Long productId) {
        String key = "product:info:" + productId;
        
        // 查缓存
        Product product = (Product) redisTemplate.opsForValue().get(key);
        
        if (product != null) {
            // 判断是否是空对象
            if (product.getId() == null) {
                return null;
            }
            return product;
        }
        
        // 查数据库
        product = productMapper.selectById(productId);
        
        if (product != null) {
            // 缓存正常数据
            redisTemplate.opsForValue().set(key, product, 30, TimeUnit.MINUTES);
        } else {
            // 缓存空对象，设置较短过期时间
            Product emptyProduct = new Product();
            redisTemplate.opsForValue().set(key, emptyProduct, 5, TimeUnit.MINUTES);
        }
        
        return product;
    }
}
```

### 15.5 防止缓存雪崩

```java
@Service
public class CacheAvalancheService {
    
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    
    private Random random = new Random();
    
    /**
     * 设置随机过期时间防止缓存雪崩
     */
    public void setWithRandomExpire(String key, Object value, long baseTimeout, TimeUnit unit) {
        // 基础过期时间 + 随机时间（0-300秒）
        long randomTimeout = baseTimeout + random.nextInt(300);
        redisTemplate.opsForValue().set(key, value, randomTimeout, unit);
    }
}
```

---

## 十六、常见问题

### Q1: RedisTemplate 和 StringRedisTemplate 的区别？

```java
// RedisTemplate: 默认使用 JDK 序列化
RedisTemplate<String, Object> redisTemplate;
// 适用于存储对象

// StringRedisTemplate: 使用 String 序列化
StringRedisTemplate stringRedisTemplate;
// 适用于存储字符串，继承自 RedisTemplate<String, String>
```

### Q2: 如何解决序列化问题？

```java
// 推荐使用 JSON 序列化
@Bean
public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory factory) {
    RedisTemplate<String, Object> template = new RedisTemplate<>();
    template.setConnectionFactory(factory);
    
    // 使用 GenericJackson2JsonRedisSerializer
    GenericJackson2JsonRedisSerializer serializer = 
        new GenericJackson2JsonRedisSerializer();
    
    template.setDefaultSerializer(serializer);
    template.setKeySerializer(new StringRedisSerializer());
    
    return template;
}
```

### Q3: 如何处理大量 key 过期导致的性能问题？

```java
// 1. 设置随机过期时间
long expireTime = baseTime + random.nextInt(300);

// 2. 使用懒删除策略
// 在 redis.conf 中配置
// lazyfree-lazy-eviction yes

// 3. 分批删除
public void batchDelete(Set<String> keys) {
    int batchSize = 100;
    List<String> batch = new ArrayList<>(batchSize);
    
    for (String key : keys) {
        batch.add(key);
        if (batch.size() >= batchSize) {
            redisTemplate.delete(batch);
            batch.clear();
        }
    }
    
    if (!batch.isEmpty()) {
        redisTemplate.delete(batch);
    }
}
```

### Q4: 如何监控 Redis 性能？

```java
@Component
public class RedisMonitor {
    
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    
    /**
     * 获取 Redis 信息
     */
    public Properties getRedisInfo() {
        return redisTemplate.execute((RedisCallback<Properties>) connection -> 
            connection.info()
        );
    }
    
    /**
     * 获取数据库大小
     */
    public Long getDbSize() {
        return redisTemplate.execute((RedisCallback<Long>) RedisServerCommands::dbSize);
    }
}
```

---

## 十七、完整示例项目

### 17.1 项目结构

```
src/main/java/com/example/redis/
├── config/
│   ├── RedisConfig.java
│   └── CacheConfig.java
├── service/
│   ├── UserService.java
│   ├── ProductService.java
│   └── OrderService.java
├── util/
│   ├── RedisUtil.java
│   ├── RedisLock.java
│   └── RedisKeyConstants.java
└── controller/
    └── RedisController.java
```

### 17.2 通用 Redis 工具类

```java
@Component
public class RedisUtil {
    
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    
    // ========== String 操作 ==========
    
    public void set(String key, Object value) {
        redisTemplate.opsForValue().set(key, value);
    }
    
    public void set(String key, Object value, long time, TimeUnit unit) {
        redisTemplate.opsForValue().set(key, value, time, unit);
    }
    
    public Object get(String key) {
        return redisTemplate.opsForValue().get(key);
    }
    
    public Boolean delete(String key) {
        return redisTemplate.delete(key);
    }
    
    public Long delete(Collection<String> keys) {
        return redisTemplate.delete(keys);
    }
    
    public Boolean expire(String key, long time, TimeUnit unit) {
        return redisTemplate.expire(key, time, unit);
    }
    
    public Long getExpire(String key) {
        return redisTemplate.getExpire(key);
    }
    
    public Boolean hasKey(String key) {
        return redisTemplate.hasKey(key);
    }
    
    public Long incr(String key, long delta) {
        return redisTemplate.opsForValue().increment(key, delta);
    }
    
    public Long decr(String key, long delta) {
        return redisTemplate.opsForValue().decrement(key, delta);
    }
    
    // ========== Hash 操作 ==========
    
    public void hSet(String key, String field, Object value) {
        redisTemplate.opsForHash().put(key, field, value);
    }
    
    public Object hGet(String key, String field) {
        return redisTemplate.opsForHash().get(key, field);
    }
    
    public Map<Object, Object> hGetAll(String key) {
        return redisTemplate.opsForHash().entries(key);
    }
    
    public void hSetAll(String key, Map<String, Object> map) {
        redisTemplate.opsForHash().putAll(key, map);
    }
    
    public Long hDel(String key, Object... fields) {
        return redisTemplate.opsForHash().delete(key, fields);
    }
    
    public Boolean hExists(String key, String field) {
        return redisTemplate.opsForHash().hasKey(key, field);
    }
    
    public Long hIncr(String key, String field, long delta) {
        return redisTemplate.opsForHash().increment(key, field, delta);
    }
    
    // ========== List 操作 ==========
    
    public Long lPush(String key, Object value) {
        return redisTemplate.opsForList().leftPush(key, value);
    }
    
    public Long rPush(String key, Object value) {
        return redisTemplate.opsForList().rightPush(key, value);
    }
    
    public Object lPop(String key) {
        return redisTemplate.opsForList().leftPop(key);
    }
    
    public Object rPop(String key) {
        return redisTemplate.opsForList().rightPop(key);
    }
    
    public List<Object> lRange(String key, long start, long end) {
        return redisTemplate.opsForList().range(key, start, end);
    }
    
    public Long lSize(String key) {
        return redisTemplate.opsForList().size(key);
    }
    
    // ========== Set 操作 ==========
    
    public Long sAdd(String key, Object... values) {
        return redisTemplate.opsForSet().add(key, values);
    }
    
    public Set<Object> sMembers(String key) {
        return redisTemplate.opsForSet().members(key);
    }
    
    public Boolean sIsMember(String key, Object value) {
        return redisTemplate.opsForSet().isMember(key, value);
    }
    
    public Long sSize(String key) {
        return redisTemplate.opsForSet().size(key);
    }
    
    public Long sRem(String key, Object... values) {
        return redisTemplate.opsForSet().remove(key, values);
    }
    
    // ========== Sorted Set 操作 ==========
    
    public Boolean zAdd(String key, Object value, double score) {
        return redisTemplate.opsForZSet().add(key, value, score);
    }
    
    public Set<Object> zRange(String key, long start, long end) {
        return redisTemplate.opsForZSet().range(key, start, end);
    }
    
    public Set<Object> zReverseRange(String key, long start, long end) {
        return redisTemplate.opsForZSet().reverseRange(key, start, end);
    }
    
    public Long zRank(String key, Object value) {
        return redisTemplate.opsForZSet().rank(key, value);
    }
    
    public Long zReverseRank(String key, Object value) {
        return redisTemplate.opsForZSet().reverseRank(key, value);
    }
    
    public Double zScore(String key, Object value) {
        return redisTemplate.opsForZSet().score(key, value);
    }
    
    public Long zSize(String key) {
        return redisTemplate.opsForZSet().size(key);
    }
}
```

---

**文档完结**

## 📚 相关文档

- [Spring Data Redis 完整指南（第一部分）](Spring-Data-Redis-第一部分.md)
- [Spring Data Redis 完整指南（第二部分）](Spring-Data-Redis-第二部分.md)
- [Redis 完整知识体系](Redis完整指南.md)

**文档版本**: 1.0  
**更新日期**: 2025-10-23
