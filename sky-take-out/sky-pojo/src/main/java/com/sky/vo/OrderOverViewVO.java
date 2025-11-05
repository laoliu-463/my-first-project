package com.sky.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 订单概览视图对象
 * 用于返回订单概览统计信息，包含不同状态的订单数量
 * 
 * @author sky
 * @since 2024-01-01
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderOverViewVO implements Serializable {
    
    /**
     * 待接单数量（状态为2的订单）
     */
    private Integer waitingOrders;

    /**
     * 待派送数量（状态为3的订单）
     */
    private Integer deliveredOrders;

    /**
     * 已完成数量（状态为5的订单）
     */
    private Integer completedOrders;

    /**
     * 已取消数量（状态为6的订单）
     */
    private Integer cancelledOrders;

    /**
     * 全部订单数量
     */
    private Integer allOrders;
}
