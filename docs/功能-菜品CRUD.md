# 菜品管理 CRUD 功能

## 功能概述

实现菜品的完整 CRUD 操作，包括新增、分页查询、修改、删除、启停用等功能。

## 接口列表

### 1. 新增菜品

**接口信息：**
- **请求路径：** `POST /admin/dish`
- **请求参数：** `DishDTO`（JSON 格式）
- **返回结果：** `Result<String>`

**请求示例：**
```json
{
  "name": "麻辣水煮鱼",
  "categoryId": 12,
  "price": 68.00,
  "image": "https://example.com/dish.jpg",
  "description": "精选鲜活草鱼",
  "status": 1,
  "flavors": [
    {
      "name": "辣度",
      "value": "[\"不辣\",\"微辣\",\"中辣\",\"重辣\"]"
    }
  ]
}
```

**业务逻辑：**
1. 插入菜品基本信息到 `dish` 表
2. 获取自动生成的菜品 ID
3. 批量插入口味数据到 `dish_flavor` 表
4. 使用事务保证数据一致性

---

### 2. 分页查询菜品

**接口信息：**
- **请求路径：** `GET /admin/dish/page`
- **请求参数：** 
  - `page`：页码
  - `pageSize`：每页记录数
  - `name`：菜品名称（模糊查询，可选）
  - `categoryId`：分类 ID（可选）
  - `status`：状态（可选）
- **返回结果：** `Result<PageResult>`

**请求示例：**
```
GET /admin/dish/page?page=1&pageSize=10&name=鱼&categoryId=12&status=1
```

**返回示例：**
```json
{
  "code": 1,
  "data": {
    "total": 25,
    "records": [
      {
        "id": 1,
        "name": "麻辣水煮鱼",
        "categoryId": 12,
        "categoryName": "川菜",
        "price": 68.00,
        "image": "https://example.com/dish.jpg",
        "description": "精选鲜活草鱼",
        "status": 1,
        "updateTime": "2025-10-22 20:00:00"
      }
    ]
  }
}
```

**业务逻辑：**
1. 使用 PageHelper 进行分页
2. 动态 SQL 支持多条件查询
3. 关联查询分类表获取分类名称
4. 按创建时间倒序排列

---

### 3. 根据 ID 查询菜品

**接口信息：**
- **请求路径：** `GET /admin/dish/{id}`
- **路径参数：** `id`（菜品 ID）
- **返回结果：** `Result<DishVO>`

**请求示例：**
```
GET /admin/dish/1
```

**返回示例：**
```json
{
  "code": 1,
  "data": {
    "id": 1,
    "name": "麻辣水煮鱼",
    "categoryId": 12,
    "price": 68.00,
    "image": "https://example.com/dish.jpg",
    "description": "精选鲜活草鱼",
    "status": 1,
    "flavors": [
      {
        "id": 1,
        "dishId": 1,
        "name": "辣度",
        "value": "[\"不辣\",\"微辣\",\"中辣\",\"重辣\"]"
      }
    ]
  }
}
```

**业务逻辑：**
1. 查询菜品基本信息
2. 查询关联的口味信息
3. 封装到 `DishVO` 返回

---

### 4. 修改菜品

**接口信息：**
- **请求路径：** `PUT /admin/dish`
- **请求参数：** `DishDTO`（JSON 格式，必须包含 `id`）
- **返回结果：** `Result<String>`

**请求示例：**
```json
{
  "id": 1,
  "name": "麻辣水煮鱼（升级版）",
  "categoryId": 12,
  "price": 88.00,
  "image": "https://example.com/dish-new.jpg",
  "description": "精选鲜活草鱼，升级配方",
  "status": 1,
  "flavors": [
    {
      "name": "辣度",
      "value": "[\"不辣\",\"微辣\",\"中辣\",\"重辣\",\"变态辣\"]"
    },
    {
      "name": "份量",
      "value": "[\"小份\",\"中份\",\"大份\"]"
    }
  ]
}
```

**业务逻辑：**
1. 更新菜品基本信息
2. 删除原有的所有口味数据
3. 重新插入新的口味数据
4. 使用事务保证数据一致性

---

### 5. 批量删除菜品

**接口信息：**
- **请求路径：** `DELETE /admin/dish`
- **请求参数：** `ids`（菜品 ID 列表，逗号分隔）
- **返回结果：** `Result<String>`

**请求示例：**
```
DELETE /admin/dish?ids=1,2,3
```

**业务逻辑：**
1. 检查菜品状态，起售中的菜品不能删除
2. 删除菜品基本信息
3. 删除关联的口味数据
4. 使用事务保证数据一致性

**异常处理：**
- 如果菜品正在起售，抛出 `DeletionNotAllowedException`

---

### 6. 启用或停用菜品

**接口信息：**
- **请求路径：** `POST /admin/dish/status/{status}`
- **路径参数：** `status`（0=停用，1=启用）
- **请求参数：** `id`（菜品 ID）
- **返回结果：** `Result<String>`

**请求示例：**
```
POST /admin/dish/status/0?id=1
```

**业务逻辑：**
1. 更新菜品的 `status` 字段
2. 自动填充更新时间和更新人

---

### 7. 根据分类 ID 查询菜品

**接口信息：**
- **请求路径：** `GET /admin/dish/list`
- **请求参数：** `categoryId`（分类 ID）
- **返回结果：** `Result<List<DishVO>>`

**请求示例：**
```
GET /admin/dish/list?categoryId=12
```

**返回示例：**
```json
{
  "code": 1,
  "data": [
    {
      "id": 1,
      "name": "麻辣水煮鱼",
      "price": 68.00,
      "flavors": [...]
    }
  ]
}
```

**业务逻辑：**
1. 查询指定分类下的所有起售菜品
2. 查询每个菜品的口味信息
3. 封装到 `DishVO` 列表返回

---

## 数据库设计

### dish 表（菜品表）

| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键，自增 |
| name | VARCHAR(32) | 菜品名称 |
| category_id | BIGINT | 分类 ID |
| price | DECIMAL(10,2) | 菜品价格 |
| image | VARCHAR(255) | 图片路径 |
| description | VARCHAR(255) | 描述信息 |
| status | INT | 状态（0=停售，1=起售） |
| create_time | DATETIME | 创建时间 |
| update_time | DATETIME | 更新时间 |
| create_user | BIGINT | 创建人 |
| update_user | BIGINT | 更新人 |

### dish_flavor 表（菜品口味表）

| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键，自增 |
| dish_id | BIGINT | 菜品 ID（外键） |
| name | VARCHAR(32) | 口味名称 |
| value | VARCHAR(255) | 口味值（JSON 字符串） |

---

## 技术要点

### 1. 批量插入优化

使用 MyBatis 的 `<foreach>` 标签实现批量插入，减少数据库交互次数：

```xml
<insert id="insertBatch">
    INSERT INTO dish_flavor (dish_id, name, value)
    VALUES
    <foreach collection="flavors" item="flavor" separator=",">
        (#{flavor.dishId}, #{flavor.name}, #{flavor.value})
    </foreach>
</insert>
```

**性能对比：**
- 循环单条插入：N 次数据库交互
- 批量插入：1 次数据库交互

### 2. 动态 SQL 查询

支持多条件组合查询：

```xml
<select id="pageQuery" resultType="com.sky.vo.DishVO">
    select d.*, c.name as categoryName
    from dish d
    left join category c on d.category_id = c.id
    <where>
        <if test="name != null and name != ''">
            and d.name like concat('%', #{name}, '%')
        </if>
        <if test="categoryId != null">
            and d.category_id = #{categoryId}
        </if>
        <if test="status != null">
            and d.status = #{status}
        </if>
    </where>
    order by d.create_time desc
</select>
```

### 3. 事务管理

使用 `@Transactional` 注解保证数据一致性：

```java
@Override
@Transactional
public void save(DishDTO dishDTO) {
    // 1. 插入菜品
    dishMapper.insert(dish);
    
    // 2. 插入口味
    dishFlavorMapper.insertBatch(flavors);
}
```

### 4. 自动填充

使用 AOP 自动填充公共字段：

```java
@AutoFill(value = OperationType.INSERT)
void insert(Dish dish);

@AutoFill(value = OperationType.UPDATE)
void update(Dish dish);
```

自动填充字段：
- `createTime`、`updateTime`
- `createUser`、`updateUser`

---

## 测试说明

### 使用 PowerShell 测试

运行测试脚本：
```powershell
cd D:\gym\realwaimai
.\test-dish-crud.ps1
```

测试脚本会自动执行以下测试：
1. ✅ 新增菜品
2. ✅ 分页查询
3. ✅ 根据 ID 查询
4. ✅ 修改菜品
5. ✅ 启停用菜品
6. ✅ 根据分类查询
7. ✅ 删除菜品

### 手动测试示例

```powershell
# 1. 登录
$login = @{username="admin";password="123456"} | ConvertTo-Json
$resp = Invoke-RestMethod -Uri "http://localhost:8080/admin/employee/login" -Method Post -ContentType "application/json" -Body $login
$token = $resp.data.token

# 2. 新增菜品
$headers = @{"token"=$token;"Content-Type"="application/json"}
$dish = @{
    name="测试菜品"
    categoryId=12
    price=68.00
    image="https://example.com/dish.jpg"
    status=1
    flavors=@(@{name="辣度";value="[`"微辣`",`"中辣`"]"})
} | ConvertTo-Json -Depth 10

Invoke-RestMethod -Uri "http://localhost:8080/admin/dish" -Method Post -Headers $headers -Body $dish
```

---

## 常见问题

### 1. 删除失败：菜品正在起售

**错误信息：** "起售中的菜品不能删除"

**解决方案：** 先停用菜品，再删除

```powershell
# 停用菜品
Invoke-RestMethod -Uri "http://localhost:8080/admin/dish/status/0?id=1" -Method Post -Headers $headers

# 删除菜品
Invoke-RestMethod -Uri "http://localhost:8080/admin/dish?ids=1" -Method Delete -Headers $headers
```

### 2. 口味数据格式错误

**错误：** `value` 字段必须是 JSON 字符串，不是数组对象

**错误示例：**
```json
{
  "name": "辣度",
  "value": ["微辣", "中辣"]  // ❌ 错误
}
```

**正确示例：**
```json
{
  "name": "辣度",
  "value": "[\"微辣\",\"中辣\"]"  // ✅ 正确
}
```

### 3. 分页查询返回空数据

**检查项：**
1. 确认数据库中有数据
2. 检查查询条件是否过于严格
3. 查看日志中的 SQL 语句

---

## 总结

菜品管理 CRUD 功能已完整实现，具有以下特点：

- ✅ **完整的 CRUD 操作**：新增、查询、修改、删除
- ✅ **批量操作优化**：批量插入、批量删除
- ✅ **动态查询**：支持多条件组合查询
- ✅ **事务管理**：保证数据一致性
- ✅ **自动填充**：公共字段自动填充
- ✅ **业务校验**：起售中的菜品不能删除
- ✅ **关联查询**：查询菜品时包含口味信息
- ✅ **详细日志**：方便调试和问题排查

后续可扩展功能：
- 菜品图片上传
- 菜品销量统计
- 菜品推荐算法
- 菜品库存管理
