package com.sky.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 套餐总览视图对象
 * 用于返回套餐总览统计信息，包含已启售和已停售的套餐数量
 * 
 * @author sky
 * @since 2024-01-01
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SetmealOverViewVO implements Serializable {
    
    /**
     * 已启售数量（状态为1的套餐）
     */
    private Integer sold;

    /**
     * 已停售数量（状态为0的套餐）
     */
    private Integer discontinued;
}
