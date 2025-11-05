package com.sky.dto;

import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 订单分页查询数据传输对象
 * 用于接收订单分页查询的请求参数
 * 
 * @author sky
 * @since 2024-01-01
 */
@Data
public class OrdersPageQueryDTO implements Serializable {

    /**
     * 页码，从1开始
     */
    private int page;

    /**
     * 每页显示记录数
     */
    private int pageSize;

    /**
     * 用户ID（可选，用于查询指定用户的订单）
     */
    private Long userId;

    /**
     * 订单状态（可选，1-待付款 2-待接单 3-已接单 4-派送中 5-已完成 6-已取消）
     */
    private Integer status;

    /**
     * 开始时间（字符串格式，可选）
     */
    private String beginTime;

    /**
     * 结束时间（字符串格式，可选）
     */
    private String endTime;
    
    /**
     * 订单号（可选，用于模糊查询）
     */
    private String number;
    
    /**
     * 手机号（可选，用于模糊查询）
     */
    private String phone;
    
    /**
     * 开始时间（LocalDateTime格式，用于查询）
     */
    private LocalDateTime beginTimeLDT;
    
    /**
     * 结束时间（LocalDateTime格式，用于查询）
     */
    private LocalDateTime endTimeLDT;

}