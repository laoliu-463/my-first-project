package com.sky.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 商品销量数据传输对象
 * 用于统计和传递商品销量信息，主要用于报表统计
 * 
 * @author sky
 * @since 2024-01-01
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class GoodsSalesDTO implements Serializable {
    
    /**
     * 商品名称（菜品或套餐名称）
     */
    private String name;

    /**
     * 销量（销售数量）
     */
    private Integer number;
}
