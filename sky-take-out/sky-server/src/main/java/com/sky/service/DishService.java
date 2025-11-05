package com.sky.service;

import com.sky.dto.DishDTO;
import com.sky.dto.DishPageQueryDTO;
import com.sky.result.PageResult;
import com.sky.vo.DishVO;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

/**
 * 菜品服务接口
 * 提供菜品相关的业务逻辑方法，包括新增、查询、修改、删除、导入等
 * 
 * @author sky
 * @since 2024-01-01
 */
public interface DishService {

    /**
     * 新增菜品
     * 创建新的菜品，包括菜品基本信息和口味信息
     * 
     * @param dishDTO 菜品数据传输对象，包含菜品基本信息和口味列表
     */
    void save(DishDTO dishDTO);

    /**
     * 分页查询菜品
     * 根据条件分页查询菜品列表
     * 
     * @param dishPageQueryDTO 菜品分页查询数据传输对象，包含页码、每页记录数、菜品名称、分类ID、状态等查询条件
     * @return PageResult 分页结果，包含总记录数和菜品列表
     */
    PageResult pageQuery(DishPageQueryDTO dishPageQueryDTO);

    /**
     * 批量删除菜品
     * 批量删除指定的菜品，需要检查菜品是否有关联的套餐
     * 
     * @param ids 菜品ID列表
     * @throws DeletionNotAllowedException 如果菜品有关联的套餐，则抛出异常
     */
    void deleteBatch(List<Long> ids);

    /**
     * 根据ID查询菜品和口味
     * 查询指定菜品的详细信息，包括菜品基本信息和口味列表
     * 
     * @param id 菜品ID
     * @return DishVO 菜品视图对象，包含菜品基本信息和口味列表
     */
    DishVO getByIdWithFlavor(Long id);

    /**
     * 修改菜品和口味
     * 更新菜品的基本信息和口味信息
     * 
     * @param dishDTO 菜品数据传输对象，包含菜品ID和要修改的信息
     */
    void updateWithFlavor(DishDTO dishDTO);

    /**
     * 启用或停用菜品
     * 修改菜品的销售状态
     * 
     * @param status 菜品状态：1-起售，0-停售
     * @param id 菜品ID
     */
    void startOrStop(Integer status, Long id);

    /**
     * 根据分类ID查询菜品
     * 查询指定分类下的所有菜品，用于用户端展示
     * 
     * @param categoryId 分类ID
     * @return List<DishVO> 菜品列表，包含菜品基本信息
     */
    List<DishVO> listByCategoryId(Long categoryId);

    /**
     * 根据分类ID查询菜品（包含口味）
     * 查询指定分类下的所有菜品及其口味信息，用于用户端展示
     * 
     * @param categoryId 分类ID
     * @return List<DishVO> 菜品列表，包含菜品基本信息和口味列表
     */
    List<DishVO> listWithFlavor(Long categoryId);

    /**
     * 菜品搜索
     * 根据菜品名称模糊搜索菜品
     * 
     * @param name 菜品名称（支持模糊匹配）
     * @return List<DishVO> 匹配的菜品列表
     */
    List<DishVO> searchDishes(String name);
    
    /**
     * 从Excel导入菜品
     * 从Excel文件中批量导入菜品数据
     * 
     * @param file Excel文件
     * @return int 导入成功的数量
     * @throws IOException 文件读取失败时抛出异常
     */
    int importDishes(MultipartFile file) throws IOException;
}