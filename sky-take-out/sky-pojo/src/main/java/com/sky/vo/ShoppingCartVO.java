package com.sky.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 购物车视图对象
 * 用于返回购物车信息给前端，包含购物车基本信息和分类名称等额外信息
 * 
 * @author sky
 * @since 2024-01-01
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ShoppingCartVO implements Serializable {

    /**
     * 购物车ID，主键
     */
    private Long id;
    
    /**
     * 商品名称（菜品或套餐名称）
     */
    private String name;
    
    /**
     * 用户ID，关联user表
     */
    private Long userId;
    
    /**
     * 菜品ID，关联dish表（如果购物车项是菜品）
     */
    private Long dishId;
    
    /**
     * 套餐ID，关联setmeal表（如果购物车项是套餐）
     */
    private Long setmealId;
    
    /**
     * 菜品口味（JSON格式字符串）
     */
    private String dishFlavor;
    
    /**
     * 商品数量
     */
    private Integer number;
    
    /**
     * 商品金额（单价）
     */
    private BigDecimal amount;
    
    /**
     * 商品图片URL
     */
    private String image;
    
    /**
     * 分类名称（冗余字段，便于前端显示）
     */
    private String categoryName;
}

