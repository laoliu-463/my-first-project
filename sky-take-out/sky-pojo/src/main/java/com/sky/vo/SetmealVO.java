package com.sky.vo;

import com.sky.entity.SetmealDish;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 套餐视图对象
 * 用于返回套餐信息给前端，包含套餐基本信息和套餐菜品关联列表
 * 
 * @author sky
 * @since 2024-01-01
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SetmealVO implements Serializable {

    /**
     * 套餐ID，主键
     */
    private Long id;

    /**
     * 套餐分类ID，关联category表
     */
    private Long categoryId;

    /**
     * 套餐名称
     */
    private String name;

    /**
     * 套餐价格
     */
    private BigDecimal price;

    /**
     * 套餐状态，0-停用，1-启用
     */
    private Integer status;

    /**
     * 套餐描述信息
     */
    private String description;

    /**
     * 套餐图片URL
     */
    private String image;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;

    /**
     * 分类名称（冗余字段，便于前端显示）
     */
    private String categoryName;

    /**
     * 套餐和菜品的关联关系列表
     */
    private List<SetmealDish> setmealDishes = new ArrayList<>();
}
