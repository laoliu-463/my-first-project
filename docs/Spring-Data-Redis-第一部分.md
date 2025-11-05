# Spring Data Redis 完整指南（第一部分）

> **版本**: 1.0  
> **更新日期**: 2025-10-23  
> **适用版本**: Spring Boot 2.7+, Redis 5.0+

---

## 📚 目录

- [一、Spring Data Redis 简介](#一spring-data-redis-简介)
- [二、快速开始](#二快速开始)
- [三、核心配置](#三核心配置)
- [四、RedisTemplate 详解](#四redistemplate-详解)
- [五、序列化配置](#五序列化配置)

---

## 一、Spring Data Redis 简介

### 1.1 什么是 Spring Data Redis

Spring Data Redis 是 Spring Data 家族的一部分，提供了从 Spring 应用程序轻松配置和访问 Redis 的功能。

### 1.2 核心特性

| 特性 | 说明 |
|------|------|
| **连接管理** | 自动管理 Redis 连接池 |
| **模板操作** | 提供 RedisTemplate 简化操作 |
| **序列化** | 支持多种序列化方式 |
| **事务支持** | 支持 Redis 事务 |
| **发布订阅** | 支持消息发布订阅 |
| **缓存抽象** | 集成 Spring Cache |

### 1.3 核心组件

```
RedisTemplate          → 核心操作模板
StringRedisTemplate    → 专门操作字符串
RedisConnectionFactory → 连接工厂
RedisSerializer        → 序列化器
```

---

## 二、快速开始

### 2.1 添加依赖

#### Maven (pom.xml)

```xml
<dependencies>
    <!-- Spring Boot Redis Starter -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-data-redis</artifactId>
    </dependency>
    
    <!-- Lettuce 连接池（推荐） -->
    <dependency>
        <groupId>org.apache.commons</groupId>
        <artifactId>commons-pool2</artifactId>
    </dependency>
    
    <!-- Jackson 序列化 -->
    <dependency>
        <groupId>com.fasterxml.jackson.core</groupId>
        <artifactId>jackson-databind</artifactId>
    </dependency>
</dependencies>
```

#### Gradle (build.gradle)

```gradle
dependencies {
    implementation 'org.springframework.boot:spring-boot-starter-data-redis'
    implementation 'org.apache.commons:commons-pool2'
    implementation 'com.fasterxml.jackson.core:jackson-databind'
}
```

### 2.2 基本配置

#### application.yml

```yaml
spring:
  redis:
    # 单机配置
    host: localhost
    port: 6379
    password: your_password
    database: 0
    
    # 连接池配置（Lettuce）
    lettuce:
      pool:
        max-active: 8      # 最大连接数
        max-idle: 8        # 最大空闲连接
        min-idle: 0        # 最小空闲连接
        max-wait: -1ms     # 最大等待时间
    
    # 超时配置
    timeout: 3000ms
    connect-timeout: 3000ms
```

#### application.properties

```properties
# Redis 配置
spring.redis.host=localhost
spring.redis.port=6379
spring.redis.password=your_password
spring.redis.database=0

# 连接池配置
spring.redis.lettuce.pool.max-active=8
spring.redis.lettuce.pool.max-idle=8
spring.redis.lettuce.pool.min-idle=0
spring.redis.lettuce.pool.max-wait=-1ms

# 超时配置
spring.redis.timeout=3000ms
```

### 2.3 快速示例

```java
@RestController
@RequestMapping("/redis")
public class RedisController {
    
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    
    @Autowired
    private StringRedisTemplate stringRedisTemplate;
    
    // 设置值
    @PostMapping("/set")
    public String setValue(@RequestParam String key, @RequestParam String value) {
        stringRedisTemplate.opsForValue().set(key, value);
        return "Success";
    }
    
    // 获取值
    @GetMapping("/get")
    public String getValue(@RequestParam String key) {
        return stringRedisTemplate.opsForValue().get(key);
    }
    
    // 设置对象
    @PostMapping("/setObject")
    public String setObject(@RequestParam String key, @RequestBody User user) {
        redisTemplate.opsForValue().set(key, user);
        return "Success";
    }
    
    // 获取对象
    @GetMapping("/getObject")
    public User getObject(@RequestParam String key) {
        return (User) redisTemplate.opsForValue().get(key);
    }
}
```

---

## 三、核心配置

### 3.1 Redis 配置类

```java
@Configuration
public class RedisConfig {
    
    /**
     * RedisTemplate 配置
     */
    @Bean
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory factory) {
        RedisTemplate<String, Object> template = new RedisTemplate<>();
        template.setConnectionFactory(factory);
        
        // 设置序列化器
        Jackson2JsonRedisSerializer<Object> jackson2JsonRedisSerializer = 
            new Jackson2JsonRedisSerializer<>(Object.class);
        
        ObjectMapper om = new ObjectMapper();
        om.setVisibility(PropertyAccessor.ALL, JsonAutoDetect.Visibility.ANY);
        om.activateDefaultTyping(LaissezFaireSubTypeValidator.instance,
            ObjectMapper.DefaultTyping.NON_FINAL, JsonTypeInfo.As.PROPERTY);
        jackson2JsonRedisSerializer.setObjectMapper(om);
        
        // String 序列化
        StringRedisSerializer stringRedisSerializer = new StringRedisSerializer();
        
        // key 采用 String 序列化
        template.setKeySerializer(stringRedisSerializer);
        // hash 的 key 也采用 String 序列化
        template.setHashKeySerializer(stringRedisSerializer);
        // value 采用 jackson 序列化
        template.setValueSerializer(jackson2JsonRedisSerializer);
        // hash 的 value 采用 jackson 序列化
        template.setHashValueSerializer(jackson2JsonRedisSerializer);
        
        template.afterPropertiesSet();
        return template;
    }
    
    /**
     * StringRedisTemplate 配置（可选，Spring Boot 会自动配置）
     */
    @Bean
    public StringRedisTemplate stringRedisTemplate(RedisConnectionFactory factory) {
        return new StringRedisTemplate(factory);
    }
}
```

### 3.2 集群配置

```yaml
spring:
  redis:
    cluster:
      nodes:
        - 192.168.1.1:6379
        - 192.168.1.2:6379
        - 192.168.1.3:6379
      max-redirects: 3
    password: your_password
    lettuce:
      pool:
        max-active: 8
        max-idle: 8
        min-idle: 0
```

```java
@Configuration
public class RedisClusterConfig {
    
    @Value("${spring.redis.cluster.nodes}")
    private List<String> clusterNodes;
    
    @Value("${spring.redis.password}")
    private String password;
    
    @Bean
    public RedisConnectionFactory redisConnectionFactory() {
        RedisClusterConfiguration clusterConfig = new RedisClusterConfiguration(clusterNodes);
        clusterConfig.setPassword(RedisPassword.of(password));
        
        LettuceConnectionFactory factory = new LettuceConnectionFactory(clusterConfig);
        return factory;
    }
}
```

### 3.3 哨兵配置

```yaml
spring:
  redis:
    sentinel:
      master: mymaster
      nodes:
        - 192.168.1.1:26379
        - 192.168.1.2:26379
        - 192.168.1.3:26379
    password: your_password
```

---

## 四、RedisTemplate 详解

### 4.1 核心操作接口

```java
// String 操作
ValueOperations<String, Object> opsForValue()

// Hash 操作
HashOperations<String, Object, Object> opsForHash()

// List 操作
ListOperations<String, Object> opsForList()

// Set 操作
SetOperations<String, Object> opsForSet()

// Sorted Set 操作
ZSetOperations<String, Object> opsForZSet()
```

### 4.2 String 操作

```java
@Service
public class RedisStringService {
    
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    
    /**
     * 设置值
     */
    public void set(String key, Object value) {
        redisTemplate.opsForValue().set(key, value);
    }
    
    /**
     * 设置值（带过期时间）
     */
    public void setWithExpire(String key, Object value, long timeout, TimeUnit unit) {
        redisTemplate.opsForValue().set(key, value, timeout, unit);
    }
    
    /**
     * 获取值
     */
    public Object get(String key) {
        return redisTemplate.opsForValue().get(key);
    }
    
    /**
     * 仅当 key 不存在时设置
     */
    public Boolean setIfAbsent(String key, Object value) {
        return redisTemplate.opsForValue().setIfAbsent(key, value);
    }
    
    /**
     * 自增
     */
    public Long increment(String key) {
        return redisTemplate.opsForValue().increment(key);
    }
    
    /**
     * 自增指定值
     */
    public Long incrementBy(String key, long delta) {
        return redisTemplate.opsForValue().increment(key, delta);
    }
    
    /**
     * 自减
     */
    public Long decrement(String key) {
        return redisTemplate.opsForValue().decrement(key);
    }
    
    /**
     * 批量设置
     */
    public void multiSet(Map<String, Object> map) {
        redisTemplate.opsForValue().multiSet(map);
    }
    
    /**
     * 批量获取
     */
    public List<Object> multiGet(Collection<String> keys) {
        return redisTemplate.opsForValue().multiGet(keys);
    }
}
```

### 4.3 Hash 操作

```java
@Service
public class RedisHashService {
    
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    
    /**
     * 设置 Hash 字段
     */
    public void hSet(String key, String field, Object value) {
        redisTemplate.opsForHash().put(key, field, value);
    }
    
    /**
     * 获取 Hash 字段
     */
    public Object hGet(String key, String field) {
        return redisTemplate.opsForHash().get(key, field);
    }
    
    /**
     * 批量设置 Hash 字段
     */
    public void hSetAll(String key, Map<String, Object> map) {
        redisTemplate.opsForHash().putAll(key, map);
    }
    
    /**
     * 获取所有字段和值
     */
    public Map<Object, Object> hGetAll(String key) {
        return redisTemplate.opsForHash().entries(key);
    }
    
    /**
     * 删除 Hash 字段
     */
    public Long hDelete(String key, Object... fields) {
        return redisTemplate.opsForHash().delete(key, fields);
    }
    
    /**
     * 判断字段是否存在
     */
    public Boolean hExists(String key, String field) {
        return redisTemplate.opsForHash().hasKey(key, field);
    }
    
    /**
     * 获取字段数量
     */
    public Long hSize(String key) {
        return redisTemplate.opsForHash().size(key);
    }
    
    /**
     * 字段值自增
     */
    public Long hIncrement(String key, String field, long delta) {
        return redisTemplate.opsForHash().increment(key, field, delta);
    }
    
    /**
     * 获取所有字段名
     */
    public Set<Object> hKeys(String key) {
        return redisTemplate.opsForHash().keys(key);
    }
    
    /**
     * 获取所有值
     */
    public List<Object> hValues(String key) {
        return redisTemplate.opsForHash().values(key);
    }
}
```

---

## 五、序列化配置

### 5.1 常用序列化器

| 序列化器 | 说明 | 适用场景 |
|---------|------|---------|
| **StringRedisSerializer** | 字符串序列化 | Key 序列化 |
| **JdkSerializationRedisSerializer** | JDK 序列化（默认） | 不推荐使用 |
| **Jackson2JsonRedisSerializer** | JSON 序列化 | Value 序列化 |
| **GenericJackson2JsonRedisSerializer** | 通用 JSON 序列化 | 包含类型信息 |
| **GenericToStringSerializer** | 通用字符串序列化 | 简单类型 |

### 5.2 推荐配置

```java
@Configuration
public class RedisSerializerConfig {
    
    @Bean
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory factory) {
        RedisTemplate<String, Object> template = new RedisTemplate<>();
        template.setConnectionFactory(factory);
        
        // JSON 序列化配置
        GenericJackson2JsonRedisSerializer jsonSerializer = 
            new GenericJackson2JsonRedisSerializer();
        
        // String 序列化配置
        StringRedisSerializer stringSerializer = new StringRedisSerializer();
        
        // Key 使用 String 序列化
        template.setKeySerializer(stringSerializer);
        template.setHashKeySerializer(stringSerializer);
        
        // Value 使用 JSON 序列化
        template.setValueSerializer(jsonSerializer);
        template.setHashValueSerializer(jsonSerializer);
        
        template.afterPropertiesSet();
        return template;
    }
}
```

### 5.3 自定义序列化器

```java
public class FastJsonRedisSerializer<T> implements RedisSerializer<T> {
    
    private Class<T> clazz;
    
    public FastJsonRedisSerializer(Class<T> clazz) {
        this.clazz = clazz;
    }
    
    @Override
    public byte[] serialize(T t) throws SerializationException {
        if (t == null) {
            return new byte[0];
        }
        return JSON.toJSONString(t, SerializerFeature.WriteClassName)
            .getBytes(StandardCharsets.UTF_8);
    }
    
    @Override
    public T deserialize(byte[] bytes) throws SerializationException {
        if (bytes == null || bytes.length == 0) {
            return null;
        }
        String str = new String(bytes, StandardCharsets.UTF_8);
        return JSON.parseObject(str, clazz);
    }
}
```

---

**继续阅读**: [Spring Data Redis 完整指南（第二部分）](Spring-Data-Redis-第二部分.md)

**文档版本**: 1.0  
**更新日期**: 2025-10-23
