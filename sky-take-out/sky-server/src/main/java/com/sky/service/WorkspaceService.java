package com.sky.service;

import com.sky.vo.BusinessDataVO;
import com.sky.vo.DishOverViewVO;
import com.sky.vo.OrderOverViewVO;
import com.sky.vo.SetmealOverViewVO;
import java.time.LocalDateTime;

/**
 * 工作台服务接口
 * 提供工作台数据统计相关的业务逻辑方法，包括营业数据、订单概览、菜品概览、套餐概览等
 * 
 * @author sky
 * @since 2024-01-01
 */
public interface WorkspaceService {

    /**
     * 根据时间段统计营业数据
     * 统计指定时间段内的营业数据汇总
     * 
     * @param begin 开始时间
     * @param end 结束时间
     * @return BusinessDataVO 营业数据视图对象，包含营业额、有效订单数、订单完成率、平均客单价、新增用户数等
     */
    BusinessDataVO getBusinessData(LocalDateTime begin, LocalDateTime end);

    /**
     * 查询订单管理数据
     * 查询订单概览数据，包括待接单、待派送、已完成、已取消、全部订单的数量
     * 
     * @return OrderOverViewVO 订单概览视图对象，包含不同状态的订单数量
     */
    OrderOverViewVO getOrderOverView();

    /**
     * 查询菜品总览
     * 查询菜品概览数据，包括已启售和已停售的菜品数量
     * 
     * @return DishOverViewVO 菜品总览视图对象，包含已启售和已停售的菜品数量
     */
    DishOverViewVO getDishOverView();

    /**
     * 查询套餐总览
     * 查询套餐概览数据，包括已启售和已停售的套餐数量
     * 
     * @return SetmealOverViewVO 套餐总览视图对象，包含已启售和已停售的套餐数量
     */
    SetmealOverViewVO getSetmealOverView();

}
