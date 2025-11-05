package com.sky.controller.user;

import com.sky.result.Result;
import com.sky.service.OrderService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 用户端支付管理控制器
 * 提供用户端支付相关的接口，包括微信支付、支付回调等功能
 * 
 * @author sky
 * @since 2024-01-01
 */
@RestController("userPayController")
@RequestMapping("/user/pay")
@Api(tags = "C端-支付管理接口")
@Slf4j
public class PayController {

    @Autowired
    private OrderService orderService;

    /**
     * 微信支付
     * 模拟订单支付，更新订单状态为待接单
     * 实际应用中需要调用微信支付API生成预支付交易单
     *
     * @param orderNumber 订单号
     * @return Result<String> 支付成功
     * @throws Exception 支付失败
     */
    @PutMapping("/pay")
    @ApiOperation("微信支付")
    public Result<String> pay(@RequestParam String orderNumber) throws Exception {
        log.info("微信支付：{}", orderNumber);
        orderService.pay(orderNumber);
        return Result.success();
    }

    /**
     * 支付成功回调
     * 微信支付平台回调接口，用于接收支付结果通知
     * 更新订单状态并发送通知给商家
     *
     * @param map 支付回调参数，包含订单号、支付状态等信息
     * @return Result<String> 处理成功
     * @throws Exception 处理失败
     */
    @PostMapping("/notify")
    @ApiOperation("支付成功回调")
    public Result<String> payNotify(@RequestBody Map<String, String> map) throws Exception {
        log.info("支付成功回调：{}", map);
        orderService.payNotify(map);
        return Result.success();
    }
}

