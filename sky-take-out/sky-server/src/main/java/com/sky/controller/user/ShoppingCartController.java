package com.sky.controller.user;

import com.sky.dto.ShoppingCartDTO;
import com.sky.entity.ShoppingCart;
import com.sky.result.Result;
import com.sky.service.ShoppingCartService;
import com.sky.vo.ShoppingCartStatisticsVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 用户端购物车管理控制器
 * 提供购物车相关的管理接口，包括添加、查询、删除、清空、统计等功能
 * 
 * @author sky
 * @since 2024-01-01
 */
@RestController("userShoppingCartController")
@RequestMapping("/user/shoppingCart")
@Api(tags = "C端购物车相关接口")
@Slf4j
public class ShoppingCartController {

    @Autowired
    private ShoppingCartService shoppingCartService;

    /**
     * 添加购物车
     * 将菜品或套餐添加到购物车，如果已存在则增加数量
     *
     * @param shoppingCartDTO 购物车信息，包含菜品ID或套餐ID、数量、口味等
     * @return Result<String> 添加成功
     */
    @PostMapping("/add")
    @ApiOperation("添加购物车")
    public Result<String> add(@RequestBody ShoppingCartDTO shoppingCartDTO) {
        log.info("添加购物车，商品信息为：{}", shoppingCartDTO);
        shoppingCartService.addShoppingCart(shoppingCartDTO);
        return Result.success();
    }

    /**
     * 查看购物车
     * 查询当前登录用户的所有购物车商品
     *
     * @return Result<List<ShoppingCart>> 购物车商品列表
     */
    @GetMapping("/list")
    @ApiOperation("查看购物车")
    public Result<List<ShoppingCart>> list() {
        List<ShoppingCart> list = shoppingCartService.showShoppingCart();
        return Result.success(list);
    }

    /**
     * 清空购物车
     * 删除当前登录用户的所有购物车商品
     *
     * @return Result<String> 清空成功
     */
    @DeleteMapping("/clean")
    @ApiOperation("清空购物车")
    public Result<String> clean() {
        shoppingCartService.cleanShoppingCart();
        return Result.success();
    }

    /**
     * 删除购物车中一个商品
     * 减少购物车中指定商品的数量，如果数量为1则删除该商品
     *
     * @param shoppingCartDTO 购物车信息，包含菜品ID或套餐ID、口味等
     * @return Result<String> 删除成功
     */
    @PostMapping("/sub")
    @ApiOperation("删除购物车中一个商品")
    public Result<String> sub(@RequestBody ShoppingCartDTO shoppingCartDTO) {
        log.info("删除购物车中一个商品，商品：{}", shoppingCartDTO);
        shoppingCartService.subShoppingCart(shoppingCartDTO);
        return Result.success();
    }
    
    /**
     * 获取购物车统计信息
     * 统计购物车中商品的数量、总金额等信息
     *
     * @return Result<ShoppingCartStatisticsVO> 购物车统计信息
     */
    @GetMapping("/statistics")
    @ApiOperation("获取购物车统计信息")
    public Result<ShoppingCartStatisticsVO> statistics() {
        ShoppingCartStatisticsVO statistics = shoppingCartService.getStatistics();
        return Result.success(statistics);
    }
}
