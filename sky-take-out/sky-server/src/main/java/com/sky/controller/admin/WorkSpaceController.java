package com.sky.controller.admin;

import com.sky.result.Result;
import com.sky.service.WorkspaceService;
import com.sky.vo.BusinessDataVO;
import com.sky.vo.DishOverViewVO;
import com.sky.vo.OrderOverViewVO;
import com.sky.vo.SetmealOverViewVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * 工作台管理控制器
 * 提供工作台相关的数据查询接口，包括今日数据、订单管理数据、菜品总览、套餐总览等
 * 用于管理端首页数据展示
 * 
 * @author sky
 * @since 2024-01-01
 */
@RestController
@RequestMapping("/admin/workspace")
@Slf4j
@Api(tags = "工作台相关接口")
public class WorkSpaceController {

    @Autowired
    private WorkspaceService workspaceService;

    /**
     * 工作台今日数据查询
     * 查询当天（从00:00:00到23:59:59）的营业数据，包括营业额、订单数、新增用户数等
     *
     * @return Result<BusinessDataVO> 今日营业数据，包含营业额、订单数、新增用户数、完成订单数等
     */
    @GetMapping("/businessData")
    @ApiOperation("工作台今日数据查询")
    public Result<BusinessDataVO> businessData(){
        //获得当天的开始时间
        LocalDateTime begin = LocalDateTime.now().with(LocalTime.MIN);
        //获得当天的结束时间
        LocalDateTime end = LocalDateTime.now().with(LocalTime.MAX);

        BusinessDataVO businessDataVO = workspaceService.getBusinessData(begin, end);
        return Result.success(businessDataVO);
    }

    /**
     * 查询订单管理数据
     * 查询订单管理相关的统计数据，包括各状态的订单数量
     *
     * @return Result<OrderOverViewVO> 订单管理数据，包含待接单、待派送、派送中、已完成、已取消的订单数量
     */
    @GetMapping("/overviewOrders")
    @ApiOperation("查询订单管理数据")
    public Result<OrderOverViewVO> orderOverView(){
        return Result.success(workspaceService.getOrderOverView());
    }

    /**
     * 查询菜品总览
     * 查询菜品相关的统计数据，包括菜品总数、起售数量、停售数量
     *
     * @return Result<DishOverViewVO> 菜品总览数据，包含菜品总数、起售数量、停售数量
     */
    @GetMapping("/overviewDishes")
    @ApiOperation("查询菜品总览")
    public Result<DishOverViewVO> dishOverView(){
        return Result.success(workspaceService.getDishOverView());
    }

    /**
     * 查询套餐总览
     * 查询套餐相关的统计数据，包括套餐总数、起售数量、停售数量
     *
     * @return Result<SetmealOverViewVO> 套餐总览数据，包含套餐总数、起售数量、停售数量
     */
    @GetMapping("/overviewSetmeals")
    @ApiOperation("查询套餐总览")
    public Result<SetmealOverViewVO> setmealOverView(){
        return Result.success(workspaceService.getSetmealOverView());
    }
}
