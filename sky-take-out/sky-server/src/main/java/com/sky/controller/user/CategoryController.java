package com.sky.controller.user;

import com.sky.entity.Category;
import com.sky.result.Result;
import com.sky.service.CategoryService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 用户端分类管理控制器
 * 提供用户端分类查询接口，用于小程序展示分类列表
 * 
 * @author sky
 * @since 2024-01-01
 */
@RestController("userCategoryController")
@RequestMapping("/user/category")
@Api(tags = "C端-分类管理接口")
@Slf4j
public class CategoryController {

    @Autowired
    private CategoryService categoryService;

    /**
     * 查询分类列表
     * 根据分类类型查询分类列表，只返回启用状态的分类
     * 按排序字段升序排列
     *
     * @param type 分类类型，1-菜品分类，2-套餐分类
     * @return Result<List<Category>> 分类列表，只包含启用状态的分类
     */
    @GetMapping("/list")
    @ApiOperation("查询分类")
    public Result<List<Category>> list(Integer type) {
        List<Category> list = categoryService.list(type);
        return Result.success(list);
    }
}















































