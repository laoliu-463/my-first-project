package com.sky.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.sky.entity.SetmealDish;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * 套餐数据传输对象
 * 用于接收和传递套餐信息，主要用于新增和修改套餐时的数据传输
 * 包含套餐基本信息和套餐菜品关联列表
 * 
 * @author sky
 * @since 2024-01-01
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class SetmealDTO implements Serializable {

    /**
     * 套餐ID，修改时必填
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
     * 套餐菜品关联关系列表
     */
    private List<SetmealDish> setmealDishes = new ArrayList<>();

}
