# 用户下单功能 - 快速指南

> 从购物车创建订单 | 3分钟上手

## 🎯 功能说明

用户可以将购物车中的商品提交订单，选择收货地址和支付方式，系统自动计算订单金额并生成订单。

## ⚡ 快速开始

### 步骤1：准备工作

**1.1 登录获取token**
```http
POST http://localhost:8080/user/user/login
Content-Type: application/json

{
  "code": "test123"
}
```

**1.2 确保购物车有商品**
```http
GET http://localhost:8080/user/shoppingCart/list
token: <登录token>
```

**1.3 确保有收货地址**
```http
GET http://localhost:8080/user/addressBook/list
token: <登录token>
```

### 步骤2：提交订单

```http
POST http://localhost:8080/user/order/submit
Content-Type: application/json
token: <登录token>

{
  "addressBookId": 1,
  "payMethod": 1,
  "remark": "请尽快送达"
}
```

**请求参数：**
- `addressBookId`：地址簿ID（必填）
- `payMethod`：支付方式（1微信 2支付宝）
- `remark`：备注（可选）

**响应示例：**
```json
{
  "code": 1,
  "data": {
    "orderNumber": "1730095200000",
    "orderAmount": 168.00,
    "orderTime": "2025-10-28T10:00:00"
  }
}
```

### 步骤3：查看订单

```http
GET http://localhost:8080/user/order/orderDetail/1
token: <登录token>
```

## 📊 订单状态

| 状态值 | 说明 | 可操作 |
|-------|------|--------|
| 1 | 待付款 | 取消订单、支付 |
| 2 | 待接单 | 取消订单 |
| 3 | 已接单 | 催单 |
| 4 | 派送中 | 催单 |
| 5 | 已完成 | 再来一单 |
| 6 | 已取消 | 再来一单 |

## 💰 支付方式

| 值 | 说明 |
|----|------|
| 1 | 微信支付 |
| 2 | 支付宝 |

## 🔄 完整业务流程

### 1. 添加商品到购物车

```http
POST http://localhost:8080/user/shoppingCart/add
Content-Type: application/json
token: <token>

{
  "dishId": 1,
  "dishFlavor": "微辣"
}
```

### 2. 查看购物车

```http
GET http://localhost:8080/user/shoppingCart/list
token: <token>
```

### 3. 提交订单

```http
POST http://localhost:8080/user/order/submit
Content-Type: application/json
token: <token>

{
  "addressBookId": 1,
  "payMethod": 1,
  "remark": "测试订单"
}
```

### 4. 查看订单详情

```http
GET http://localhost:8080/user/order/orderDetail/{orderId}
token: <token>
```

## 📋 订单操作

### 取消订单

```http
PUT http://localhost:8080/user/order/cancel/{orderId}
token: <token>
```

**限制：** 只能取消待付款和待接单状态的订单

### 再来一单

```http
POST http://localhost:8080/user/order/repetition/{orderId}
token: <token>
```

**功能：** 将订单中的商品重新加入购物车

### 用户催单

```http
GET http://localhost:8080/user/order/reminder/{orderId}
token: <token>
```

**功能：** 提醒商家尽快处理订单

### 查询历史订单

```http
GET http://localhost:8080/user/order/historyOrders?page=1&pageSize=10&status=1
token: <token>
```

**参数：**
- `page`：页码
- `pageSize`：每页数量
- `status`：订单状态（可选，不传则查询全部）

## ⚠️ 注意事项

### 1. 下单前提条件

- ✅ 用户必须登录
- ✅ 购物车中必须有商品
- ✅ 地址簿中必须有收货地址

### 2. 订单金额

- 系统自动计算（购物车商品总价）
- 使用BigDecimal保证精度
- 公式：总金额 = Σ(商品单价 × 数量)

### 3. 下单后处理

- ✅ 购物车会被自动清空
- ✅ 订单状态为"待付款"
- ✅ 支付状态为"未支付"

## 🧪 测试文件

项目根目录下的 `test-user-order.http` 包含完整测试用例：

```
✅ 测试1：下单前的准备
✅ 测试2：用户下单
✅ 测试3：查看订单
✅ 测试4：订单操作
✅ 测试5：完整下单流程
✅ 测试6：异常测试
```

## 💡 前端调用示例

### 提交订单

```javascript
// 提交订单
async function submitOrder(orderData) {
  const res = await request.post('/user/order/submit', {
    addressBookId: orderData.addressId,
    payMethod: 1,
    remark: orderData.remark
  })
  
  if (res.code === 1) {
    wx.showToast({
      title: '下单成功',
      icon: 'success'
    })
    
    // 跳转到订单详情或支付页面
    wx.redirectTo({
      url: `/pages/order/detail?orderNumber=${res.data.orderNumber}`
    })
  }
}
```

### 查看订单列表

```javascript
Page({
  data: {
    orderList: [],
    currentStatus: 0  // 0全部 1待付款 2待接单...
  },
  
  async loadOrders() {
    const res = await request.get('/user/order/historyOrders', {
      page: 1,
      pageSize: 10,
      status: this.data.currentStatus || undefined
    })
    
    this.setData({
      orderList: res.data.records
    })
  }
})
```

## ❓ 常见问题

### Q1: 提交订单时提示"购物车为空"？

**原因：** 购物车中没有商品

**解决：** 先添加商品到购物车

```http
POST http://localhost:8080/user/shoppingCart/add
{ "dishId": 1 }
```

### Q2: 提交订单时提示"地址簿为空"？

**原因：** 地址ID不存在或错误

**解决：** 
1. 查询有效的地址ID
2. 或新增收货地址

```http
GET http://localhost:8080/user/addressBook/list
```

### Q3: 订单金额是如何计算的？

**计算公式：**
```
总金额 = Σ(商品单价 × 数量)

示例：
商品1: ¥38 × 2 = ¥76
商品2: ¥46 × 2 = ¥92
总计: ¥168
```

### Q4: 下单后购物车还有商品吗？

**回答：** 没有，下单成功后购物车会自动清空

### Q5: 能否修改已提交的订单？

**回答：** 
- 待付款状态：可以取消后重新下单
- 待接单状态：可以取消后重新下单
- 已接单及之后：不能取消

## 📊 订单流程图

```
添加商品到购物车
    ↓
选择收货地址
    ↓
提交订单
    ↓
系统生成订单号
    ↓
计算订单金额
    ↓
创建订单和订单明细
    ↓
清空购物车
    ↓
返回订单信息
    ↓
用户支付
```

## 📚 详细文档

- 📘 **技术文档**：[docs/功能-用户下单.md](./docs/功能-用户下单.md)
- 🧪 **测试文件**：[test-user-order.http](./test-user-order.http)

## ✅ 功能特点

- 🚀 **自动计算**：订单金额自动计算
- 🔒 **事务保证**：数据一致性保证
- 📝 **详细日志**：完整的操作日志
- 💪 **异常处理**：友好的错误提示

---

**功能状态**：✅ 已完成并测试通过  
**使用建议**：可直接用于生产环境

如有问题，请查看详细文档或运行测试文件。🛍️✨

