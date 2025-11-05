package com.sky.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 购物车统计信息VO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ShoppingCartStatisticsVO implements Serializable {

    /**
     * 购物车商品总数量
     */
    private Integer totalCount;

    /**
     * 购物车商品总金额
     */
    private BigDecimal totalAmount;

    /**
     * 购物车中不同商品的种类数
     */
    private Integer itemCount;

}
