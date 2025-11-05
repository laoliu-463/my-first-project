package com.sky.controller.user;

import com.sky.dto.OrdersPaymentDTO;
import com.sky.dto.OrdersSubmitDTO;
import com.sky.result.Result;
import com.sky.service.OrderService;
import com.sky.vo.OrderPaymentVO;
import com.sky.vo.OrderReminderVO;
import com.sky.vo.OrderSubmitVO;
import com.sky.vo.OrderVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 用户端订单管理控制器
 * 提供用户端订单相关的接口，包括下单、支付、查询、取消、再来一单、催单等功能
 * 
 * @author sky
 * @since 2024-01-01
 */
@RestController("userOrderController")
@RequestMapping("/user/order")
@Api(tags = "C端-订单管理接口")
@Slf4j
public class OrderController {

    @Autowired
    private OrderService orderService;

    /**
     * 用户下单
     * 提交订单，创建订单记录并清空购物车
     * 需要校验购物车和地址信息
     *
     * @param ordersSubmitDTO 订单提交信息，包含地址ID、支付方式、备注等
     * @return Result<OrderSubmitVO> 订单提交结果，包含订单ID
     * @throws ShoppingCartBusinessException 购物车为空，不能下单
     * @throws AddressBookBusinessException 地址为空，不能下单
     */
    @PostMapping("/submit")
    @ApiOperation("用户下单")
    public Result<OrderSubmitVO> submit(@RequestBody OrdersSubmitDTO ordersSubmitDTO) {
        log.info("用户下单：{}", ordersSubmitDTO);
        OrderSubmitVO orderSubmitVO = orderService.submitOrder(ordersSubmitDTO);
        return Result.success(orderSubmitVO);
    }

    /**
     * 订单支付
     * 模拟订单支付，更新订单状态为待接单
     * 实际应用中需要调用微信支付API
     *
     * @param ordersPaymentDTO 支付请求参数，包含订单号
     * @return Result<OrderPaymentVO> 支付结果
     * @throws Exception 支付失败
     */
    @PutMapping("/payment")
    @ApiOperation("订单支付")
    public Result<OrderPaymentVO> payment(@RequestBody OrdersPaymentDTO ordersPaymentDTO) throws Exception {
        log.info("订单支付：{}", ordersPaymentDTO);
        OrderPaymentVO orderPaymentVO = orderService.payment(ordersPaymentDTO);
        log.info("生成预支付交易单：{}", orderPaymentVO);
        return Result.success(orderPaymentVO);
    }

    /**
     * 查询订单详情
     * 查询指定订单的详细信息，包括订单基本信息和订单明细列表
     *
     * @param id 订单ID
     * @return Result<OrderVO> 订单详细信息，包含订单和订单明细列表
     */
    @GetMapping("/orderDetail/{id}")
    @ApiOperation("查询订单详情")
    public Result<OrderVO> details(@PathVariable("id") Long id) {
        OrderVO orderVO = orderService.orderDetail(id);
        return Result.success(orderVO);
    }

    /**
     * 用户取消订单
     * 用户取消订单，将订单状态改为已取消，并退款
     * 只有待付款或待接单状态的订单可以取消
     *
     * @param id 订单ID
     * @return Result<String> 取消成功
     * @throws Exception 取消失败或订单状态不允许取消
     */
    @PutMapping("/cancel/{id}")
    @ApiOperation("取消订单")
    public Result<String> cancel(@PathVariable("id") Long id) throws Exception {
        orderService.userCancelById(id);
        return Result.success();
    }

    /**
     * 再来一单
     * 根据历史订单重新创建订单，将订单中的商品重新加入购物车
     *
     * @param id 历史订单ID
     * @return Result<String> 操作成功
     */
    @PostMapping("/repetition/{id}")
    @ApiOperation("再来一单")
    public Result<String> repetition(@PathVariable Long id) {
        orderService.repetition(id);
        return Result.success();
    }

    /**
     * 历史订单查询
     * 分页查询当前用户的历史订单，支持按订单状态筛选
     *
     * @param page 页码
     * @param pageSize 每页记录数
     * @param status 订单状态（可选，1-待付款 2-待接单 3-已接单 4-派送中 5-已完成 6-已取消）
     * @return Result<PageResult> 分页结果，包含总记录数和订单列表
     */
    @GetMapping("/historyOrders")
    @ApiOperation("历史订单查询")
    public Result<com.sky.result.PageResult> page(int page, int pageSize, Integer status) {
        com.sky.result.PageResult pageResult = orderService.pageQuery4User(page, pageSize, status);
        return Result.success(pageResult);
    }
    
    /**
     * 用户催单
     * 用户催单，发送催单消息给商家
     * 只有待接单、已接单、派送中状态的订单可以催单
     *
     * @param id 订单ID
     * @return Result<OrderReminderVO> 催单结果
     * @throws OrderReminderException 订单状态不支持催单
     */
    @GetMapping("/reminder/{id}")
    @ApiOperation("用户催单")
    public Result<OrderReminderVO> reminder(@PathVariable("id") Long id) {
        orderService.reminder(id);
        OrderReminderVO orderReminderVO = OrderReminderVO.builder()
                .id(id)
                .reminderMessage("催单成功，商家已收到提醒")
                .success(true)
                .build();
        return Result.success(orderReminderVO);
    }
}























