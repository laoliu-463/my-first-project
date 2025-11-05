package com.sky.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 订单确认数据传输对象
 * 用于接收商家接单请求的参数
 * 
 * @author sky
 * @since 2024-01-01
 */
@Data
public class OrdersConfirmDTO implements Serializable {

    /**
     * 订单ID
     */
    private Long id;
    
    /**
     * 订单状态，1-待付款，2-待接单，3-已接单，4-派送中，5-已完成，6-已取消，7-退款
     */
    private Integer status;

}
