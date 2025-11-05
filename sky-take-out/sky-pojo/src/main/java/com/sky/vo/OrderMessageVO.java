package com.sky.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单消息视图对象
 * 用于返回订单相关的消息通知，包括新订单、催单、订单状态变更等
 * 
 * @author sky
 * @since 2024-01-01
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderMessageVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 消息类型，1-新订单，2-催单，3-订单状态变更
     */
    private Integer type;

    /**
     * 订单ID
     */
    private Long orderId;

    /**
     * 订单号
     */
    private String orderNumber;

    /**
     * 订单状态，1-待付款，2-待接单，3-已接单，4-派送中，5-已完成，6-已取消
     */
    private Integer orderStatus;

    /**
     * 订单金额（元）
     */
    private BigDecimal amount;

    /**
     * 下单时间
     */
    private LocalDateTime orderTime;

    /**
     * 收货人姓名
     */
    private String consignee;

    /**
     * 手机号
     */
    private String phone;

    /**
     * 收货地址（完整地址字符串）
     */
    private String address;

    /**
     * 订单详情（订单中包含的菜品或套餐信息）
     */
    private String content;

    /**
     * 消息内容（推送消息的文本内容）
     */
    private String message;

    /**
     * 时间戳（Unix时间戳，毫秒）
     */
    private Long timestamp;
}

