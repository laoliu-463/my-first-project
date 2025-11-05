package com.sky.controller.user;

import com.sky.entity.Dish;
import com.sky.result.Result;
import com.sky.service.DishService;
import com.sky.vo.DishVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 用户端菜品管理控制器
 * 提供用户端菜品查询接口，用于小程序展示菜品列表和搜索菜品
 * 
 * @author sky
 * @since 2024-01-01
 */
@RestController("userDishController")
@RequestMapping("/user/dish")
@Api(tags = "C端-菜品管理接口")
@Slf4j
public class DishController {

    @Autowired
    private DishService dishService;

    /**
     * 根据分类ID查询菜品列表
     * 查询指定分类下的所有菜品，只返回起售状态的菜品
     * 包含菜品基本信息和口味列表
     *
     * @param categoryId 分类ID
     * @return Result<List<DishVO>> 菜品列表，包含菜品和口味信息
     */
    @GetMapping("/list")
    @ApiOperation("根据分类id查询菜品")
    public Result<List<DishVO>> list(Long categoryId) {
        log.info("根据分类id查询菜品：{}", categoryId);
        List<DishVO> list = dishService.listWithFlavor(categoryId);
        return Result.success(list);
    }

    /**
     * 菜品搜索
     * 根据菜品名称搜索菜品，只返回起售状态的菜品
     * 包含菜品基本信息和口味列表
     *
     * @param name 菜品名称（可选，模糊查询）
     * @return Result<List<DishVO>> 菜品列表，包含菜品和口味信息
     */
    @GetMapping("/search")
    @ApiOperation("菜品搜索")
    public Result<List<DishVO>> search(@RequestParam(required = false) String name) {
        log.info("菜品搜索：{}", name);
        List<DishVO> list = dishService.searchDishes(name);
        return Result.success(list);
    }
}



