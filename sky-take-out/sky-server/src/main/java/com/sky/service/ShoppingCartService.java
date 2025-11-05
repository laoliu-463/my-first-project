package com.sky.service;

import com.sky.dto.ShoppingCartDTO;
import com.sky.entity.ShoppingCart;
import com.sky.vo.ShoppingCartStatisticsVO;

import java.util.List;

/**
 * 购物车服务接口
 * 提供购物车相关的业务逻辑方法，包括添加、查询、删除、统计等
 * 
 * @author sky
 * @since 2024-01-01
 */
public interface ShoppingCartService {

    /**
     * 添加购物车
     * 向购物车中添加商品，如果已存在相同商品则增加数量
     * 
     * @param shoppingCartDTO 购物车数据传输对象，包含菜品ID或套餐ID、口味等
     */
    void addShoppingCart(ShoppingCartDTO shoppingCartDTO);

    /**
     * 查看购物车
     * 查询当前用户的购物车列表
     * 
     * @return List<ShoppingCart> 购物车商品列表
     */
    List<ShoppingCart> showShoppingCart();

    /**
     * 清空购物车
     * 清空当前用户的所有购物车商品
     */
    void cleanShoppingCart();

    /**
     * 删除购物车中一个商品
     * 减少购物车中指定商品的数量，如果数量为0则删除该商品
     * 
     * @param shoppingCartDTO 购物车数据传输对象，包含菜品ID或套餐ID、口味等
     */
    void subShoppingCart(ShoppingCartDTO shoppingCartDTO);
    
    /**
     * 获取购物车统计信息
     * 统计当前用户购物车中的商品总数量和总金额
     * 
     * @return ShoppingCartStatisticsVO 购物车统计视图对象，包含总数量、总金额、商品种类数等
     */
    ShoppingCartStatisticsVO getStatistics();
}



