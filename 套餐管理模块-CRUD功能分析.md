# 套餐管理模块 - CRUD功能分析报告

## 📊 当前实现情况总览

### ✅ 已实现的功能

| 功能 | Controller | Service | Mapper | XML | 状态 |
|------|-----------|---------|--------|-----|------|
| **分页查询** | ✅ | ✅ | ✅ | ✅ | ✅ 完整实现 |
| **按分类查询（带缓存）** | ❌ | ✅ | ✅ | ✅ | ⚠️ 缺少Controller |
| **根据ID查询详情** | ❌ | ✅ | ✅ | ✅ | ⚠️ 缺少Controller |
| **清理缓存** | ❌ | ✅ | - | - | ⚠️ 缺少Controller |

### ❌ 缺失的功能

| 功能 | Controller | Service | Mapper | XML | 状态 |
|------|-----------|---------|--------|-----|------|
| **新增套餐** | ❌ | ❌ | ✅ | ✅ | ❌ 需要实现 |
| **修改套餐** | ❌ | ❌ | ✅ | ✅ | ❌ 需要实现 |
| **删除套餐** | ❌ | ❌ | ✅ | - | ❌ 需要实现 |
| **批量删除** | ❌ | ❌ | ✅ | - | ❌ 需要实现 |
| **启用/停用** | ❌ | ❌ | ✅ | ✅ | ❌ 需要实现 |

---

## 📁 文件结构

### 1. Controller层

**AdminSetmealController.java**
```java
@RestController("adminSetmealController")
@RequestMapping("/admin/setmeal")
public class SetmealController {
    
    // ✅ 已实现
    @GetMapping("/page")
    public Result<PageResult> page(SetmealPageQueryDTO setmealPageQueryDTO)
    
    // ❌ 缺失以下方法
    // POST    /admin/setmeal          - 新增套餐
    // PUT     /admin/setmeal          - 修改套餐
    // DELETE  /admin/setmeal          - 批量删除
    // GET     /admin/setmeal/{id}     - 根据ID查询
    // POST    /admin/setmeal/status/{status} - 启用/停用
}
```

---

### 2. Service层

**SetmealService.java 接口**
```java
public interface SetmealService {
    // ✅ 已有方法
    List<SetmealVO> listByCategoryId(Long categoryId);  // 按分类查询（带缓存）
    SetmealVO getByIdWithDish(Long id);                  // 根据ID查询详情
    void cleanCache(Long categoryId);                    // 清理缓存
    PageResult pageQuery(SetmealPageQueryDTO dto);       // 分页查询
    
    // ❌ 缺失方法
    // void save(SetmealDTO setmealDTO);                 // 新增套餐
    // void update(SetmealDTO setmealDTO);               // 修改套餐
    // void deleteBatch(List<Long> ids);                 // 批量删除
    // void startOrStop(Integer status, Long id);        // 启用/停用
}
```

**SetmealServiceImpl.java 实现**
```java
@Service
public class SetmealServiceImpl implements SetmealService {
    
    // ✅ 已实现 - 分页查询
    public PageResult pageQuery(SetmealPageQueryDTO dto) {
        PageHelper.startPage(dto.getPage(), dto.getPageSize());
        Page<Setmeal> page = (Page<Setmeal>) setmealMapper.list(setmeal);
        // ... 转换为VO
        return new PageResult(page.getTotal(), records);
    }
    
    // ✅ 已实现 - 按分类查询（带Redis缓存）
    public List<SetmealVO> listByCategoryId(Long categoryId) {
        // 先查Redis缓存
        // 缓存未命中，查数据库
        // 存入Redis
    }
    
    // ✅ 已实现 - 根据ID查询详情
    public SetmealVO getByIdWithDish(Long id) {
        // 查询套餐基本信息
        // 查询套餐菜品关系
    }
    
    // ✅ 已实现 - 清理缓存
    public void cleanCache(Long categoryId) {
        // 清理指定分类或全部缓存
    }
    
    // ❌ 需要实现的方法
    // - save()
    // - update()
    // - deleteBatch()
    // - startOrStop()
}
```

---

### 3. Mapper层（✅ 完整）

**SetmealMapper.java**
```java
@Mapper
public interface SetmealMapper {
    // ✅ 所有基础方法都已定义
    void insert(Setmeal setmeal);                      // 新增
    void update(Setmeal setmeal);                      // 修改
    void deleteById(Long setmealId);                   // 删除
    Setmeal getById(Long id);                          // 根据ID查询
    List<Setmeal> list(Setmeal setmeal);              // 条件查询
    Page<SetmealVO> pageQuery(SetmealPageQueryDTO);   // 分页查询
    SetmealVO getByIdWithDish(Long id);               // 查询套餐及菜品
    Integer countByCategoryId(Long categoryId);       // 统计数量
}
```

**SetmealDishMapper.java**
```java
@Mapper
public interface SetmealDishMapper {
    // ✅ 套餐菜品关系管理
    void insertBatch(List<SetmealDish> setmealDishes);     // 批量插入
    void deleteBySetmealId(Long setmealId);                // 删除关联关系
    List<SetmealDish> getBySetmealId(Long setmealId);     // 查询关联菜品
    List<Long> getSetmealIdsByDishIds(List<Long> dishIds); // 根据菜品ID查套餐
}
```

**SetmealMapper.xml**
```xml
<!-- ✅ SQL实现完整 -->
<insert id="insert">...</insert>
<update id="update">...</update>
<select id="pageQuery">...</select>
<select id="getByIdWithDish">...</select>
<select id="list">...</select>
```

---

## 🎯 需要实现的功能详细说明

### 1. 新增套餐（save）

**Controller:**
```java
@PostMapping
@ApiOperation("新增套餐")
public Result<String> save(@RequestBody SetmealDTO setmealDTO) {
    log.info("新增套餐：{}", setmealDTO);
    setmealService.save(setmealDTO);
    return Result.success();
}
```

**Service:**
```java
@Transactional
public void save(SetmealDTO setmealDTO) {
    // 1. 保存套餐基本信息
    Setmeal setmeal = new Setmeal();
    BeanUtils.copyProperties(setmealDTO, setmeal);
    setmeal.setStatus(StatusConstant.DISABLE);  // 默认停售
    setmealMapper.insert(setmeal);
    
    // 2. 保存套餐菜品关系
    Long setmealId = setmeal.getId();
    List<SetmealDish> setmealDishes = setmealDTO.getSetmealDishes();
    if (setmealDishes != null && !setmealDishes.isEmpty()) {
        setmealDishes.forEach(dish -> dish.setSetmealId(setmealId));
        setmealDishMapper.insertBatch(setmealDishes);
    }
    
    // 3. 清理缓存
    cleanCache(setmealDTO.getCategoryId());
}
```

---

### 2. 修改套餐（update）

**Controller:**
```java
@PutMapping
@ApiOperation("修改套餐")
public Result<String> update(@RequestBody SetmealDTO setmealDTO) {
    log.info("修改套餐：{}", setmealDTO);
    setmealService.update(setmealDTO);
    return Result.success();
}
```

**Service:**
```java
@Transactional
public void update(SetmealDTO setmealDTO) {
    // 1. 更新套餐基本信息
    Setmeal setmeal = new Setmeal();
    BeanUtils.copyProperties(setmealDTO, setmeal);
    setmealMapper.update(setmeal);
    
    // 2. 删除原有的套餐菜品关系
    setmealDishMapper.deleteBySetmealId(setmealDTO.getId());
    
    // 3. 重新插入套餐菜品关系
    List<SetmealDish> setmealDishes = setmealDTO.getSetmealDishes();
    if (setmealDishes != null && !setmealDishes.isEmpty()) {
        setmealDishes.forEach(dish -> dish.setSetmealId(setmealDTO.getId()));
        setmealDishMapper.insertBatch(setmealDishes);
    }
    
    // 4. 清理缓存
    cleanCache(setmealDTO.getCategoryId());
}
```

---

### 3. 批量删除套餐（deleteBatch）

**Controller:**
```java
@DeleteMapping
@ApiOperation("批量删除套餐")
public Result<String> delete(@RequestParam List<Long> ids) {
    log.info("批量删除套餐：{}", ids);
    setmealService.deleteBatch(ids);
    return Result.success();
}
```

**Service:**
```java
@Transactional
public void deleteBatch(List<Long> ids) {
    // 检查套餐是否能够删除（是否在起售中）
    for (Long id : ids) {
        Setmeal setmeal = setmealMapper.getById(id);
        if (setmeal != null && StatusConstant.ENABLE.equals(setmeal.getStatus())) {
            throw new SetmealEnableFailedException("套餐在起售中，不能删除");
        }
    }
    
    // 删除套餐和菜品关联关系
    for (Long id : ids) {
        setmealMapper.deleteById(id);
        setmealDishMapper.deleteBySetmealId(id);
    }
    
    // 清理所有缓存
    cleanCache(null);
}
```

---

### 4. 根据ID查询套餐（getById）

**Controller:**
```java
@GetMapping("/{id}")
@ApiOperation("根据id查询套餐")
public Result<SetmealVO> getById(@PathVariable Long id) {
    log.info("根据id查询套餐：{}", id);
    SetmealVO setmealVO = setmealService.getByIdWithDish(id);
    return Result.success(setmealVO);
}
```

**Service:**
```java
// ✅ 已实现
public SetmealVO getByIdWithDish(Long id) {
    Setmeal setmeal = setmealMapper.getById(id);
    List<SetmealDish> setmealDishes = setmealDishMapper.getBySetmealId(id);
    SetmealVO setmealVO = new SetmealVO();
    BeanUtils.copyProperties(setmeal, setmealVO);
    setmealVO.setSetmealDishes(setmealDishes);
    return setmealVO;
}
```

---

### 5. 启用/停用套餐（startOrStop）

**Controller:**
```java
@PostMapping("/status/{status}")
@ApiOperation("启用或停用套餐")
public Result<String> startOrStop(@PathVariable Integer status, Long id) {
    log.info("启用或停用套餐：status={}, id={}", status, id);
    setmealService.startOrStop(status, id);
    return Result.success();
}
```

**Service:**
```java
@Transactional
public void startOrStop(Integer status, Long id) {
    // 如果是启用操作，需要检查套餐内的菜品是否都在起售状态
    if (StatusConstant.ENABLE.equals(status)) {
        List<SetmealDish> setmealDishes = setmealDishMapper.getBySetmealId(id);
        for (SetmealDish setmealDish : setmealDishes) {
            Dish dish = dishMapper.getById(setmealDish.getDishId());
            if (dish != null && StatusConstant.DISABLE.equals(dish.getStatus())) {
                throw new SetmealEnableFailedException("套餐内包含未启售菜品，无法启售");
            }
        }
    }
    
    // 更新套餐状态
    Setmeal setmeal = Setmeal.builder()
            .id(id)
            .status(status)
            .build();
    setmealMapper.update(setmeal);
    
    // 清理缓存
    Setmeal sm = setmealMapper.getById(id);
    if (sm != null) {
        cleanCache(sm.getCategoryId());
    }
}
```

---

## 🎨 特色功能

### 1. Redis 缓存机制

```java
// ✅ 已实现
public List<SetmealVO> listByCategoryId(Long categoryId) {
    // 1. 先从Redis查询
    String key = RedisConstant.SETMEAL_KEY + categoryId;
    List<SetmealVO> cachedList = (List<SetmealVO>) redisTemplate.opsForValue().get(key);
    
    if (cachedList != null) {
        return cachedList;  // 缓存命中
    }
    
    // 2. 缓存未命中，查数据库
    List<Setmeal> setmealList = setmealMapper.list(...);
    
    // 3. 存入Redis
    redisTemplate.opsForValue().set(key, setmealVOList);
    
    return setmealVOList;
}

// ✅ 已实现
public void cleanCache(Long categoryId) {
    if (categoryId != null) {
        // 清理指定分类缓存
        redisTemplate.delete(RedisConstant.SETMEAL_KEY + categoryId);
    } else {
        // 清理所有套餐缓存
        Set<String> keys = redisTemplate.keys(RedisConstant.SETMEAL_KEY + "*");
        redisTemplate.delete(keys);
    }
}
```

**缓存清理时机：**
- 新增套餐 → 清理对应分类缓存
- 修改套餐 → 清理对应分类缓存
- 删除套餐 → 清理所有缓存
- 启用/停用 → 清理对应分类缓存

---

## 📊 实体关系

```
Setmeal (套餐)
├── id
├── category_id    →  Category
├── name
├── price
├── status
├── description
└── image

SetmealDish (套餐菜品关系)
├── id
├── setmeal_id    →  Setmeal
├── dish_id       →  Dish
├── name
├── price
└── copies
```

---

## ✅ 实现清单

### 需要实现的方法

**Controller层（SetmealController.java）**
- [ ] save() - 新增套餐
- [ ] update() - 修改套餐  
- [ ] delete() - 批量删除套餐
- [ ] getById() - 根据ID查询套餐
- [ ] startOrStop() - 启用/停用套餐

**Service接口层（SetmealService.java）**
- [ ] void save(SetmealDTO setmealDTO);
- [ ] void update(SetmealDTO setmealDTO);
- [ ] void deleteBatch(List<Long> ids);
- [ ] void startOrStop(Integer status, Long id);

**Service实现层（SetmealServiceImpl.java）**
- [ ] save() 实现
- [ ] update() 实现
- [ ] deleteBatch() 实现
- [ ] startOrStop() 实现

---

## 🔧 依赖的Mapper方法（✅ 已有）

- ✅ setmealMapper.insert()
- ✅ setmealMapper.update()
- ✅ setmealMapper.deleteById()
- ✅ setmealMapper.getById()
- ✅ setmealDishMapper.insertBatch()
- ✅ setmealDishMapper.deleteBySetmealId()
- ✅ setmealDishMapper.getBySetmealId()

---

## 🎯 总结

### 现状
- ✅ Mapper层和XML完整
- ✅ Service层有基础查询和缓存功能
- ⚠️ 缺少完整的CRUD操作
- ❌ Controller层功能严重不足

### 优先级
1. **高优先级**：新增、修改、删除套餐（核心CRUD）
2. **中优先级**：启用/停用功能
3. **低优先级**：补充Controller中的查询接口

### 建议
参考菜品管理模块的实现，套餐管理模块也需要完整实现所有CRUD功能，才能在前端正常使用。

