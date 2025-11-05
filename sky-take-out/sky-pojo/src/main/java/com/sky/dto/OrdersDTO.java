package com.sky.dto;

import com.sky.entity.OrderDetail;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单数据传输对象
 * 用于接收和传递订单信息，主要用于创建订单时的数据传输
 * 
 * @author sky
 * @since 2024-01-01
 */
@Data
public class OrdersDTO implements Serializable {

    /**
     * 订单ID
     */
    private Long id;

    /**
     * 订单号
     */
    private String number;

    /**
     * 订单状态，1-待付款，2-待派送，3-已派送，4-已完成，5-已取消
     */
    private Integer status;

    /**
     * 下单用户ID，关联user表
     */
    private Long userId;

    /**
     * 地址ID，关联address_book表
     */
    private Long addressBookId;

    /**
     * 下单时间
     */
    private LocalDateTime orderTime;

    /**
     * 结账时间（支付完成时间）
     */
    private LocalDateTime checkoutTime;

    /**
     * 支付方式，1-微信，2-支付宝
     */
    private Integer payMethod;

    /**
     * 实收金额
     */
    private BigDecimal amount;

    /**
     * 订单备注
     */
    private String remark;

    /**
     * 用户名
     */
    private String userName;

    /**
     * 手机号
     */
    private String phone;

    /**
     * 收货地址（完整地址字符串）
     */
    private String address;

    /**
     * 收货人姓名
     */
    private String consignee;

    /**
     * 订单明细列表
     */
    private List<OrderDetail> orderDetails;

}
