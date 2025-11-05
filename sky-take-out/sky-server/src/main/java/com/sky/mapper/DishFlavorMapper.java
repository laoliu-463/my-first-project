package com.sky.mapper;

import com.sky.entity.DishFlavor;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 菜品口味数据访问层接口
 * 提供菜品口味相关的数据库操作方法，包括查询、新增、删除等
 * 
 * @author sky
 * @since 2024-01-01
 */
@Mapper
public interface DishFlavorMapper {
    /**
     * 批量插入口味数据
     * 批量插入菜品口味记录，用于新增或修改菜品时保存口味信息
     *
     * @param flavors 口味列表，包含菜品ID、口味名称、口味值等
     */
    void insertBatch(List<DishFlavor> flavors);

    /**
     * 根据菜品ID删除对应的口味数据
     * 删除指定菜品的所有口味记录
     *
     * @param dishId 菜品ID
     */
    @Delete("delete from dish_flavor where dish_id = #{dishId}")
    void deleteByDishId(Long dishId);

    /**
     * 根据菜品ID查询对应的口味数据
     * 查询指定菜品的所有口味信息
     *
     * @param dishId 菜品ID
     * @return List<DishFlavor> 口味列表，包含口味名称、口味值等
     */
    @Select("select * from dish_flavor where dish_id = #{dishId}")
    List<DishFlavor> getByDishId(Long dishId);
    
    /**
     * 根据菜品ID列表批量删除口味数据
     * 批量删除多个菜品的口味记录，用于批量删除菜品时清理关联数据
     *
     * @param dishIds 菜品ID列表
     */
    void deleteByDishIds(List<Long> dishIds);
}