package com.sky.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 购物车数据传输对象
 * 用于接收购物车操作的请求参数，包括添加商品、删除商品等
 * 
 * @author sky
 * @since 2024-01-01
 */
@Data
@ApiModel(description = "购物车DTO")
public class ShoppingCartDTO implements Serializable {

    /**
     * 菜品ID（如果购物车项是菜品）
     */
    @ApiModelProperty("菜品id")
    private Long dishId;

    /**
     * 套餐ID（如果购物车项是套餐）
     */
    @ApiModelProperty("套餐id")
    private Long setmealId;

    /**
     * 菜品口味（JSON格式字符串）
     */
    @ApiModelProperty("口味")
    private String dishFlavor;

}