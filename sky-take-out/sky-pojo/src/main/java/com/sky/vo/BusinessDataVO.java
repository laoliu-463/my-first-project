package com.sky.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 营业数据视图对象
 * 用于返回工作台的营业数据统计信息
 * 
 * @author sky
 * @since 2024-01-01
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(description = "运营数据返回数据")
public class BusinessDataVO implements Serializable {

    /**
     * 营业额（元）
     */
    @ApiModelProperty("营业额")
    private Double turnover;

    /**
     * 有效订单数（已完成的订单）
     */
    @ApiModelProperty("有效订单数")
    private Integer validOrderCount;

    /**
     * 订单完成率（百分比，0-100）
     */
    @ApiModelProperty("订单完成率")
    private Double orderCompletionRate;

    /**
     * 平均客单价（元）
     */
    @ApiModelProperty("平均客单价")
    private Double unitPrice;

    /**
     * 新增用户数
     */
    @ApiModelProperty("新增用户数")
    private Integer newUserCount;
}