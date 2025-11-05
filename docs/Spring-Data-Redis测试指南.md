# Spring Data Redis 测试指南

> **版本**: 1.0  
> **更新日期**: 2025-10-23

---

## 📚 目录

- [一、测试环境准备](#一测试环境准备)
- [二、基础测试示例](#二基础测试示例)
- [三、实战测试场景](#三实战测试场景)

---

## 一、测试环境准备

### 1.1 添加测试依赖

```xml
<dependencies>
    <!-- Spring Boot Test -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-test</artifactId>
        <scope>test</scope>
    </dependency>
    
    <!-- Redis -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-data-redis</artifactId>
    </dependency>
    
    <!-- 嵌入式 Redis（用于测试） -->
    <dependency>
        <groupId>it.ozimov</groupId>
        <artifactId>embedded-redis</artifactId>
        <version>0.7.3</version>
        <scope>test</scope>
    </dependency>
</dependencies>
```

### 1.2 测试配置

**application-test.yml**

```yaml
spring:
  redis:
    host: localhost
    port: 6370  # 测试端口
    password: 
    database: 0
```

### 1.3 嵌入式 Redis 配置

```java
@TestConfiguration
public class EmbeddedRedisConfig {
    
    private RedisServer redisServer;
    
    @PostConstruct
    public void startRedis() throws IOException {
        redisServer = new RedisServer(6370);
        redisServer.start();
    }
    
    @PreDestroy
    public void stopRedis() {
        if (redisServer != null) {
            redisServer.stop();
        }
    }
}
```

---

## 二、基础测试示例

### 2.1 String 操作测试

```java
@SpringBootTest
@ActiveProfiles("test")
@Import(EmbeddedRedisConfig.class)
class RedisStringTest {
    
    @Autowired
    private StringRedisTemplate stringRedisTemplate;
    
    @BeforeEach
    void setUp() {
        stringRedisTemplate.getConnectionFactory()
            .getConnection().flushDb();
    }
    
    @Test
    @DisplayName("测试设置和获取字符串")
    void testSetAndGet() {
        String key = "test:key";
        String value = "test-value";
        
        stringRedisTemplate.opsForValue().set(key, value);
        String result = stringRedisTemplate.opsForValue().get(key);
        
        assertEquals(value, result);
    }
    
    @Test
    @DisplayName("测试过期时间")
    void testExpire() throws InterruptedException {
        String key = "test:expire";
        stringRedisTemplate.opsForValue().set(key, "value", 1, TimeUnit.SECONDS);
        
        assertTrue(stringRedisTemplate.hasKey(key));
        Thread.sleep(1100);
        assertFalse(stringRedisTemplate.hasKey(key));
    }
    
    @Test
    @DisplayName("测试自增")
    void testIncrement() {
        String key = "test:counter";
        
        Long result1 = stringRedisTemplate.opsForValue().increment(key);
        Long result2 = stringRedisTemplate.opsForValue().increment(key, 5);
        
        assertEquals(1L, result1);
        assertEquals(6L, result2);
    }
}
```

### 2.2 Hash 操作测试

```java
@SpringBootTest
@ActiveProfiles("test")
@Import(EmbeddedRedisConfig.class)
class RedisHashTest {
    
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    
    @BeforeEach
    void setUp() {
        redisTemplate.getConnectionFactory()
            .getConnection().flushDb();
    }
    
    @Test
    @DisplayName("测试 Hash 设置和获取")
    void testHashSetAndGet() {
        String key = "test:hash";
        
        redisTemplate.opsForHash().put(key, "name", "张三");
        redisTemplate.opsForHash().put(key, "age", "25");
        
        Object name = redisTemplate.opsForHash().get(key, "name");
        Object age = redisTemplate.opsForHash().get(key, "age");
        
        assertEquals("张三", name);
        assertEquals("25", age);
    }
    
    @Test
    @DisplayName("测试 Hash 批量操作")
    void testHashMulti() {
        String key = "test:hash:user";
        Map<String, Object> map = new HashMap<>();
        map.put("name", "李四");
        map.put("email", "lisi@example.com");
        
        redisTemplate.opsForHash().putAll(key, map);
        Map<Object, Object> result = redisTemplate.opsForHash().entries(key);
        
        assertEquals(2, result.size());
        assertEquals("李四", result.get("name"));
    }
}
```

### 2.3 List 操作测试

```java
@SpringBootTest
@ActiveProfiles("test")
@Import(EmbeddedRedisConfig.class)
class RedisListTest {
    
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    
    @BeforeEach
    void setUp() {
        redisTemplate.getConnectionFactory()
            .getConnection().flushDb();
    }
    
    @Test
    @DisplayName("测试 List 推入和弹出")
    void testListPushAndPop() {
        String key = "test:list";
        
        redisTemplate.opsForList().rightPush(key, "item1");
        redisTemplate.opsForList().rightPush(key, "item2");
        
        Object item = redisTemplate.opsForList().leftPop(key);
        
        assertEquals("item1", item);
    }
    
    @Test
    @DisplayName("测试 List 范围查询")
    void testListRange() {
        String key = "test:list:range";
        redisTemplate.opsForList().rightPushAll(key, "a", "b", "c", "d");
        
        List<Object> result = redisTemplate.opsForList().range(key, 0, 2);
        
        assertEquals(3, result.size());
        assertEquals("a", result.get(0));
    }
}
```

### 2.4 Set 操作测试

```java
@SpringBootTest
@ActiveProfiles("test")
@Import(EmbeddedRedisConfig.class)
class RedisSetTest {
    
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    
    @BeforeEach
    void setUp() {
        redisTemplate.getConnectionFactory()
            .getConnection().flushDb();
    }
    
    @Test
    @DisplayName("测试 Set 添加和获取")
    void testSetAddAndMembers() {
        String key = "test:set";
        
        redisTemplate.opsForSet().add(key, "Java", "Redis", "MySQL");
        Set<Object> members = redisTemplate.opsForSet().members(key);
        
        assertEquals(3, members.size());
        assertTrue(members.contains("Java"));
    }
    
    @Test
    @DisplayName("测试 Set 交集")
    void testSetIntersect() {
        String key1 = "test:set:1";
        String key2 = "test:set:2";
        
        redisTemplate.opsForSet().add(key1, "Java", "Redis", "MySQL");
        redisTemplate.opsForSet().add(key2, "Java", "Redis", "MongoDB");
        
        Set<Object> result = redisTemplate.opsForSet().intersect(key1, key2);
        
        assertEquals(2, result.size());
        assertTrue(result.contains("Java"));
        assertTrue(result.contains("Redis"));
    }
}
```

### 2.5 Sorted Set 操作测试

```java
@SpringBootTest
@ActiveProfiles("test")
@Import(EmbeddedRedisConfig.class)
class RedisZSetTest {
    
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    
    @BeforeEach
    void setUp() {
        redisTemplate.getConnectionFactory()
            .getConnection().flushDb();
    }
    
    @Test
    @DisplayName("测试 ZSet 添加和排名")
    void testZSetAddAndRank() {
        String key = "test:zset:ranking";
        
        redisTemplate.opsForZSet().add(key, "player1", 100);
        redisTemplate.opsForZSet().add(key, "player2", 200);
        redisTemplate.opsForZSet().add(key, "player3", 150);
        
        Long rank = redisTemplate.opsForZSet().reverseRank(key, "player2");
        
        assertEquals(0L, rank);
    }
    
    @Test
    @DisplayName("测试 ZSet 获取前N名")
    void testZSetTopN() {
        String key = "test:zset:top";
        
        redisTemplate.opsForZSet().add(key, "p1", 100);
        redisTemplate.opsForZSet().add(key, "p2", 200);
        redisTemplate.opsForZSet().add(key, "p3", 150);
        
        Set<Object> top2 = redisTemplate.opsForZSet().reverseRange(key, 0, 1);
        
        assertEquals(2, top2.size());
    }
}
```

---

## 三、实战测试场景

### 3.1 缓存测试

```java
@SpringBootTest
@ActiveProfiles("test")
@Import(EmbeddedRedisConfig.class)
class CacheTest {
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    
    @MockBean
    private UserMapper userMapper;
    
    @BeforeEach
    void setUp() {
        redisTemplate.getConnectionFactory()
            .getConnection().flushDb();
    }
    
    @Test
    @DisplayName("测试缓存未命中")
    void testCacheMiss() {
        Long userId = 1L;
        User user = new User(userId, "张三", "zhangsan@example.com");
        when(userMapper.selectById(userId)).thenReturn(user);
        
        User result = userService.getUserById(userId);
        
        assertNotNull(result);
        verify(userMapper, times(1)).selectById(userId);
    }
    
    @Test
    @DisplayName("测试缓存命中")
    void testCacheHit() {
        Long userId = 2L;
        User user = new User(userId, "李四", "lisi@example.com");
        String cacheKey = "user:info:" + userId;
        redisTemplate.opsForValue().set(cacheKey, user);
        
        User result = userService.getUserById(userId);
        
        assertNotNull(result);
        verify(userMapper, never()).selectById(userId);
    }
}
```

### 3.2 分布式锁测试

```java
@SpringBootTest
@ActiveProfiles("test")
@Import(EmbeddedRedisConfig.class)
class RedisLockTest {
    
    @Autowired
    private RedisLock redisLock;
    
    @Autowired
    private StringRedisTemplate stringRedisTemplate;
    
    @BeforeEach
    void setUp() {
        stringRedisTemplate.getConnectionFactory()
            .getConnection().flushDb();
    }
    
    @Test
    @DisplayName("测试获取锁成功")
    void testTryLockSuccess() {
        String lockKey = "lock:test:1";
        String lockValue = UUID.randomUUID().toString();
        
        boolean result = redisLock.tryLock(lockKey, lockValue, 30, TimeUnit.SECONDS);
        
        assertTrue(result);
        assertTrue(stringRedisTemplate.hasKey(lockKey));
    }
    
    @Test
    @DisplayName("测试获取锁失败")
    void testTryLockFail() {
        String lockKey = "lock:test:2";
        String lockValue1 = UUID.randomUUID().toString();
        String lockValue2 = UUID.randomUUID().toString();
        
        boolean result1 = redisLock.tryLock(lockKey, lockValue1, 30, TimeUnit.SECONDS);
        boolean result2 = redisLock.tryLock(lockKey, lockValue2, 30, TimeUnit.SECONDS);
        
        assertTrue(result1);
        assertFalse(result2);
    }
    
    @Test
    @DisplayName("测试释放锁")
    void testReleaseLock() {
        String lockKey = "lock:test:3";
        String lockValue = UUID.randomUUID().toString();
        redisLock.tryLock(lockKey, lockValue, 30, TimeUnit.SECONDS);
        
        boolean result = redisLock.releaseLock(lockKey, lockValue);
        
        assertTrue(result);
        assertFalse(stringRedisTemplate.hasKey(lockKey));
    }
}
```

### 3.3 限流器测试

```java
@SpringBootTest
@ActiveProfiles("test")
@Import(EmbeddedRedisConfig.class)
class RateLimiterTest {
    
    @Autowired
    private RedisRateLimiter rateLimiter;
    
    @Autowired
    private StringRedisTemplate stringRedisTemplate;
    
    @BeforeEach
    void setUp() {
        stringRedisTemplate.getConnectionFactory()
            .getConnection().flushDb();
    }
    
    @Test
    @DisplayName("测试限流未超过")
    void testRateLimitNotExceeded() {
        String key = "rate:limit:user:1";
        int limit = 5;
        
        for (int i = 0; i < limit; i++) {
            boolean result = rateLimiter.tryAcquire(key, limit, 60);
            assertTrue(result);
        }
    }
    
    @Test
    @DisplayName("测试限流超过")
    void testRateLimitExceeded() {
        String key = "rate:limit:user:2";
        int limit = 3;
        
        assertTrue(rateLimiter.tryAcquire(key, limit, 60));
        assertTrue(rateLimiter.tryAcquire(key, limit, 60));
        assertTrue(rateLimiter.tryAcquire(key, limit, 60));
        assertFalse(rateLimiter.tryAcquire(key, limit, 60));
    }
}
```

---

## 四、测试最佳实践

### 4.1 测试原则

✅ **隔离性** - 每个测试独立运行  
✅ **可重复** - 测试结果一致  
✅ **快速** - 使用嵌入式 Redis  
✅ **清理** - 测试前清空数据

### 4.2 常用注解

```java
@SpringBootTest              // Spring Boot 测试
@ActiveProfiles("test")      // 使用测试配置
@Import(EmbeddedRedisConfig.class)  // 导入配置
@BeforeEach                  // 每个测试前执行
@AfterEach                   // 每个测试后执行
@DisplayName("测试名称")      // 测试描述
@Test                        // 测试方法
@MockBean                    // Mock Bean
```

### 4.3 测试模板

```java
@SpringBootTest
@ActiveProfiles("test")
@Import(EmbeddedRedisConfig.class)
class YourTest {
    
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    
    @BeforeEach
    void setUp() {
        // 清空数据库
        redisTemplate.getConnectionFactory()
            .getConnection().flushDb();
    }
    
    @Test
    @DisplayName("测试描述")
    void testMethod() {
        // Given - 准备数据
        
        // When - 执行操作
        
        // Then - 验证结果
    }
}
```

---

**相关文档**:
- [Spring Data Redis 完整指南（第一部分）](Spring-Data-Redis-第一部分.md)
- [Spring Data Redis 完整指南（第二部分）](Spring-Data-Redis-第二部分.md)
- [Spring Data Redis 完整指南（第三部分）](Spring-Data-REDIS-第三部分.md)

**文档版本**: 1.0  
**更新日期**: 2025-10-23
