package com.sky.service.impl;

import com.sky.context.BaseContext;
import com.sky.dto.ShoppingCartDTO;
import com.sky.entity.Dish;
import com.sky.entity.Setmeal;
import com.sky.entity.ShoppingCart;
import com.sky.exception.BaseException;
import com.sky.mapper.DishMapper;
import com.sky.mapper.SetmealMapper;
import com.sky.mapper.ShoppingCartMapper;
import com.sky.service.ShoppingCartService;
import com.sky.vo.ShoppingCartStatisticsVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 购物车服务实现类
 * 提供购物车相关的业务逻辑处理，包括添加、查询、删除、清空、统计等功能
 * 
 * @author sky
 * @since 2024-01-01
 */
@Service
@Slf4j
public class ShoppingCartServiceImpl implements ShoppingCartService {

    @Autowired
    private ShoppingCartMapper shoppingCartMapper;
    @Autowired
    private DishMapper dishMapper;
    @Autowired
    private SetmealMapper setmealMapper;

    /**
     * 添加购物车
     * 将菜品或套餐添加到购物车，如果已存在则增加数量
     * 自动填充商品名称、图片、价格等信息
     *
     * @param shoppingCartDTO 购物车信息，包含菜品ID或套餐ID、数量、口味等
     * @throws BaseException 菜品ID和套餐ID同时为空，或菜品/套餐不存在
     */
    public void addShoppingCart(ShoppingCartDTO shoppingCartDTO) {
        // 数据校验
        if (shoppingCartDTO.getDishId() == null && shoppingCartDTO.getSetmealId() == null) {
            throw new BaseException("菜品ID和套餐ID不能同时为空");
        }
        
        ShoppingCart shoppingCart = new ShoppingCart();
        BeanUtils.copyProperties(shoppingCartDTO, shoppingCart);
        Long userId = BaseContext.getCurrentId();
        shoppingCart.setUserId(userId);
        
        //查询当前商品是否在购物车中
        List<ShoppingCart> shoppingCartList = shoppingCartMapper.list(shoppingCart);
        
        if (shoppingCartList != null && shoppingCartList.size() == 1) {
            //如果已经存在，就更新数量
            shoppingCart = shoppingCartList.get(0);
            shoppingCart.setNumber(shoppingCart.getNumber() + 1);
            shoppingCartMapper.updateNumberById(shoppingCart.getId(), shoppingCart.getNumber());
        } else {
            //如果不存在，插入数据
            Long dishId = shoppingCartDTO.getDishId();
            Long setmealId = shoppingCartDTO.getSetmealId();
            
            if (dishId != null) {
                //添加的是菜品
                Dish dish = dishMapper.getById(dishId);
                if (dish == null) {
                    throw new BaseException("菜品不存在");
                }
                shoppingCart.setName(dish.getName());
                shoppingCart.setImage(dish.getImage());
                shoppingCart.setAmount(dish.getPrice());
            } else {
                //添加的是套餐
                Setmeal setmeal = setmealMapper.getById(setmealId);
                if (setmeal == null) {
                    throw new BaseException("套餐不存在");
                }
                shoppingCart.setName(setmeal.getName());
                shoppingCart.setImage(setmeal.getImage());
                shoppingCart.setAmount(setmeal.getPrice());
            }
            
            shoppingCart.setNumber(1);
            shoppingCart.setCreateTime(LocalDateTime.now());
            shoppingCartMapper.insert(shoppingCart);
        }
        
        log.info("添加购物车成功：userId={}, itemName={}", userId, shoppingCart.getName());
    }

    /**
     * 查看购物车
     * 查询当前登录用户的所有购物车商品
     *
     * @return List<ShoppingCart> 购物车商品列表
     */
    public List<ShoppingCart> showShoppingCart() {
        Long userId = BaseContext.getCurrentId();
        ShoppingCart shoppingCart = ShoppingCart.builder().userId(userId).build();
        List<ShoppingCart> list = shoppingCartMapper.list(shoppingCart);
        
        log.info("查看购物车：userId={}, 商品数量={}", userId, list.size());
        return list;
    }

    /**
     * 清空购物车
     * 删除当前登录用户的所有购物车商品
     */
    public void cleanShoppingCart() {
        Long userId = BaseContext.getCurrentId();
        shoppingCartMapper.deleteByUserId(userId);
        
        log.info("清空购物车成功：userId={}", userId);
    }

    /**
     * 删除购物车中一个商品
     * 减少购物车中指定商品的数量，如果数量为1则删除该商品
     *
     * @param shoppingCartDTO 购物车信息，包含菜品ID或套餐ID、口味等
     */
    public void subShoppingCart(ShoppingCartDTO shoppingCartDTO) {
        ShoppingCart shoppingCart = new ShoppingCart();
        BeanUtils.copyProperties(shoppingCartDTO, shoppingCart);
        shoppingCart.setUserId(BaseContext.getCurrentId());
        
        List<ShoppingCart> shoppingCartList = shoppingCartMapper.list(shoppingCart);
        
        if (shoppingCartList != null && shoppingCartList.size() == 1) {
            shoppingCart = shoppingCartList.get(0);
            
            if (shoppingCart.getNumber() > 1) {
                //数量大于1，减少数量
                shoppingCart.setNumber(shoppingCart.getNumber() - 1);
                shoppingCartMapper.updateNumberById(shoppingCart.getId(), shoppingCart.getNumber());
            } else {
                //数量等于1，删除该条记录
                shoppingCartMapper.deleteById(shoppingCart.getId());
            }
            
            log.info("删除购物车商品：id={}", shoppingCart.getId());
        }
    }
    
    /**
     * 获取购物车统计信息
     * 统计购物车中商品的数量、种类、总金额等信息
     *
     * @return ShoppingCartStatisticsVO 购物车统计信息，包含商品总数量、商品种类数量、总金额
     */
    public ShoppingCartStatisticsVO getStatistics() {
        Long userId = BaseContext.getCurrentId();
        
        // 获取购物车列表
        ShoppingCart shoppingCart = ShoppingCart.builder().userId(userId).build();
        List<ShoppingCart> list = shoppingCartMapper.list(shoppingCart);
        
        // 计算统计信息
        Integer totalCount = 0;  // 商品总数量
        Integer itemCount = list.size();  // 商品种类数量
        BigDecimal totalAmount = BigDecimal.ZERO;  // 总金额
        
        for (ShoppingCart cart : list) {
            totalCount += cart.getNumber();
            totalAmount = totalAmount.add(cart.getAmount().multiply(new BigDecimal(cart.getNumber())));
        }
        
        return ShoppingCartStatisticsVO.builder()
                .totalCount(totalCount)
                .itemCount(itemCount)
                .totalAmount(totalAmount)
                .build();
    }
}