package com.sky.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 菜品项视图对象
 * 用于返回套餐中的菜品信息，包含菜品名称、份数、图片、描述等
 * 
 * @author sky
 * @since 2024-01-01
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DishItemVO implements Serializable {

    /**
     * 菜品名称
     */
    private String name;

    /**
     * 份数（该菜品在套餐中的数量）
     */
    private Integer copies;

    /**
     * 菜品图片URL
     */
    private String image;

    /**
     * 菜品描述信息
     */
    private String description;
}
