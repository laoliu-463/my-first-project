package com.sky.mapper;

import com.github.pagehelper.Page;
import com.sky.annotation.AutoFill;
import com.sky.dto.DishPageQueryDTO;
import com.sky.entity.Dish;
import com.sky.enumeration.OperationType;
import com.sky.vo.DishVO;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

/**
 * 菜品数据访问层接口
 * 提供菜品相关的数据库操作方法，包括查询、新增、修改、删除、分页查询等
 * 
 * @author sky
 * @since 2024-01-01
 */
@Mapper
public interface DishMapper {

    /**
     * 根据分类ID查询菜品数量
     * 用于校验分类下是否有关联的菜品，删除分类前需要检查
     *
     * @param categoryId 分类ID
     * @return Integer 菜品数量
     */
    @Select("select count(id) from dish where category_id = #{categoryId}")
    Integer countByCategoryId(Long categoryId);

    /**
     * 插入菜品数据
     * 插入新的菜品记录，自动填充创建时间和更新时间，以及创建人和更新人
     *
     * @param dish 菜品信息，包含名称、分类、价格、图片、描述等
     */
    @AutoFill(value = OperationType.INSERT)
    void insert(Dish dish);

    /**
     * 菜品分页查询
     * 支持按菜品名称、分类、状态等条件查询，使用PageHelper进行分页
     *
     * @param dishPageQueryDTO 分页查询参数，包含页码、每页记录数、查询条件等
     * @return Page<DishVO> 分页结果，包含总记录数和菜品列表（包含分类名称）
     */
    Page<DishVO> pageQuery(DishPageQueryDTO dishPageQueryDTO);

    /**
     * 根据主键查询菜品
     * 查询指定菜品的详细信息
     *
     * @param id 菜品ID
     * @return Dish 菜品信息，如果不存在返回null
     */
    @Select("select * from dish where id = #{id}")
    Dish getById(Long id);

    /**
     * 根据主键删除菜品数据
     * 删除指定的菜品记录
     *
     * @param id 菜品ID
     */
    @Delete("delete from dish where id = #{id}")
    void deleteById(Long id);

    /**
     * 根据ID动态修改菜品数据
     * 更新菜品的基本信息，只更新非空字段
     * 自动填充更新时间和更新人
     *
     * @param dish 菜品信息，必须包含菜品ID
     */
    @AutoFill(value = OperationType.UPDATE)
    void update(Dish dish);

    /**
     * 动态条件查询菜品列表
     * 根据条件查询菜品列表，支持按分类ID、状态、名称等条件查询
     *
     * @param dish 查询条件，包含分类ID、状态、名称等
     * @return List<Dish> 菜品列表
     */
    List<Dish> list(Dish dish);

    /**
     * 根据套餐ID查询菜品列表
     * 查询指定套餐中包含的所有菜品
     *
     * @param setmealId 套餐ID
     * @return List<Dish> 菜品列表
     */
    @Select("select a.* from dish a left join setmeal_dish b on a.id = b.dish_id where b.setmeal_id = #{setmealId}")
    List<Dish> getBySetmealId(Long setmealId);
    
    /**
     * 批量插入菜品数据
     * 批量插入菜品记录，用于Excel导入等场景
     *
     * @param dishes 菜品列表
     */
    void insertBatch(List<Dish> dishes);

    /**
     * 根据条件统计菜品数量
     * 根据状态等条件统计菜品数量，用于数据统计
     *
     * @param map 查询条件，包含status等
     * @return Integer 菜品数量
     */
    Integer countByMap(Map<String, Object> map);
}