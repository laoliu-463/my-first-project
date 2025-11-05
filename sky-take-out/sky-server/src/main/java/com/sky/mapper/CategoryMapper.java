package com.sky.mapper;

import com.github.pagehelper.Page;
import com.sky.annotation.AutoFill;
import com.sky.dto.CategoryPageQueryDTO;
import com.sky.entity.Category;
import com.sky.enumeration.OperationType;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import java.util.List;

/**
 * 分类数据访问层接口
 * 提供分类相关的数据库操作方法，包括查询、新增、修改、删除、分页查询等
 * 
 * @author sky
 * @since 2024-01-01
 */
@Mapper
public interface CategoryMapper {

    /**
     * 根据类型查询分类列表
     * 查询指定类型的分类列表，只返回启用状态的分类
     * 按排序字段升序排列
     *
     * @param type 分类类型，1-菜品分类，2-套餐分类
     * @return List<Category> 分类列表，只包含启用状态的分类
     */
    List<Category> list(Integer type);
    
    /**
     * 分类分页查询
     * 支持按分类名称模糊查询和按类型精确查询，使用PageHelper进行分页
     *
     * @param categoryPageQueryDTO 分页查询参数，包含页码、每页记录数、分类名称（可选）、类型（可选）
     * @return Page<Category> 分页结果，包含总记录数和分类列表
     */
    Page<Category> pageQuery(CategoryPageQueryDTO categoryPageQueryDTO);
    
    /**
     * 插入分类数据
     * 插入新的分类记录，自动填充创建时间和更新时间，以及创建人和更新人
     *
     * @param category 分类信息，包含类型、名称、排序等
     */
    @AutoFill(OperationType.INSERT)
    @Insert("insert into category (name, type, sort, status, create_time, update_time, create_user, update_user) " +
            "values (#{name}, #{type}, #{sort}, #{status}, #{createTime}, #{updateTime}, #{createUser}, #{updateUser})")
    void insert(Category category);
    
    /**
     * 根据ID删除分类
     * 删除指定的分类记录
     *
     * @param id 分类ID
     */
    @Delete("delete from category where id = #{id}")
    void deleteById(Long id);
    
    /**
     * 根据ID修改分类
     * 更新分类的基本信息，自动填充更新时间和更新人
     *
     * @param category 分类信息，必须包含分类ID
     */
    @AutoFill(OperationType.UPDATE)
    void update(Category category);
    
    /**
     * 根据名称查询分类
     * 查询指定名称的分类，用于校验分类名称是否已存在
     *
     * @param name 分类名称
     * @return Category 分类信息，如果不存在返回null
     */
    @Select("select * from category where name = #{name} and type = 1 limit 1")
    Category getByName(String name);
}