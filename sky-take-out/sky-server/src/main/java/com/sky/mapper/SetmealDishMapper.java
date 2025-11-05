package com.sky.mapper;

import com.sky.entity.SetmealDish;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 套餐菜品关联数据访问层接口
 * 提供套餐和菜品关联关系的数据库操作方法，包括查询、新增、删除等
 * 
 * @author sky
 * @since 2024-01-01
 */
@Mapper
public interface SetmealDishMapper {
    /**
     * 根据菜品ID列表查询对应的套餐ID列表
     * 用于删除菜品时检查是否有关联的套餐
     *
     * @param dishIds 菜品ID列表
     * @return List<Long> 套餐ID列表
     */
    List<Long> getSetmealIdsByDishIds(List<Long> dishIds);

    /**
     * 批量保存套餐和菜品的关联关系
     * 批量插入套餐菜品关联记录，用于新增或修改套餐时保存套餐菜品关系
     *
     * @param setmealDishes 套餐菜品关联列表，包含套餐ID、菜品ID、份数等
     */
    void insertBatch(List<SetmealDish> setmealDishes);

    /**
     * 根据套餐ID删除套餐和菜品的关联关系
     * 删除指定套餐的所有菜品关联记录
     *
     * @param setmealId 套餐ID
     */
    @Delete("delete from setmeal_dish where setmeal_id = #{setmealId}")
    void deleteBySetmealId(Long setmealId);
    
    /**
     * 根据套餐ID查询套餐菜品关系
     * 查询指定套餐中包含的所有菜品及其关联信息
     *
     * @param setmealId 套餐ID
     * @return List<SetmealDish> 套餐菜品关联列表，包含菜品ID、份数等
     */
    @Select("select * from setmeal_dish where setmeal_id = #{setmealId}")
    List<SetmealDish> getBySetmealId(Long setmealId);
}

