package com.sky.mapper;

import com.sky.entity.ShoppingCart;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 购物车数据访问层接口
 * 提供购物车相关的数据库操作方法，包括查询、新增、修改、删除等
 * 
 * @author sky
 * @since 2024-01-01
 */
@Mapper
public interface ShoppingCartMapper {

    /**
     * 条件查询购物车商品列表
     * 根据条件查询购物车商品，支持按用户ID、菜品ID、套餐ID、口味等条件查询
     *
     * @param shoppingCart 查询条件，包含用户ID、菜品ID、套餐ID、口味等
     * @return List<ShoppingCart> 购物车商品列表
     */
    List<ShoppingCart> list(ShoppingCart shoppingCart);

    /**
     * 根据ID删除购物车商品
     * 删除指定的购物车商品记录
     *
     * @param id 购物车商品ID
     */
    @Delete("delete from shopping_cart where id = #{id}")
    void deleteById(Long id);

    /**
     * 根据用户ID删除购物车商品
     * 清空指定用户的所有购物车商品，用于下单后清空购物车
     *
     * @param userId 用户ID
     */
    @Delete("delete from shopping_cart where user_id = #{userId}")
    void deleteByUserId(Long userId);

    /**
     * 插入购物车数据
     * 插入新的购物车商品记录
     *
     * @param shoppingCart 购物车商品信息，包含用户ID、菜品ID或套餐ID、数量、金额等
     */
    @Insert("insert into shopping_cart (name, user_id, dish_id, setmeal_id, dish_flavor, number, amount, image, create_time) " +
            " values (#{name}, #{userId}, #{dishId}, #{setmealId}, #{dishFlavor}, #{number}, #{amount}, #{image}, #{createTime})")
    void insert(ShoppingCart shoppingCart);

    /**
     * 根据ID修改商品数量
     * 更新购物车中指定商品的数量
     *
     * @param id 购物车商品ID
     * @param number 商品数量
     */
    @Update("update shopping_cart set number = #{number} where id = #{id}")
    void updateNumberById(Long id, Integer number);
    
    /**
     * 统计购物车商品总数量
     * 统计指定用户购物车中所有商品的总数量（不是商品种类数）
     *
     * @param userId 用户ID
     * @return Integer 商品总数量，如果购物车为空返回0
     */
    @Select("select COALESCE(sum(number), 0) from shopping_cart where user_id = #{userId}")
    Integer getTotalCount(Long userId);
    
    /**
     * 根据ID查询购物车商品
     * 查询指定购物车商品的详细信息
     *
     * @param id 购物车商品ID
     * @return ShoppingCart 购物车商品信息，如果不存在返回null
     */
    @Select("select * from shopping_cart where id = #{id}")
    ShoppingCart getById(Long id);
}

























