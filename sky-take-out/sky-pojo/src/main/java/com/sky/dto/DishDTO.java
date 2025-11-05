package com.sky.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.sky.entity.DishFlavor;
import com.sky.json.BigDecimalDeserializer;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * 菜品数据传输对象
 * 用于接收和传递菜品信息，主要用于新增和修改菜品时的数据传输
 * 包含菜品基本信息和口味列表
 * 
 * @author sky
 * @since 2024-01-01
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class DishDTO implements Serializable {

    /**
     * 菜品ID，修改时必填
     */
    private Long id;
    
    /**
     * 菜品名称
     */
    private String name;
    
    /**
     * 菜品分类ID，关联category表
     */
    private Long categoryId;
    
    /**
     * 菜品价格
     */
    @JsonDeserialize(using = BigDecimalDeserializer.class)
    private BigDecimal price;
    
    /**
     * 菜品图片URL
     */
    private String image;
    
    /**
     * 菜品描述信息
     */
    private String description;
    
    /**
     * 菜品状态，0-停售，1-起售
     */
    private Integer status;
    
    /**
     * 菜品口味列表
     */
    private List<DishFlavor> flavors = new ArrayList<>();

}
