package com.sky.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 菜品总览视图对象
 * 用于返回菜品总览统计信息，包含已启售和已停售的菜品数量
 * 
 * @author sky
 * @since 2024-01-01
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DishOverViewVO implements Serializable {
    
    /**
     * 已启售数量（状态为1的菜品）
     */
    private Integer sold;

    /**
     * 已停售数量（状态为0的菜品）
     */
    private Integer discontinued;
}
