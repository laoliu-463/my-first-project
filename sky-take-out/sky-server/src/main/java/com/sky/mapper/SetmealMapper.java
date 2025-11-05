package com.sky.mapper;

import com.github.pagehelper.Page;
import com.sky.annotation.AutoFill;
import com.sky.dto.SetmealPageQueryDTO;
import com.sky.entity.Setmeal;
import com.sky.enumeration.OperationType;
import com.sky.vo.DishItemVO;
import com.sky.vo.SetmealVO;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

/**
 * 套餐数据访问层接口
 * 提供套餐相关的数据库操作方法，包括查询、新增、修改、删除、分页查询等
 * 
 * @author sky
 * @since 2024-01-01
 */
@Mapper
public interface SetmealMapper {

    /**
     * 根据分类ID查询套餐的数量
     * 用于校验分类下是否有关联的套餐，删除分类前需要检查
     *
     * @param categoryId 分类ID
     * @return Integer 套餐数量
     */
    @Select("select count(id) from setmeal where category_id = #{categoryId}")
    Integer countByCategoryId(Long categoryId);

    /**
     * 根据ID修改套餐
     * 更新套餐的基本信息，自动填充更新时间和更新人
     *
     * @param setmeal 套餐信息，必须包含套餐ID
     */
    @AutoFill(OperationType.UPDATE)
    void update(Setmeal setmeal);

    /**
     * 新增套餐
     * 插入新的套餐记录，自动填充创建时间和更新时间，以及创建人和更新人
     *
     * @param setmeal 套餐信息，包含名称、分类、价格、图片、描述等
     */
    @AutoFill(OperationType.INSERT)
    void insert(Setmeal setmeal);

    /**
     * 套餐分页查询
     * 支持按套餐名称、分类、状态等条件查询，使用PageHelper进行分页
     *
     * @param setmealPageQueryDTO 分页查询参数，包含页码、每页记录数、查询条件等
     * @return Page<SetmealVO> 分页结果，包含总记录数和套餐列表（包含分类名称）
     */
    Page<SetmealVO> pageQuery(SetmealPageQueryDTO setmealPageQueryDTO);

    /**
     * 根据ID查询套餐
     * 查询指定套餐的详细信息
     *
     * @param id 套餐ID
     * @return Setmeal 套餐信息，如果不存在返回null
     */
    @Select("select * from setmeal where id = #{id}")
    Setmeal getById(Long id);

    /**
     * 根据ID删除套餐
     * 删除指定的套餐记录
     *
     * @param setmealId 套餐ID
     */
    @Delete("delete from setmeal where id = #{id}")
    void deleteById(Long setmealId);

    /**
     * 根据ID查询套餐和套餐菜品关系
     * 查询套餐的详细信息以及套餐中包含的菜品列表
     *
     * @param id 套餐ID
     * @return SetmealVO 套餐信息，包含套餐基本信息和套餐菜品列表
     */
    SetmealVO getByIdWithDish(Long id);

    /**
     * 动态条件查询套餐列表
     * 根据条件查询套餐列表，支持按分类ID、状态等条件查询
     *
     * @param setmeal 查询条件，包含分类ID、状态等
     * @return List<Setmeal> 套餐列表
     */
    List<Setmeal> list(Setmeal setmeal);

    /**
     * 根据套餐ID查询菜品选项
     * 查询指定套餐中包含的所有菜品及其详细信息
     *
     * @param setmealId 套餐ID
     * @return List<DishItemVO> 菜品选项列表，包含菜品名称、份数、图片、描述等
     */
    @Select("select sd.name, sd.copies, d.image, d.description " +
            "from setmeal_dish sd left join dish d on sd.dish_id = d.id " +
            "where sd.setmeal_id = #{setmealId}")
    List<DishItemVO> getDishItemBySetmealId(Long setmealId);

    /**
     * 根据条件统计套餐数量
     * 根据状态等条件统计套餐数量，用于数据统计
     *
     * @param map 查询条件，包含status等
     * @return Integer 套餐数量
     */
    Integer countByMap(Map<String, Object> map);
}