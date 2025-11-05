package com.sky.vo;

import com.sky.entity.OrderDetail;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单视图对象
 * 用于返回订单信息给前端，包含订单基本信息和订单明细列表
 * 
 * @author sky
 * @since 2024-01-01
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(description = "订单数据模型")
public class OrderVO implements Serializable {

    /**
     * 订单ID，主键
     */
    @ApiModelProperty("订单id")
    private Long id;

    /**
     * 订单号
     */
    @ApiModelProperty("订单号")
    private String orderNumber;

    /**
     * 订单状态，1-待付款，2-待接单，3-已接单，4-派送中，5-已完成，6-已取消
     */
    @ApiModelProperty("订单状态 1待付款 2待接单 3已接单 4派送中 5已完成 6已取消")
    private Integer status;

    /**
     * 用户ID，关联user表
     */
    @ApiModelProperty("用户id")
    private Long userId;

    /**
     * 地址ID，关联address_book表
     */
    @ApiModelProperty("地址id")
    private Long addressBookId;

    /**
     * 下单时间
     */
    @ApiModelProperty("下单时间")
    private LocalDateTime orderTime;

    /**
     * 结账时间（支付完成时间）
     */
    @ApiModelProperty("结账时间")
    private LocalDateTime checkoutTime;

    /**
     * 支付方式，1-微信，2-支付宝
     */
    @ApiModelProperty("支付方式 1微信 2支付宝")
    private Integer payMethod;

    /**
     * 实收金额
     */
    @ApiModelProperty("实收金额")
    private BigDecimal amount;

    /**
     * 订单备注
     */
    @ApiModelProperty("备注")
    private String remark;

    /**
     * 用户名
     */
    @ApiModelProperty("用户名")
    private String userName;

    /**
     * 手机号
     */
    @ApiModelProperty("手机号")
    private String phone;

    /**
     * 收货地址（完整地址字符串）
     */
    @ApiModelProperty("地址")
    private String address;

    /**
     * 收货人姓名
     */
    @ApiModelProperty("收货人")
    private String consignee;

    /**
     * 订单明细列表，包含订单中的菜品或套餐信息
     */
    @ApiModelProperty("订单详情")
    private List<OrderDetail> orderDetailList;

}