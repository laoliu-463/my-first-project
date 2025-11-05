package com.sky.vo;

import com.sky.entity.DishFlavor;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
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
 * 菜品视图对象
 * 用于返回菜品信息给前端，包含菜品基本信息和口味列表
 * 
 * @author sky
 * @since 2024-01-01
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(description = "菜品数据模型")
public class DishVO implements Serializable {

    /**
     * 菜品ID，主键
     */
    @ApiModelProperty("主键")
    private Long id;

    /**
     * 菜品名称
     */
    @ApiModelProperty("菜品名称")
    private String name;

    /**
     * 菜品分类ID，关联category表
     */
    @ApiModelProperty("菜品分类id")
    private Long categoryId;

    /**
     * 菜品价格
     */
    @ApiModelProperty("菜品价格")
    private BigDecimal price;

    /**
     * 商品码，用于商品管理
     */
    @ApiModelProperty("商品码")
    private String code;

    /**
     * 菜品图片URL
     */
    @ApiModelProperty("图片")
    private String image;

    /**
     * 菜品描述信息
     */
    @ApiModelProperty("描述信息")
    private String description;

    /**
     * 菜品状态，0-停售，1-起售
     */
    @ApiModelProperty("0 停售 1 起售")
    private Integer status;

    /**
     * 排序顺序，数字越小越靠前
     */
    @ApiModelProperty("顺序")
    private Integer sort;

    /**
     * 创建时间
     */
    @ApiModelProperty("创建时间")
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @ApiModelProperty("更新时间")
    private LocalDateTime updateTime;

    /**
     * 创建人ID
     */
    @ApiModelProperty("创建人")
    private Long createUser;

    /**
     * 更新人ID
     */
    @ApiModelProperty("修改人")
    private Long updateUser;

    /**
     * 菜品口味列表
     */
    @ApiModelProperty("菜品口味")
    private List<DishFlavor> flavors = new ArrayList<>();

}