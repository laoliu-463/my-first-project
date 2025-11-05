package com.sky.controller.admin;

import com.sky.dto.OrdersCancelDTO;
import com.sky.dto.OrdersConfirmDTO;
import com.sky.dto.OrdersRejectionDTO;
import com.sky.result.PageResult;
import com.sky.result.Result;
import com.sky.service.OrderService;
import com.sky.service.WebSocketService;
import com.sky.vo.OrderStatisticsVO;
import com.sky.vo.OrderVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 管理端订单管理控制器
 * 提供订单相关的管理接口，包括订单查询、统计、接单、拒单、取消、派送、完成等功能
 * 
 * @author sky
 * @since 2024-01-01
 */
@RestController("adminOrderController")
@RequestMapping("/admin/order")
@Api(tags = "管理端-订单管理接口")
@Slf4j
public class OrderController {

    @Autowired
    private OrderService orderService;
    
    @Autowired
    private WebSocketService webSocketService;

    /**
     * 订单搜索
     * 支持多条件组合查询订单，包括订单号、手机号、状态、时间范围等
     *
     * @param page 页码
     * @param pageSize 每页记录数
     * @param number 订单号（可选，模糊查询）
     * @param phone 手机号（可选，模糊查询）
     * @param status 订单状态（可选，1-待付款 2-待接单 3-已接单 4-派送中 5-已完成 6-已取消）
     * @param beginTime 开始时间（可选，格式：yyyy-MM-dd HH:mm:ss）
     * @param endTime 结束时间（可选，格式：yyyy-MM-dd HH:mm:ss）
     * @return Result<PageResult> 分页结果，包含总记录数和订单列表
     */
    @GetMapping("/conditionSearch")
    @ApiOperation("订单搜索")
    public Result<PageResult> conditionSearch(int page, int pageSize, String number, String phone, Integer status, String beginTime, String endTime) {
        PageResult pageResult = orderService.pageQuery(page, pageSize, number, phone, status, beginTime, endTime);
        return Result.success(pageResult);
    }

    /**
     * 各个状态的订单数量统计
     * 统计各个订单状态的数量，用于数据展示
     *
     * @return Result<OrderStatisticsVO> 订单统计信息，包含各状态的订单数量
     */
    @GetMapping("/statistics")
    @ApiOperation("各个状态的订单数量统计")
    public Result<OrderStatisticsVO> statistics() {
        OrderStatisticsVO orderStatisticsVO = orderService.statistics();
        return Result.success(orderStatisticsVO);
    }

    /**
     * 订单详情
     * 查询指定订单的详细信息，包括订单基本信息和订单明细列表
     *
     * @param id 订单ID
     * @return Result<OrderVO> 订单详细信息，包含订单和订单明细列表
     */
    @GetMapping("/details/{id}")
    @ApiOperation("订单详情")
    public Result<OrderVO> details(@PathVariable("id") Long id) {
        OrderVO orderVO = orderService.orderDetail(id);
        return Result.success(orderVO);
    }

    /**
     * 接单
     * 商家接单，将订单状态从待接单改为已接单
     *
     * @param ordersConfirmDTO 接单请求参数，包含订单ID
     * @return Result<String> 接单成功
     */
    @PutMapping("/confirm")
    @ApiOperation("接单")
    public Result<String> confirm(@RequestBody OrdersConfirmDTO ordersConfirmDTO) {
        orderService.confirm(ordersConfirmDTO);
        return Result.success();
    }

    /**
     * 拒单
     * 商家拒单，将订单状态改为已取消，并发送拒单消息给用户
     *
     * @param ordersRejectionDTO 拒单请求参数，包含订单ID和拒单原因
     * @return Result<String> 拒单成功
     * @throws Exception 拒单失败
     */
    @PutMapping("/rejection")
    @ApiOperation("拒单")
    public Result<String> rejection(@RequestBody OrdersRejectionDTO ordersRejectionDTO) throws Exception {
        orderService.rejection(ordersRejectionDTO);
        return Result.success();
    }

    /**
     * 取消订单
     * 商家取消订单，将订单状态改为已取消，并退款给用户
     *
     * @param ordersCancelDTO 取消订单请求参数，包含订单ID和取消原因
     * @return Result<String> 取消成功
     * @throws Exception 取消失败
     */
    @PutMapping("/cancel")
    @ApiOperation("取消订单")
    public Result<String> cancel(@RequestBody OrdersCancelDTO ordersCancelDTO) throws Exception {
        orderService.adminCancel(ordersCancelDTO);
        return Result.success();
    }

    /**
     * 派送订单
     * 商家派送订单，将订单状态从已接单改为派送中
     *
     * @param id 订单ID
     * @return Result<String> 派送成功
     */
    @PutMapping("/delivery/{id}")
    @ApiOperation("派送订单")
    public Result<String> delivery(@PathVariable("id") Long id) {
        orderService.delivery(id);
        return Result.success();
    }

    /**
     * 完成订单
     * 商家完成订单，将订单状态从派送中改为已完成
     *
     * @param id 订单ID
     * @return Result<String> 完成成功
     */
    @PutMapping("/complete/{id}")
    @ApiOperation("完成订单")
    public Result<String> complete(@PathVariable("id") Long id) {
        orderService.complete(id);
        return Result.success();
    }
}