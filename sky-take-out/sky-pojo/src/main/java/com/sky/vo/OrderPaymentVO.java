package com.sky.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 订单支付视图对象
 * 用于返回订单支付相关的信息，包含微信支付所需的参数
 * 
 * @author sky
 * @since 2024-01-01
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(description = "订单支付返回数据")
public class OrderPaymentVO implements Serializable {

    /**
     * 预支付交易单号
     */
    @ApiModelProperty("预支付交易单号")
    private String prepayId;

    /**
     * 商户订单号
     */
    @ApiModelProperty("商户订单号")
    private String outTradeNo;

    /**
     * 时间戳（Unix时间戳）
     */
    @ApiModelProperty("时间戳")
    private String timeStamp;

    /**
     * 随机字符串
     */
    @ApiModelProperty("随机字符串")
    private String nonceStr;

    /**
     * 订单详情扩展字符串（package字段，微信支付特殊要求）
     */
    @ApiModelProperty("订单详情扩展字符串")
    private String packageStr;

    /**
     * 签名方式，如：RSA
     */
    @ApiModelProperty("签名方式")
    private String signType;

    /**
     * 签名
     */
    @ApiModelProperty("签名")
    private String paySign;

}