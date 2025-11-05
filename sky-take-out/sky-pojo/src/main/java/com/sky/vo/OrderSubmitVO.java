package com.sky.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单提交视图对象
 * 用于返回用户下单成功后的订单信息
 * 
 * @author sky
 * @since 2024-01-01
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(description = "用户下单返回数据")
public class OrderSubmitVO implements Serializable {

    /**
     * 订单号
     */
    @ApiModelProperty("订单号")
    private String orderNumber;
    
    /**
     * 订单金额
     */
    @ApiModelProperty("订单金额")
    private BigDecimal orderAmount;
    
    /**
     * 下单时间
     */
    @ApiModelProperty("下单时间")
    private LocalDateTime orderTime;

    public String getOrderNumber() {
        return orderNumber;
    }

    public void setOrderNumber(String orderNumber) {
        this.orderNumber = orderNumber;
    }
    
    public BigDecimal getOrderAmount() {
        return orderAmount;
    }
    
    public OrderSubmitVO orderAmount(BigDecimal orderAmount) {
        this.orderAmount = orderAmount;
        return this;
    }
    
    public LocalDateTime getOrderTime() {
        return orderTime;
    }
    
    public OrderSubmitVO orderTime(LocalDateTime orderTime) {
        this.orderTime = orderTime;
        return this;
    }
}