# API 接口路径规范文档

## 📌 规范概述

本文档定义了苍穹外卖项目的 API 接口路径命名规范，确保接口设计的一致性和可维护性。

---

## 🎯 核心规范

### 1. 路径前缀规范

所有 API 接口必须使用明确的路径前缀来区分不同的客户端：

| 端类型 | 路径前缀 | 说明 | 认证要求 | 示例 |
|--------|---------|------|---------|------|
| **管理端** | `/admin` | 管理后台使用的接口 | ✅ 需要 JWT 认证 | `/admin/employee/login` |
| **用户端** | `/user` | 小程序端使用的接口 | 部分接口需要认证 | `/user/shop/status` |

### 2. 设计原则

#### ✅ 强制规范
1. **管理端接口必须使用 `/admin` 前缀**
   - 所有管理后台的接口统一使用 `/admin` 开头
   - 例如：`/admin/employee`、`/admin/category`、`/admin/dish`

2. **用户端接口必须使用 `/user` 前缀**
   - 所有小程序端的接口统一使用 `/user` 开头
   - 例如：`/user/shop`、`/user/order`、`/user/address`

3. **禁止混用前缀**
   - 不允许在同一个 Controller 中混合使用不同的前缀
   - 管理端和用户端必须分别创建独立的 Controller

#### ✅ 推荐规范
1. **使用 RESTful 风格**
   - GET：查询操作
   - POST：新增操作
   - PUT：修改操作
   - DELETE：删除操作

2. **路径命名使用小写**
   - 使用小写字母和连字符（-）
   - 例如：`/admin/dish-flavor`、`/user/shopping-cart`

3. **资源名称使用复数形式**
   - 例如：`/admin/employees`、`/user/orders`

---

## 📋 实际应用示例

### 示例 1：员工管理模块

#### 管理端接口（/admin 前缀）
```
POST   /admin/employee/login          # 员工登录
POST   /admin/employee                # 新增员工
GET    /admin/employee/page           # 分页查询员工
GET    /admin/employee/{id}           # 根据 ID 查询员工
PUT    /admin/employee                # 修改员工信息
POST   /admin/employee/status/{status} # 启用禁用员工
```

### 示例 2：店铺营业状态模块

#### 管理端接口（/admin 前缀）
```
PUT    /admin/shop/{status}           # 设置营业状态
GET    /admin/shop/status             # 查询营业状态
```

#### 用户端接口（/user 前缀）
```
GET    /user/shop/status              # 查询营业状态
```

### 示例 3：菜品管理模块

#### 管理端接口（/admin 前缀）
```
POST   /admin/dish                    # 新增菜品
GET    /admin/dish/page               # 分页查询菜品
GET    /admin/dish/{id}               # 根据 ID 查询菜品
PUT    /admin/dish                    # 修改菜品
DELETE /admin/dish                    # 批量删除菜品
POST   /admin/dish/status/{status}    # 启用禁用菜品
```

#### 用户端接口（/user 前缀）
```
GET    /user/dish/list                # 查询菜品列表
GET    /user/dish/{id}                # 查询菜品详情
```

---

## 🔧 代码实现规范

### 1. Controller 类命名

#### 管理端 Controller
```java
@RestController("adminShopController")  // 使用 @RestController 的 value 属性区分
@RequestMapping("/admin/shop")          // 使用 /admin 前缀
@Api(tags = "店铺管理接口")
public class ShopController {
    // 管理端接口实现
}
```

#### 用户端 Controller
```java
@RestController("userShopController")   // 使用不同的 bean 名称
@RequestMapping("/user/shop")           // 使用 /user 前缀
@Api(tags = "C端-店铺管理接口")
public class ShopController {
    // 用户端接口实现
}
```

### 2. 包结构规范

```
com.sky.controller
├── admin/                    # 管理端控制器包
│   ├── EmployeeController.java
│   ├── CategoryController.java
│   ├── DishController.java
│   └── ShopController.java
└── user/                     # 用户端控制器包
    ├── ShopController.java
    ├── DishController.java
    └── OrderController.java
```

### 3. 完整示例代码

#### 管理端 Controller 示例
```java
package com.sky.controller.admin;

import com.sky.result.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * 店铺管理控制器（管理端）
 */
@RestController("adminShopController")
@RequestMapping("/admin/shop")
@Api(tags = "店铺管理接口")
@Slf4j
public class ShopController {

    @PutMapping("/{status}")
    @ApiOperation("设置店铺营业状态")
    public Result setStatus(@PathVariable Integer status) {
        // 实现代码
        return Result.success();
    }

    @GetMapping("/status")
    @ApiOperation("查询店铺营业状态")
    public Result<Integer> getStatus() {
        // 实现代码
        return Result.success(1);
    }
}
```

#### 用户端 Controller 示例
```java
package com.sky.controller.user;

import com.sky.result.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * 店铺管理控制器（用户端）
 */
@RestController("userShopController")
@RequestMapping("/user/shop")
@Api(tags = "C端-店铺管理接口")
@Slf4j
public class ShopController {

    @GetMapping("/status")
    @ApiOperation("查询店铺营业状态")
    public Result<Integer> getStatus() {
        // 实现代码
        return Result.success(1);
    }
}
```

---

## 🔐 权限控制规范

### 1. 拦截器配置

管理端接口需要配置 JWT 拦截器：

```java
@Configuration
public class WebMvcConfiguration extends WebMvcConfigurationSupport {

    @Autowired
    private JwtTokenAdminInterceptor jwtTokenAdminInterceptor;

    @Override
    protected void addInterceptors(InterceptorRegistry registry) {
        log.info("开始注册自定义拦截器...");
        registry.addInterceptor(jwtTokenAdminInterceptor)
                .addPathPatterns("/admin/**")           // 拦截所有 /admin 开头的请求
                .excludePathPatterns("/admin/employee/login");  // 排除登录接口
    }
}
```

### 2. 认证要求

| 路径前缀 | 认证要求 | 说明 |
|---------|---------|------|
| `/admin/**` | ✅ 需要 JWT Token | 除登录接口外，所有管理端接口都需要认证 |
| `/user/**` | 部分需要 | 根据业务需求决定是否需要认证 |

---

## 📊 接口命名规范总结

### URL 路径组成
```
/{端前缀}/{模块名}/{资源名}/{操作}
```

### 示例分析
```
PUT /admin/shop/1
│   │     │    │
│   │     │    └─ 路径参数（营业状态）
│   │     └────── 资源名称（shop）
│   └──────────── 模块/功能（shop）
└──────────────── 端前缀（admin）
```

---

## ✅ 检查清单

在创建新接口时，请确认以下事项：

- [ ] 是否使用了正确的路径前缀（`/admin` 或 `/user`）
- [ ] Controller 类是否放在正确的包下（`admin` 或 `user`）
- [ ] `@RestController` 的 value 属性是否设置了唯一的 bean 名称
- [ ] `@RequestMapping` 是否包含了正确的前缀
- [ ] 是否遵循了 RESTful 风格
- [ ] 路径命名是否使用小写
- [ ] 是否配置了正确的权限控制

---

## ❌ 常见错误示例

### 错误 1：缺少路径前缀
```java
// ❌ 错误：没有使用 /admin 或 /user 前缀
@RequestMapping("/shop")

// ✅ 正确：使用 /admin 前缀
@RequestMapping("/admin/shop")
```

### 错误 2：混用路径前缀
```java
// ❌ 错误：在同一个 Controller 中混用不同前缀
@RequestMapping("/admin/shop")
public class ShopController {
    @GetMapping("/user/status")  // 错误！
    public Result getStatus() { }
}

// ✅ 正确：分别创建不同的 Controller
@RequestMapping("/admin/shop")
public class AdminShopController { }

@RequestMapping("/user/shop")
public class UserShopController { }
```

### 错误 3：Controller bean 名称冲突
```java
// ❌ 错误：两个 Controller 使用相同的类名，会导致 bean 冲突
@RestController
@RequestMapping("/admin/shop")
public class ShopController { }

@RestController
@RequestMapping("/user/shop")
public class ShopController { }  // 冲突！

// ✅ 正确：使用 @RestController 的 value 属性指定不同的 bean 名称
@RestController("adminShopController")
@RequestMapping("/admin/shop")
public class ShopController { }

@RestController("userShopController")
@RequestMapping("/user/shop")
public class ShopController { }
```

---

## 📚 相关文档

- [店铺营业状态功能设计文档](./功能-店铺状态.md)
- [店铺营业状态 API 文档](./API-店铺状态.md)
- [员工管理功能文档](./功能-员工登录.md)

---

## 📝 版本历史

| 版本 | 日期 | 说明 |
|------|------|------|
| v1.0 | 2025-10-24 | 初始版本，定义接口路径规范 |

---

**文档维护者**：开发团队  
**最后更新**：2025-10-24
