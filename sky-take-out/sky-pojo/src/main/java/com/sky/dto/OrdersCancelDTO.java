package com.sky.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 订单取消数据传输对象
 * 用于接收订单取消请求的参数
 * 
 * @author sky
 * @since 2024-01-01
 */
@Data
public class OrdersCancelDTO implements Serializable {

    /**
     * 订单ID
     */
    private Long id;
    
    /**
     * 订单取消原因
     */
    private String cancelReason;

}
