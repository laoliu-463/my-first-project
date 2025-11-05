package com.sky.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.sky.constant.MessageConstant;
import com.sky.constant.StatusConstant;
import com.sky.dto.CategoryDTO;
import com.sky.dto.CategoryPageQueryDTO;
import com.sky.entity.Category;
import com.sky.exception.DeletionNotAllowedException;
import com.sky.mapper.CategoryMapper;
import com.sky.mapper.DishMapper;
import com.sky.mapper.SetmealMapper;
import com.sky.result.PageResult;
import com.sky.service.CategoryService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 分类服务实现类
 * 提供分类相关的业务逻辑处理，包括新增、修改、删除、查询、启用/禁用等功能
 * 
 * @author sky
 * @since 2024-01-01
 */
@Service
@Slf4j
public class CategoryServiceImpl implements CategoryService {

    @Autowired
    private CategoryMapper categoryMapper;
    
    @Autowired
    private DishMapper dishMapper;
    
    @Autowired
    private SetmealMapper setmealMapper;

    /**
     * 新增分类
     * 创建新的菜品分类或套餐分类，默认状态为禁用
     * 自动填充创建时间和更新时间，以及创建人和更新人
     *
     * @param categoryDTO 分类信息，包含类型、名称、排序等
     * @throws CategoryNameAlreadyExistsException 分类名称已存在
     */
    public void save(CategoryDTO categoryDTO) {
        Category category = new Category();
        //属性拷贝
        BeanUtils.copyProperties(categoryDTO, category);
        
        //分类状态默认为禁用状态0
        category.setStatus(StatusConstant.DISABLE);
        
        categoryMapper.insert(category);
    }

    /**
     * 分页查询分类
     * 支持按分类名称模糊查询和按类型精确查询，使用PageHelper进行分页
     *
     * @param categoryPageQueryDTO 分页查询参数，包含页码、每页记录数、分类名称（可选）、类型（可选）
     * @return PageResult 分页结果，包含总记录数和分类列表
     */
    public PageResult pageQuery(CategoryPageQueryDTO categoryPageQueryDTO) {
        PageHelper.startPage(categoryPageQueryDTO.getPage(), categoryPageQueryDTO.getPageSize());
        //下一条sql进行分页，自动加入limit关键字分页
        Page<Category> page = categoryMapper.pageQuery(categoryPageQueryDTO);
        return new PageResult(page.getTotal(), page.getResult());
    }

    /**
     * 根据ID删除分类
     * 删除指定的分类，如果分类下有关联的菜品或套餐则不允许删除
     * 先检查关联关系，再执行删除操作
     *
     * @param id 分类ID
     * @throws DeletionNotAllowedException 分类下有关联的菜品或套餐，不允许删除
     */
    public void deleteById(Long id) {
        //查询当前分类是否关联了菜品，如果关联了就抛出业务异常
        Integer count = dishMapper.countByCategoryId(id);
        if(count > 0){
            //当前分类下有菜品，不能删除
            throw new DeletionNotAllowedException(MessageConstant.CATEGORY_BE_RELATED_BY_DISH);
        }

        //查询当前分类是否关联了套餐，如果关联了就抛出业务异常
        count = setmealMapper.countByCategoryId(id);
        if(count > 0){
            //当前分类下有套餐，不能删除
            throw new DeletionNotAllowedException(MessageConstant.CATEGORY_BE_RELATED_BY_SETMEAL);
        }

        //删除分类数据
        categoryMapper.deleteById(id);
    }

    /**
     * 修改分类
     * 更新分类的基本信息，包括名称、类型、排序、状态等
     * 自动更新更新时间和更新人
     *
     * @param categoryDTO 分类信息，必须包含分类ID
     */
    public void update(CategoryDTO categoryDTO) {
        log.info("修改分类：{}", categoryDTO);
        Category category = new Category();
        BeanUtils.copyProperties(categoryDTO, category);
        categoryMapper.update(category);
    }

    /**
     * 启用或禁用分类
     * 修改分类的状态，0-禁用，1-启用
     * 自动更新更新时间和更新人
     *
     * @param status 分类状态，0-禁用，1-启用
     * @param id 分类ID
     */
    public void startOrStop(Integer status, Long id) {
        log.info("启用/禁用分类：status={}, id={}", status, id);
        Category category = Category.builder()
                .id(id)
                .status(status)
                .build();
        categoryMapper.update(category);
    }

    /**
     * 查询分类列表
     * 根据分类类型查询分类列表，只返回启用状态的分类
     * 按排序字段升序排列
     *
     * @param type 分类类型，1-菜品分类，2-套餐分类
     * @return List<Category> 分类列表，只包含启用状态的分类
     */
    public List<Category> list(Integer type) {
        return categoryMapper.list(type);
    }
}