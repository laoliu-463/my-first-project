package com.sky.controller.admin;

import com.sky.dto.CategoryDTO;
import com.sky.dto.CategoryPageQueryDTO;
import com.sky.entity.Category;
import com.sky.result.PageResult;
import com.sky.result.Result;
import com.sky.service.CategoryService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 分类管理控制器
 * 提供菜品分类和套餐分类的管理接口，包括新增、修改、删除、查询、启用/禁用等功能
 * 
 * @author sky
 * @since 2024-01-01
 */
@RestController
@RequestMapping("/admin/category")
@Slf4j
@Api(tags = "分类相关接口")
public class CategoryController {

    @Autowired
    private CategoryService categoryService;

    /**
     * 新增分类
     * 创建新的菜品分类或套餐分类，默认状态为禁用
     *
     * @param categoryDTO 分类信息，包含类型、名称、排序等
     * @return Result<String> 新增成功
     * @throws CategoryNameAlreadyExistsException 分类名称已存在
     */
    @PostMapping
    @ApiOperation("新增分类")
    public Result<String> save(@RequestBody CategoryDTO categoryDTO){
        log.info("新增分类：{}", categoryDTO);
        categoryService.save(categoryDTO);
        return Result.success();
    }

    /**
     * 分类分页查询
     * 支持按分类名称模糊查询和按类型精确查询，支持分页
     *
     * @param categoryPageQueryDTO 分页查询参数，包含页码、每页记录数、分类名称（可选）、类型（可选）
     * @return Result<PageResult> 分页结果，包含总记录数和分类列表
     */
    @GetMapping("/page")
    @ApiOperation("分类分页查询")
    public Result<PageResult> page(CategoryPageQueryDTO categoryPageQueryDTO){
        log.info("分页查询：{}", categoryPageQueryDTO);
        PageResult pageResult = categoryService.pageQuery(categoryPageQueryDTO);
        return Result.success(pageResult);
    }

    /**
     * 删除分类
     * 删除指定的分类，如果分类下有关联的菜品或套餐则不允许删除
     *
     * @param id 分类ID
     * @return Result<String> 删除成功
     * @throws DeletionNotAllowedException 分类下有关联的菜品或套餐，不允许删除
     */
    @DeleteMapping
    @ApiOperation("删除分类")
    public Result<String> deleteById(Long id){
        log.info("删除分类：{}", id);
        categoryService.deleteById(id);
        return Result.success();
    }

    /**
     * 修改分类
     * 更新分类的基本信息，包括名称、类型、排序、状态等
     *
     * @param categoryDTO 分类信息，必须包含分类ID
     * @return Result<String> 修改成功
     */
    @PutMapping
    @ApiOperation("修改分类")
    public Result<String> update(@RequestBody CategoryDTO categoryDTO){
        categoryService.update(categoryDTO);
        return Result.success();
    }

    /**
     * 启用或禁用分类
     * 修改分类的状态，0-禁用，1-启用
     *
     * @param status 分类状态，0-禁用，1-启用
     * @param id 分类ID
     * @return Result<String> 操作成功
     */
    @PostMapping("/status/{status}")
    @ApiOperation("启用禁用分类")
    public Result<String> startOrStop(@PathVariable("status") Integer status, Long id){
        categoryService.startOrStop(status,id);
        return Result.success();
    }

    /**
     * 根据类型查询分类列表
     * 查询指定类型的所有分类，按排序字段升序排列
     *
     * @param type 分类类型，1-菜品分类，2-套餐分类
     * @return Result<List<Category>> 分类列表
     */
    @GetMapping("/list")
    @ApiOperation("根据类型查询分类")
    public Result<List<Category>> list(Integer type){
        List<Category> list = categoryService.list(type);
        return Result.success(list);
    }
}
