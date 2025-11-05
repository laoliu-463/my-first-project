package com.sky.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 订单拒单数据传输对象
 * 用于接收商家拒单请求的参数
 * 
 * @author sky
 * @since 2024-01-01
 */
@Data
public class OrdersRejectionDTO implements Serializable {

    /**
     * 订单ID
     */
    private Long id;

    /**
     * 订单拒绝原因
     */
    private String rejectionReason;

}
