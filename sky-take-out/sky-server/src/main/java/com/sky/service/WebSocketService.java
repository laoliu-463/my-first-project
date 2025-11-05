package com.sky.service;

import com.alibaba.fastjson.JSON;
import com.sky.entity.Orders;
import com.sky.mapper.OrderMapper;
import com.sky.vo.OrderMessageVO;
import com.sky.websocket.WebSocketServer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * WebSocket服务类
 * 用于发送订单相关的WebSocket消息通知，包括来单提醒、催单提醒、订单状态变更提醒等
 * 
 * @author sky
 * @since 2024-01-01
 */
@Service
@Slf4j
public class WebSocketService {

    @Autowired
    private WebSocketServer webSocketServer;

    @Autowired
    private OrderMapper orderMapper;

    /**
     * 发送来单提醒
     * 当有新订单时，通过WebSocket向所有在线客户端发送来单提醒消息
     * 
     * @param orderId 订单ID
     */
    public void sendOrderNotice(Long orderId) {
        log.info("准备发送来单提醒，订单ID：{}", orderId);
        
        try {
            // 查询订单详情
            Orders order = orderMapper.getById(orderId);
            if (order == null) {
                log.error("订单不存在，无法发送来单提醒，订单ID：{}", orderId);
                return;
            }
            
            // 构建消息对象
            OrderMessageVO message = OrderMessageVO.builder()
                    .type(1) // 新订单
                    .orderId(order.getId())
                    .orderNumber(order.getOrderNumber())
                    .orderStatus(order.getStatus())
                    .amount(order.getAmount())
                    .orderTime(order.getOrderTime())
                    .consignee(order.getConsignee())
                    .phone(order.getPhone())
                    .address(order.getAddress())
                    .message("您有新的订单，请及时处理")
                    .timestamp(System.currentTimeMillis())
                    .build();
            
            // 转换为JSON发送
            String jsonMessage = JSON.toJSONString(message);
            webSocketServer.sendToAllClient(jsonMessage);
            
            log.info("来单提醒发送成功，订单号：{}，订单金额：{}，收货人：{}", 
                order.getOrderNumber(), order.getAmount(), order.getConsignee());
                
        } catch (Exception e) {
            log.error("发送来单提醒失败，订单ID：{}，错误：{}", orderId, e.getMessage(), e);
        }
    }
    
    /**
     * 发送催单提醒
     * 当用户催单时，通过WebSocket向所有在线客户端发送催单提醒消息
     * 
     * @param orderId 订单ID
     */
    public void sendReminderNotice(Long orderId) {
        log.info("准备发送催单提醒，订单ID：{}", orderId);
        
        try {
            // 查询订单详情
            Orders order = orderMapper.getById(orderId);
            if (order == null) {
                log.error("订单不存在，无法发送催单提醒，订单ID：{}", orderId);
                return;
            }
            
            // 构建消息对象
            OrderMessageVO message = OrderMessageVO.builder()
                    .type(2) // 催单
                    .orderId(order.getId())
                    .orderNumber(order.getOrderNumber())
                    .orderStatus(order.getStatus())
                    .amount(order.getAmount())
                    .orderTime(order.getOrderTime())
                    .consignee(order.getConsignee())
                    .phone(order.getPhone())
                    .address(order.getAddress())
                    .message("用户催单，请加快处理")
                    .timestamp(System.currentTimeMillis())
                    .build();
            
            // 转换为JSON发送
            String jsonMessage = JSON.toJSONString(message);
            webSocketServer.sendToAllClient(jsonMessage);
            
            log.info("催单提醒发送成功，订单号：{}，订单状态：{}", 
                order.getOrderNumber(), order.getStatus());
                
        } catch (Exception e) {
            log.error("发送催单提醒失败，订单ID：{}，错误：{}", orderId, e.getMessage(), e);
        }
    }

    /**
     * 发送订单状态变更提醒
     * 当订单状态发生变化时，通过WebSocket向所有在线客户端发送状态变更提醒消息
     * 
     * @param orderId 订单ID
     * @param statusMessage 状态变更消息，描述订单状态的变化
     */
    public void sendOrderStatusChange(Long orderId, String statusMessage) {
        log.info("准备发送订单状态变更提醒，订单ID：{}，消息：{}", orderId, statusMessage);
        
        try {
            // 查询订单详情
            Orders order = orderMapper.getById(orderId);
            if (order == null) {
                log.error("订单不存在，无法发送状态变更提醒，订单ID：{}", orderId);
                return;
            }
            
            // 构建消息对象
            OrderMessageVO message = OrderMessageVO.builder()
                    .type(3) // 状态变更
                    .orderId(order.getId())
                    .orderNumber(order.getOrderNumber())
                    .orderStatus(order.getStatus())
                    .amount(order.getAmount())
                    .message(statusMessage)
                    .timestamp(System.currentTimeMillis())
                    .build();
            
            // 转换为JSON发送
            String jsonMessage = JSON.toJSONString(message);
            webSocketServer.sendToAllClient(jsonMessage);
            
            log.info("订单状态变更提醒发送成功，订单号：{}，消息：{}", 
                order.getOrderNumber(), statusMessage);
                
        } catch (Exception e) {
            log.error("发送订单状态变更提醒失败，订单ID：{}，错误：{}", orderId, e.getMessage(), e);
        }
    }

    /**
     * 获取在线连接数
     * 获取当前WebSocket在线连接的数量
     * 
     * @return int 在线连接数
     */
    public int getOnlineCount() {
        return webSocketServer.getOnlineCount();
    }
}
