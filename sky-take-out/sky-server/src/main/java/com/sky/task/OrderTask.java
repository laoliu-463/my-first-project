package com.sky.task;

import com.sky.entity.Orders;
import com.sky.mapper.OrderMapper;
import com.sky.utils.WeChatPayUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单定时任务类
 * 自定义定时任务，用于处理订单状态，包括支付超时订单、待接单超时订单、派送超时订单等
 * 
 * @author sky
 * @since 2024-01-01
 */
@Component
@Slf4j
public class OrderTask {

    @Autowired
    private OrderMapper orderMapper;
    
    @Autowired
    private WeChatPayUtil weChatPayUtil;

    /**
     * 处理超时订单定时任务
     * 每分钟执行一次，处理下单时间超过15分钟且状态仍为待付款的订单
     * 如果订单已支付则进行退款，然后取消订单
     */
    @Scheduled(cron = "0 * * * * ?")
    @Transactional(rollbackFor = Exception.class)
    public void processTimeoutOrder() {
        log.info("处理支付超时订单定时任务开始执行: {}", LocalDateTime.now());

        try {
            // 查询超时订单（下单时间超过15分钟且状态仍为待付款）
            LocalDateTime time = LocalDateTime.now().plusMinutes(-15);
            List<Orders> ordersList = orderMapper.getByStatusAndOrderTimeLT(Orders.PENDING_PAYMENT, time);

            if (ordersList != null && !ordersList.isEmpty()) {
                log.info("发现{}个支付超时订单，准备自动取消", ordersList.size());
                
                int successCount = 0;
                int failCount = 0;
                
                for (Orders orders : ordersList) {
                    try {
                        long timeoutMinutes = java.time.Duration.between(orders.getOrderTime(), LocalDateTime.now()).toMinutes();
                        log.info("处理超时订单，orderId={}, orderNumber={}, orderTime={}, 超时时长={}分钟, payStatus={}", 
                            orders.getId(), 
                            orders.getOrderNumber(), 
                            orders.getOrderTime(),
                            timeoutMinutes,
                            orders.getPayStatus());
                        
                        // 检查是否已支付（理论上待付款状态不应该已支付，但防御性检查）
                        if (orders.getPayStatus() != null && orders.getPayStatus().equals(Orders.PAID)) {
                            log.warn("订单已支付但状态为待付款，执行退款，orderId={}, orderNumber={}", 
                                orders.getId(), orders.getOrderNumber());
                            
                            // 调用微信退款
                            try {
                                weChatPayUtil.refund(
                                    orders.getOrderNumber(),
                                    orders.getOrderNumber(),
                                    orders.getAmount(),
                                    orders.getAmount()
                                );
                                log.info("退款成功，orderId={}, amount={}", orders.getId(), orders.getAmount());
                                orders.setPayStatus(Orders.REFUND);
                            } catch (Exception e) {
                                log.error("退款失败，orderId={}, orderNumber={}, error={}", 
                                    orders.getId(), orders.getOrderNumber(), e.getMessage(), e);
                                // 即使退款失败也取消订单，但记录错误
                            }
                        }
                        
                        // 更新订单状态为已取消
                        orders.setStatus(Orders.CANCELLED);
                        orders.setCancelReason("支付超时，订单自动取消");
                        orders.setCancelTime(LocalDateTime.now());
                        orderMapper.update(orders);
                        
                        successCount++;
                        log.info("订单取消成功，orderId={}, orderNumber={}", orders.getId(), orders.getOrderNumber());
                        
                    } catch (Exception e) {
                        failCount++;
                        log.error("处理超时订单失败，orderId={}, orderNumber={}, error={}", 
                            orders.getId(), orders.getOrderNumber(), e.getMessage(), e);
                    }
                }
                
                log.info("支付超时订单处理完成，总数={}, 成功={}, 失败={}", 
                    ordersList.size(), successCount, failCount);
            } else {
                log.debug("暂无支付超时订单");
            }
            
        } catch (Exception e) {
            log.error("处理支付超时订单定时任务异常: {}", e.getMessage(), e);
            throw e;
        }

        log.info("处理支付超时订单定时任务执行完成");
    }

    /**
     * 处理一直处于待接单的订单定时任务
     * 每分钟执行一次，处理下单时间超过10分钟且状态仍为待接单的订单
     * 如果订单已支付则进行退款，然后取消订单
     */
    @Scheduled(cron = "0 * * * * ?")
    @Transactional(rollbackFor = Exception.class)
    public void processUnconfirmedOrder() {
        log.info("处理待接单超时订单定时任务开始执行: {}", LocalDateTime.now());

        try {
            // 查询待接单超时订单（下单时间超过10分钟且状态仍为待接单）
            LocalDateTime time = LocalDateTime.now().plusMinutes(-10);
            List<Orders> ordersList = orderMapper.getByStatusAndOrderTimeLT(Orders.TO_BE_CONFIRMED, time);

            if (ordersList != null && !ordersList.isEmpty()) {
                log.info("发现{}个待接单超时订单，准备自动取消", ordersList.size());
                
                int successCount = 0;
                int failCount = 0;
                int refundCount = 0;
                
                for (Orders orders : ordersList) {
                    try {
                        log.info("处理待接单超时订单，orderId={}, orderNumber={}, orderTime={}, payStatus={}", 
                            orders.getId(), orders.getOrderNumber(), orders.getOrderTime(), orders.getPayStatus());
                        
                        // 待接单状态的订单通常已支付，需要退款
                        if (orders.getPayStatus() != null && orders.getPayStatus().equals(Orders.PAID)) {
                            log.info("订单已支付，执行退款，orderId={}, orderNumber={}, amount={}", 
                                orders.getId(), orders.getOrderNumber(), orders.getAmount());
                            
                            try {
                                // 调用微信退款
                                weChatPayUtil.refund(
                                    orders.getOrderNumber(),
                                    orders.getOrderNumber(),
                                    orders.getAmount(),
                                    orders.getAmount()
                                );
                                log.info("退款成功，orderId={}, amount={}", orders.getId(), orders.getAmount());
                                orders.setPayStatus(Orders.REFUND);
                                refundCount++;
                            } catch (Exception e) {
                                log.error("退款失败，orderId={}, orderNumber={}, error={}", 
                                    orders.getId(), orders.getOrderNumber(), e.getMessage(), e);
                                // 退款失败也继续取消订单
                            }
                        }
                        
                        // 更新订单状态为已取消
                        orders.setStatus(Orders.CANCELLED);
                        orders.setCancelReason("商家未接单，订单自动取消");
                        orders.setCancelTime(LocalDateTime.now());
                        orderMapper.update(orders);
                        
                        successCount++;
                        log.info("订单取消成功，orderId={}, orderNumber={}", orders.getId(), orders.getOrderNumber());
                        
                    } catch (Exception e) {
                        failCount++;
                        log.error("处理待接单超时订单失败，orderId={}, orderNumber={}, error={}", 
                            orders.getId(), orders.getOrderNumber(), e.getMessage(), e);
                    }
                }
                
                log.info("待接单超时订单处理完成，总数={}, 成功={}, 失败={}, 退款={}", 
                    ordersList.size(), successCount, failCount, refundCount);
            } else {
                log.debug("暂无待接单超时订单");
            }
            
        } catch (Exception e) {
            log.error("处理待接单超时订单定时任务异常: {}", e.getMessage(), e);
            throw e;
        }

        log.info("处理待接单超时订单定时任务执行完成");
    }

    /**
     * 处理一直处于派送中的订单定时任务
     * 每天凌晨1点执行一次，处理派送时间超过1小时的订单
     * 自动将订单状态更新为已完成
     */
    @Scheduled(cron = "0 0 1 * * ?")
    @Transactional(rollbackFor = Exception.class)
    public void processDeliveryOrder() {
        log.info("处理派送中订单定时任务开始执行: {}", LocalDateTime.now());

        try {
            // 查询派送中超过1小时的订单
            LocalDateTime time = LocalDateTime.now().plusHours(-1);
            List<Orders> ordersList = orderMapper.getByStatusAndOrderTimeLT(Orders.DELIVERY_IN_PROGRESS, time);

            if (ordersList != null && !ordersList.isEmpty()) {
                log.info("发现{}个派送超时订单，准备自动完成", ordersList.size());
                
                int successCount = 0;
                int failCount = 0;
                
                for (Orders orders : ordersList) {
                    try {
                        long deliveryHours = java.time.Duration.between(orders.getOrderTime(), LocalDateTime.now()).toHours();
                        log.info("处理派送超时订单，orderId={}, orderNumber={}, orderTime={}, 派送时长={}小时", 
                            orders.getId(), orders.getOrderNumber(), orders.getOrderTime(), deliveryHours);
                        
                        // 更新订单状态为已完成
                        orders.setStatus(Orders.COMPLETED);
                        orders.setDeliveryTime(LocalDateTime.now());
                        orderMapper.update(orders);
                        
                        successCount++;
                        log.info("订单自动完成成功，orderId={}, orderNumber={}", orders.getId(), orders.getOrderNumber());
                        
                    } catch (Exception e) {
                        failCount++;
                        log.error("处理派送超时订单失败，orderId={}, orderNumber={}, error={}", 
                            orders.getId(), orders.getOrderNumber(), e.getMessage(), e);
                    }
                }
                
                log.info("派送超时订单处理完成，总数={}, 成功={}, 失败={}", 
                    ordersList.size(), successCount, failCount);
            } else {
                log.debug("暂无派送超时订单");
            }
            
        } catch (Exception e) {
            log.error("处理派送中订单定时任务异常: {}", e.getMessage(), e);
            throw e;
        }

        log.info("处理派送中订单定时任务执行完成");
    }
}