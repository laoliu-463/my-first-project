package com.sky.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 订单统计详情视图对象
 * 用于返回订单统计详情数据，包含订单总数、有效订单数、订单完成率等
 * 
 * @author sky
 * @since 2024-01-01
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderStatisticsDetailVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 统计日期
     */
    private String date;

    /**
     * 订单总数
     */
    private Integer totalOrders;

    /**
     * 有效订单数（已完成的订单）
     */
    private Integer validOrders;

    /**
     * 已取消订单数
     */
    private Integer cancelledOrders;

    /**
     * 待接单订单数（状态为2的订单）
     */
    private Integer toBeConfirmedOrders;

    /**
     * 派送中订单数（状态为4的订单）
     */
    private Integer deliveringOrders;

    /**
     * 订单完成率（百分比，0-100）
     */
    private Double completionRate;

    /**
     * 日营业额（元）
     */
    private Double revenue;
}

