package com.sky.controller.user;

import com.sky.result.Result;
import com.sky.service.SetmealService;
import com.sky.vo.SetmealVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 用户端套餐管理控制器
 * 提供用户端套餐查询接口，用于小程序展示套餐列表和套餐详情
 * 使用Redis缓存套餐数据，提高查询性能
 * 
 * @author sky
 * @since 2024-01-01
 */
@RestController("userSetmealController")
@RequestMapping("/user/setmeal")
@Api(tags = "C端-套餐浏览接口")
@Slf4j
public class SetmealController {

    @Autowired
    private SetmealService setmealService;

    /**
     * 根据分类ID查询套餐列表
     * 查询指定分类下的所有套餐，只返回起售状态的套餐
     * 优先从Redis缓存查询，缓存未命中则查询数据库并更新缓存
     *
     * @param categoryId 分类ID
     * @return Result<List<SetmealVO>> 套餐列表
     */
    @GetMapping("/list")
    @ApiOperation("根据分类id查询套餐")
    public Result<List<SetmealVO>> list(Long categoryId) {
        log.info("根据分类id查询套餐: {}", categoryId);
        List<SetmealVO> list = setmealService.listByCategoryId(categoryId);
        return Result.success(list);
    }

    /**
     * 根据套餐ID查询套餐详情
     * 查询指定套餐的详细信息，包括套餐基本信息和套餐菜品列表
     *
     * @param id 套餐ID
     * @return Result<SetmealVO> 套餐信息，包含套餐和套餐菜品列表
     */
    @GetMapping("/{id}")
    @ApiOperation("根据套餐id查询套餐详情")
    public Result<SetmealVO> getById(@PathVariable Long id) {
        log.info("根据套餐id查询套餐详情: {}", id);
        SetmealVO setmealVO = setmealService.getByIdWithDish(id);
        return Result.success(setmealVO);
    }
}

