package com.sky.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 订单明细实体类
 * 对应数据库order_detail表，用于存储订单中的菜品或套餐明细信息
 * 
 * @author sky
 * @since 2024-01-01
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderDetail implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 订单明细ID，主键
     */
    private Long id;

    /**
     * 菜品或套餐名称
     */
    private String name;

    /**
     * 菜品或套餐图片URL
     */
    private String image;

    /**
     * 订单ID，关联orders表
     */
    private Long orderId;

    /**
     * 菜品ID，关联dish表（如果订单项是菜品）
     */
    private Long dishId;

    /**
     * 套餐ID，关联setmeal表（如果订单项是套餐）
     */
    private Long setmealId;

    /**
     * 菜品口味（JSON格式字符串）
     */
    private String dishFlavor;

    /**
     * 数量
     */
    private Integer number;

    /**
     * 金额（单价 * 数量）
     */
    private BigDecimal amount;

}