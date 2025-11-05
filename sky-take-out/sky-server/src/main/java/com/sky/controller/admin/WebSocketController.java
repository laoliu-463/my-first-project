package com.sky.controller.admin;

import com.sky.result.Result;
import com.sky.service.WebSocketService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * WebSocket管理控制器
 * 提供WebSocket相关的管理接口，包括查询在线连接数、测试发送消息等功能
 * 用于管理WebSocket连接和消息推送
 * 
 * @author sky
 * @since 2024-01-01
 */
@RestController
@RequestMapping("/admin/websocket")
@Api(tags = "管理端-WebSocket管理接口")
@Slf4j
public class WebSocketController {

    @Autowired
    private WebSocketService webSocketService;

    /**
     * 获取在线连接数
     * 查询当前WebSocket在线连接的数量
     *
     * @return Result<Map<String, Object>> 包含在线连接数和时间戳的数据
     */
    @GetMapping("/online")
    @ApiOperation("获取在线连接数")
    public Result<Map<String, Object>> getOnlineCount() {
        int count = webSocketService.getOnlineCount();
        log.info("查询WebSocket在线连接数：{}", count);
        
        Map<String, Object> data = new HashMap<>();
        data.put("onlineCount", count);
        data.put("timestamp", System.currentTimeMillis());
        
        return Result.success(data);
    }

    /**
     * 测试发送来单提醒
     * 测试接口，用于向商家发送来单提醒消息
     *
     * @param orderId 订单ID
     * @return Result<String> 发送成功提示
     */
    @PostMapping("/test/order/{orderId}")
    @ApiOperation("测试发送来单提醒")
    public Result<String> testOrderNotice(@PathVariable Long orderId) {
        log.info("测试发送来单提醒，订单ID：{}", orderId);
        webSocketService.sendOrderNotice(orderId);
        return Result.success("来单提醒已发送");
    }

    /**
     * 测试发送催单提醒
     * 测试接口，用于向商家发送催单提醒消息
     *
     * @param orderId 订单ID
     * @return Result<String> 发送成功提示
     */
    @PostMapping("/test/reminder/{orderId}")
    @ApiOperation("测试发送催单提醒")
    public Result<String> testReminderNotice(@PathVariable Long orderId) {
        log.info("测试发送催单提醒，订单ID：{}", orderId);
        webSocketService.sendReminderNotice(orderId);
        return Result.success("催单提醒已发送");
    }

    /**
     * 测试发送订单状态变更提醒
     * 测试接口，用于向商家发送订单状态变更提醒消息
     *
     * @param orderId 订单ID
     * @param message 提醒消息内容
     * @return Result<String> 发送成功提示
     */
    @PostMapping("/test/status/{orderId}")
    @ApiOperation("测试发送订单状态变更提醒")
    public Result<String> testStatusChange(@PathVariable Long orderId, @RequestParam String message) {
        log.info("测试发送订单状态变更提醒，订单ID：{}，消息：{}", orderId, message);
        webSocketService.sendOrderStatusChange(orderId, message);
        return Result.success("状态变更提醒已发送");
    }
}

