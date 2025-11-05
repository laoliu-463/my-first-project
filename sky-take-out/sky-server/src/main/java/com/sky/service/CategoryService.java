package com.sky.service;

import com.sky.dto.CategoryDTO;
import com.sky.dto.CategoryPageQueryDTO;
import com.sky.entity.Category;
import com.sky.result.PageResult;

import java.util.List;

/**
 * 分类服务接口
 * 提供分类相关的业务逻辑方法，包括新增、查询、修改、删除等
 * 
 * @author sky
 * @since 2024-01-01
 */
public interface CategoryService {

    /**
     * 新增分类
     * 创建新的菜品分类或套餐分类
     * 
     * @param categoryDTO 分类数据传输对象，包含分类类型、名称、排序等
     */
    void save(CategoryDTO categoryDTO);

    /**
     * 分页查询分类
     * 根据条件分页查询分类列表
     * 
     * @param categoryPageQueryDTO 分类分页查询数据传输对象，包含页码、每页记录数、分类名称、分类类型等查询条件
     * @return PageResult 分页结果，包含总记录数和分类列表
     */
    PageResult pageQuery(CategoryPageQueryDTO categoryPageQueryDTO);

    /**
     * 根据ID删除分类
     * 删除指定分类，需要检查分类下是否有关联的菜品或套餐
     * 
     * @param id 分类ID
     * @throws DeletionNotAllowedException 如果分类下有关联的菜品或套餐，则抛出异常
     */
    void deleteById(Long id);

    /**
     * 修改分类
     * 更新分类的基本信息
     * 
     * @param categoryDTO 分类数据传输对象，包含分类ID和要修改的信息
     * @throws CategoryNameAlreadyExistsException 如果分类名称已存在，则抛出异常
     */
    void update(CategoryDTO categoryDTO);

    /**
     * 启用、禁用分类
     * 修改分类的启用状态
     * 
     * @param status 分类状态：1-启用，0-禁用
     * @param id 分类ID
     */
    void startOrStop(Integer status, Long id);

    /**
     * 查询分类列表
     * 根据分类类型查询分类列表，用于下拉选择等场景
     * 
     * @param type 分类类型：1-菜品分类，2-套餐分类
     * @return List<Category> 分类列表
     */
    List<Category> list(Integer type);
}