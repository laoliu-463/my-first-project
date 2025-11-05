package com.sky.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 订单支付数据传输对象
 * 用于接收订单支付请求的参数
 * 
 * @author sky
 * @since 2024-01-01
 */
@Data
@ApiModel(description = "订单支付DTO")
public class OrdersPaymentDTO implements Serializable {

    /**
     * 订单号
     */
    @ApiModelProperty("订单号")
    private String orderNumber;

    /**
     * 付款方式，1-微信，2-支付宝
     */
    @ApiModelProperty("付款方式")
    private Integer payMethod;

}