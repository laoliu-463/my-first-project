package com.sky.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 分类数据传输对象
 * 用于接收和传递分类信息，主要用于新增和修改分类时的数据传输
 * 
 * @author sky
 * @since 2024-01-01
 */
@Data
public class CategoryDTO implements Serializable {

    /**
     * 分类ID，主键，修改时必填
     */
    private Long id;

    /**
     * 分类类型，1-菜品分类，2-套餐分类
     */
    private Integer type;

    /**
     * 分类名称
     */
    private String name;

    /**
     * 排序顺序，数字越小越靠前
     */
    private Integer sort;

}
