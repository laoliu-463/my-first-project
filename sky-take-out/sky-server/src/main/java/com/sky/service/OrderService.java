package com.sky.service;

import com.sky.dto.*;
import com.sky.result.PageResult;
import com.sky.vo.OrderPaymentVO;
import com.sky.vo.OrderStatisticsVO;
import com.sky.vo.OrderSubmitVO;
import com.sky.vo.OrderVO;

import java.util.Map;

/**
 * 订单服务接口
 * 提供订单相关的业务逻辑方法，包括下单、支付、查询、取消、管理端操作等
 * 
 * @author sky
 * @since 2024-01-01
 */
public interface OrderService {

    /**
     * 用户下单
     * 处理用户下单请求，创建订单并清空购物车
     * 
     * @param ordersSubmitDTO 订单提交数据传输对象，包含收货地址、订单备注、支付方式等
     * @return OrderSubmitVO 订单提交视图对象，包含订单号、订单金额、下单时间等
     */
    OrderSubmitVO submitOrder(OrdersSubmitDTO ordersSubmitDTO);

    /**
     * 订单支付
     * 调用微信支付接口，生成支付所需的参数
     * 
     * @param ordersPaymentDTO 订单支付数据传输对象，包含订单号和支付方式
     * @return OrderPaymentVO 订单支付视图对象，包含微信支付所需的参数
     * @throws Exception 支付接口调用失败时抛出异常
     */
    OrderPaymentVO payment(OrdersPaymentDTO ordersPaymentDTO) throws Exception;

    /**
     * 查询订单详情
     * 查询指定订单的详细信息，包括订单基本信息和订单明细
     * 
     * @param id 订单ID
     * @return OrderVO 订单视图对象，包含订单基本信息和订单明细列表
     */
    OrderVO orderDetail(Long id);

    /**
     * 用户取消订单
     * 用户主动取消订单，如果已支付则进行退款
     * 
     * @param id 订单ID
     * @throws Exception 退款失败时抛出异常
     */
    void userCancelById(Long id) throws Exception;

    /**
     * 再来一单
     * 将指定订单中的菜品重新加入购物车
     * 
     * @param id 订单ID
     */
    void repetition(Long id);

    /**
     * 历史订单查询
     * 查询当前用户的历史订单列表，支持按状态筛选
     * 
     * @param page 页码，从1开始
     * @param pageSize 每页显示记录数
     * @param status 订单状态（可选），1-待付款，2-待接单，3-已接单，4-派送中，5-已完成，6-已取消
     * @return PageResult 分页结果，包含总记录数和订单列表
     */
    PageResult pageQuery4User(int page, int pageSize, Integer status);

    /**
     * 微信支付
     * 调用微信支付接口完成支付
     * 
     * @param orderNumber 订单号
     * @throws Exception 支付失败时抛出异常
     */
    void pay(String orderNumber) throws Exception;

    /**
     * 支付成功回调
     * 处理微信支付成功后的回调通知，更新订单状态
     * 
     * @param map 微信支付回调参数Map
     * @throws Exception 处理失败时抛出异常
     */
    void payNotify(Map<String, String> map) throws Exception;
    
    /**
     * 订单搜索（管理端）
     * 管理端根据条件搜索订单，支持多条件组合查询
     * 
     * @param page 页码，从1开始
     * @param pageSize 每页显示记录数
     * @param number 订单号（可选，支持模糊查询）
     * @param phone 手机号（可选，支持模糊查询）
     * @param status 订单状态（可选）
     * @param beginTime 开始时间（可选，字符串格式）
     * @param endTime 结束时间（可选，字符串格式）
     * @return PageResult 分页结果，包含总记录数和订单列表
     */
    PageResult pageQuery(int page, int pageSize, String number, String phone, Integer status, String beginTime, String endTime);

    /**
     * 各个状态的订单数量统计
     * 统计不同状态的订单数量，用于管理端数据展示
     * 
     * @return OrderStatisticsVO 订单统计视图对象，包含待接单、待派送、派送中等状态的订单数量
     */
    OrderStatisticsVO statistics();

    /**
     * 接单
     * 商家确认接单，更新订单状态为已接单
     * 
     * @param ordersConfirmDTO 订单确认数据传输对象，包含订单ID和状态
     */
    void confirm(OrdersConfirmDTO ordersConfirmDTO);

    /**
     * 拒单
     * 商家拒绝接单，更新订单状态为已取消，如果已支付则进行退款
     * 
     * @param ordersRejectionDTO 订单拒单数据传输对象，包含订单ID和拒绝原因
     * @throws Exception 退款失败时抛出异常
     */
    void rejection(OrdersRejectionDTO ordersRejectionDTO) throws Exception;

    /**
     * 管理端取消订单
     * 管理端取消订单，如果已支付则进行退款
     * 
     * @param ordersCancelDTO 订单取消数据传输对象，包含订单ID和取消原因
     * @throws Exception 退款失败时抛出异常
     */
    void adminCancel(OrdersCancelDTO ordersCancelDTO) throws Exception;

    /**
     * 派送订单
     * 更新订单状态为派送中
     * 
     * @param id 订单ID
     */
    void delivery(Long id);

    /**
     * 完成订单
     * 更新订单状态为已完成
     * 
     * @param id 订单ID
     */
    void complete(Long id);
    
    /**
     * 用户催单
     * 处理用户催单请求，发送催单通知给商家
     * 
     * @param id 订单ID
     * @throws OrderReminderException 如果订单状态不允许催单，则抛出异常
     */
    void reminder(Long id);
}