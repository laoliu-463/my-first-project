package com.sky.service;

import com.sky.dto.SetmealDTO;
import com.sky.dto.SetmealPageQueryDTO;
import com.sky.result.PageResult;
import com.sky.vo.SetmealVO;

import java.util.List;

/**
 * 套餐服务接口
 * 提供套餐相关的业务逻辑方法，包括新增、查询、修改、删除等
 * 
 * @author sky
 * @since 2024-01-01
 */
public interface SetmealService {

    /**
     * 新增套餐
     * 创建新的套餐，包括套餐基本信息和套餐菜品关联关系
     * 
     * @param setmealDTO 套餐数据传输对象，包含套餐基本信息和套餐菜品关联列表
     */
    void save(SetmealDTO setmealDTO);

    /**
     * 修改套餐
     * 更新套餐的基本信息和套餐菜品关联关系
     * 
     * @param setmealDTO 套餐数据传输对象，包含套餐ID和要修改的信息
     */
    void update(SetmealDTO setmealDTO);

    /**
     * 批量删除套餐
     * 批量删除指定的套餐
     * 
     * @param ids 套餐ID列表
     */
    void deleteBatch(List<Long> ids);

    /**
     * 启用或停用套餐
     * 修改套餐的启用状态，启用前需要检查套餐中的菜品是否都启用
     * 
     * @param status 套餐状态：1-启用，0-停用
     * @param id 套餐ID
     * @throws SetmealEnableFailedException 如果套餐中包含停售的菜品，则抛出异常
     */
    void startOrStop(Integer status, Long id);

    /**
     * 根据分类ID查询套餐（带缓存）
     * 查询指定分类下的所有套餐，使用Redis缓存提高性能
     * 
     * @param categoryId 分类ID
     * @return List<SetmealVO> 套餐列表，包含套餐基本信息
     */
    List<SetmealVO> listByCategoryId(Long categoryId);
    
    /**
     * 根据套餐ID查询套餐详情（含菜品）
     * 查询指定套餐的详细信息，包括套餐基本信息和套餐中的菜品列表
     * 
     * @param id 套餐ID
     * @return SetmealVO 套餐视图对象，包含套餐基本信息和套餐菜品列表
     */
    SetmealVO getByIdWithDish(Long id);
    
    /**
     * 清理套餐缓存
     * 清理Redis中的套餐缓存数据，用于套餐数据更新后刷新缓存
     * 
     * @param categoryId 分类ID，如果为null则清理所有套餐缓存
     */
    void cleanCache(Long categoryId);
    
    /**
     * 套餐分页查询
     * 根据条件分页查询套餐列表
     * 
     * @param setmealPageQueryDTO 套餐分页查询数据传输对象，包含页码、每页记录数、套餐名称、分类ID、状态等查询条件
     * @return PageResult 分页结果，包含总记录数和套餐列表
     */
    PageResult pageQuery(SetmealPageQueryDTO setmealPageQueryDTO);
}

