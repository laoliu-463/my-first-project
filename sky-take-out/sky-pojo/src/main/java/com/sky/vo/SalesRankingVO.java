package com.sky.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 商品销量排名视图对象
 * 用于返回商品销量排名数据，包含排名、商品名称、销量、销售额等
 * 
 * @author sky
 * @since 2024-01-01
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SalesRankingVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 排名（从1开始）
     */
    private Integer ranking;

    /**
     * 商品名称（菜品或套餐名称）
     */
    private String name;

    /**
     * 销量（销售数量）
     */
    private Integer sales;

    /**
     * 销售额（元）
     */
    private Double revenue;

    /**
     * 占比（百分比，0-100）
     */
    private Double percentage;
}

