package com.sky.vo;

import lombok.Data;
import java.io.Serializable;

/**
 * 订单统计视图对象
 * 用于返回订单统计信息，包含不同状态的订单数量
 * 
 * @author sky
 * @since 2024-01-01
 */
@Data
public class OrderStatisticsVO implements Serializable {
    
    /**
     * 待接单数量（状态为2的订单）
     */
    private Integer toBeConfirmed;

    /**
     * 待派送数量（状态为3的订单）
     */
    private Integer confirmed;

    /**
     * 派送中数量（状态为4的订单）
     */
    private Integer deliveryInProgress;
}
