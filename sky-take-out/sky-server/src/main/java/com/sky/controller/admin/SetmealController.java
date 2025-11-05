package com.sky.controller.admin;

import com.sky.dto.SetmealDTO;
import com.sky.dto.SetmealPageQueryDTO;
import com.sky.result.PageResult;
import com.sky.result.Result;
import com.sky.service.SetmealService;
import com.sky.vo.SetmealVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 套餐管理控制器
 * 提供套餐相关的管理接口，包括新增、修改、删除、查询、启用/禁用等功能
 * 
 * @author sky
 * @since 2024-01-01
 */
@RestController("adminSetmealController")
@RequestMapping("/admin/setmeal")
@Api(tags = "套餐管理")
@Slf4j
public class SetmealController {

    @Autowired
    private SetmealService setmealService;

    /**
     * 新增套餐
     * 创建新的套餐，包含套餐基本信息和套餐菜品关联信息
     *
     * @param setmealDTO 套餐信息，包含名称、分类、价格、图片、描述、套餐菜品列表等
     * @return Result<String> 新增成功
     */
    @PostMapping
    @ApiOperation("新增套餐")
    public Result<String> save(@RequestBody SetmealDTO setmealDTO) {
        log.info("新增套餐：{}", setmealDTO);
        setmealService.save(setmealDTO);
        return Result.success();
    }

    /**
     * 套餐分页查询
     * 支持按套餐名称、分类、状态等条件查询，支持分页
     *
     * @param setmealPageQueryDTO 分页查询参数，包含页码、每页记录数、查询条件等
     * @return Result<PageResult> 分页结果，包含总记录数和套餐列表
     */
    @GetMapping("/page")
    @ApiOperation("套餐分页查询")
    public Result<PageResult> page(SetmealPageQueryDTO setmealPageQueryDTO) {
        log.info("套餐分页查询：{}", setmealPageQueryDTO);
        PageResult pageResult = setmealService.pageQuery(setmealPageQueryDTO);
        return Result.success(pageResult);
    }

    /**
     * 批量删除套餐
     * 根据套餐ID列表批量删除套餐，如果套餐在售则不允许删除
     *
     * @param ids 套餐ID列表
     * @return Result<String> 删除成功
     * @throws DeletionNotAllowedException 套餐在售，不允许删除
     */
    @DeleteMapping
    @ApiOperation("批量删除套餐")
    public Result<String> delete(@RequestParam List<Long> ids) {
        log.info("批量删除套餐：{}", ids);
        setmealService.deleteBatch(ids);
        return Result.success();
    }

    /**
     * 根据ID查询套餐
     * 查询指定套餐的详细信息，包括套餐基本信息和套餐菜品列表
     *
     * @param id 套餐ID
     * @return Result<SetmealVO> 套餐信息，包含套餐和套餐菜品列表
     */
    @GetMapping("/{id}")
    @ApiOperation("根据id查询套餐")
    public Result<SetmealVO> getById(@PathVariable Long id) {
        log.info("根据id查询套餐：{}", id);
        SetmealVO setmealVO = setmealService.getByIdWithDish(id);
        return Result.success(setmealVO);
    }

    /**
     * 修改套餐
     * 更新套餐的基本信息和套餐菜品关联信息
     *
     * @param setmealDTO 套餐信息，必须包含套餐ID
     * @return Result<String> 修改成功
     */
    @PutMapping
    @ApiOperation("修改套餐")
    public Result<String> update(@RequestBody SetmealDTO setmealDTO) {
        log.info("修改套餐：{}", setmealDTO);
        setmealService.update(setmealDTO);
        return Result.success();
    }

    /**
     * 启用或禁用套餐
     * 修改套餐的状态，0-停售，1-起售
     * 如果套餐内包含未启售的菜品，则不允许启售
     *
     * @param status 套餐状态，0-停售，1-起售
     * @param id 套餐ID
     * @return Result<String> 操作成功
     * @throws SetmealEnableFailedException 套餐内包含未启售菜品，无法启售
     */
    @PostMapping("/status/{status}")
    @ApiOperation("启用或停用套餐")
    public Result<String> startOrStop(@PathVariable Integer status, Long id) {
        log.info("启用或停用套餐：status={}, id={}", status, id);
        setmealService.startOrStop(status, id);
        return Result.success();
    }
}

