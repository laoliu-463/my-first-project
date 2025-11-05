package com.sky.controller.admin;

import com.sky.dto.DishDTO;
import com.sky.dto.DishPageQueryDTO;
import com.sky.result.PageResult;
import com.sky.result.Result;
import com.sky.service.DishService;
import com.sky.vo.DishVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

/**
 * 菜品管理控制器
 * 提供菜品相关的管理接口，包括新增、修改、删除、查询、启用/禁用、批量导入等功能
 * 
 * @author sky
 * @since 2024-01-01
 */
@RestController
@RequestMapping("/admin/dish")
@Api(tags = "菜品管理")
@Slf4j
public class DishController {

    @Autowired
    private DishService dishService;

    /**
     * 新增菜品
     * 创建新的菜品，包含菜品基本信息和口味信息
     *
     * @param dishDTO 菜品信息，包含名称、分类、价格、图片、描述、口味列表等
     * @return Result<String> 新增成功
     */
    @PostMapping
    @ApiOperation("新增菜品")
    public Result<String> save(@RequestBody DishDTO dishDTO) {
        log.info("新增菜品: {}", dishDTO);
        dishService.save(dishDTO);
        return Result.success();
    }

    /**
     * 分页查询菜品
     * 支持按菜品名称、分类、状态等条件查询，支持分页
     *
     * @param dishPageQueryDTO 分页查询参数，包含页码、每页记录数、查询条件等
     * @return Result<PageResult> 分页结果，包含总记录数和菜品列表
     */
    @GetMapping("/page")
    @ApiOperation("分页查询菜品")
    public Result<PageResult> page(DishPageQueryDTO dishPageQueryDTO) {
        log.info("分页查询菜品: {}", dishPageQueryDTO);
        PageResult pageResult = dishService.pageQuery(dishPageQueryDTO);
        return Result.success(pageResult);
    }

    /**
     * 批量删除菜品
     * 根据菜品ID列表批量删除菜品，如果菜品在售则不允许删除
     *
     * @param ids 菜品ID列表
     * @return Result<String> 删除成功
     * @throws DeletionNotAllowedException 菜品在售，不允许删除
     */
    @DeleteMapping
    @ApiOperation("批量删除菜品")
    public Result<String> delete(@RequestParam List<Long> ids) {
        log.info("批量删除菜品: {}", ids);
        dishService.deleteBatch(ids);
        return Result.success();
    }

    /**
     * 根据ID查询菜品
     * 查询指定菜品的详细信息，包括菜品基本信息和口味信息
     *
     * @param id 菜品ID
     * @return Result<DishVO> 菜品信息，包含菜品和口味列表
     */
    @GetMapping("/{id}")
    @ApiOperation("根据id查询菜品")
    public Result<DishVO> getById(@PathVariable Long id) {
        log.info("根据id查询菜品: {}", id);
        DishVO dishVO = dishService.getByIdWithFlavor(id);
        return Result.success(dishVO);
    }

    /**
     * 修改菜品
     * 更新菜品的基本信息和口味信息
     *
     * @param dishDTO 菜品信息，必须包含菜品ID
     * @return Result<String> 修改成功
     */
    @PutMapping
    @ApiOperation("修改菜品")
    public Result<String> update(@RequestBody DishDTO dishDTO) {
        log.info("修改菜品: {}", dishDTO);
        dishService.updateWithFlavor(dishDTO);
        return Result.success();
    }

    /**
     * 启用或禁用菜品
     * 修改菜品的状态，0-停售，1-起售
     *
     * @param status 菜品状态，0-停售，1-起售
     * @param id 菜品ID
     * @return Result<String> 操作成功
     */
    @PostMapping("/status/{status}")
    @ApiOperation("启用或停用菜品")
    public Result<String> startOrStop(@PathVariable Integer status, Long id) {
        log.info("启用或停用菜品: status={}, id={}", status, id);
        dishService.startOrStop(status, id);
        return Result.success();
    }

    /**
     * 根据分类ID查询菜品列表
     * 查询指定分类下的所有菜品，用于套餐管理中选择菜品
     *
     * @param categoryId 分类ID
     * @return Result<List<DishVO>> 菜品列表
     */
    @GetMapping("/list")
    @ApiOperation("根据分类id查询菜品")
    public Result<List<DishVO>> list(Long categoryId) {
        log.info("根据分类id查询菜品: {}", categoryId);
        List<DishVO> list = dishService.listByCategoryId(categoryId);
        return Result.success(list);
    }

    /**
     * 批量导入菜品
     * 从Excel文件批量导入菜品数据，支持菜品基本信息和口味信息的导入
     *
     * @param file Excel文件，包含菜品数据
     * @return Result<String> 导入结果，包含导入成功的记录数
     * @throws IOException 文件读取失败
     */
    @PostMapping("/import")
    @ApiOperation("批量导入菜品")
    public Result<String> importDishes(MultipartFile file) {
        log.info("批量导入菜品: {}", file.getOriginalFilename());
        
        try {
            int count = dishService.importDishes(file);
            return Result.success("成功导入" + count + "条菜品数据");
        } catch (IOException e) {
            log.error("导入菜品失败: {}", e.getMessage());
            return Result.error("导入失败：" + e.getMessage());
        }
    }

}
