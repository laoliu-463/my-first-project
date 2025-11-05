package com.sky.mapper;

import com.github.pagehelper.Page;
import com.sky.dto.GoodsSalesDTO;
import com.sky.dto.OrdersPageQueryDTO;
import com.sky.entity.Orders;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 订单数据访问层接口
 * 提供订单相关的数据库操作方法，包括查询、新增、修改、分页查询、统计等
 * 
 * @author sky
 * @since 2024-01-01
 */
@Mapper
public interface OrderMapper {

    /**
     * 插入订单数据
     * 插入新的订单记录
     *
     * @param orders 订单信息，包含订单号、用户ID、地址ID、金额等
     */
    void insert(Orders orders);

    /**
     * 根据订单号和用户ID查询订单
     * 用于支付时验证订单是否存在且属于当前用户
     *
     * @param orderNumber 订单号
     * @param userId 用户ID
     * @return Orders 订单信息，如果不存在返回null
     */
    @Select("select * from orders where number = #{orderNumber} and user_id= #{userId}")
    Orders getByNumberAndUserId(String orderNumber, Long userId);

    /**
     * 修改订单信息
     * 更新订单的基本信息，用于订单状态变更等操作
     *
     * @param orders 订单信息，必须包含订单ID
     */
    void update(Orders orders);

    /**
     * 分页条件查询并按下单时间排序
     * 支持多条件组合查询订单，使用PageHelper进行分页
     *
     * @param ordersPageQueryDTO 分页查询参数，包含页码、每页记录数、订单号、手机号、状态、时间范围等
     * @return Page<Orders> 分页结果，包含总记录数和订单列表
     */
    Page<Orders> pageQuery(OrdersPageQueryDTO ordersPageQueryDTO);
    
    /**
     * 根据ID查询订单
     * 查询指定订单的详细信息
     *
     * @param id 订单ID
     * @return Orders 订单信息，如果不存在返回null
     */
    @Select("select * from orders where id=#{id}")
    Orders getById(Long id);

    /**
     * 根据状态统计订单数量
     * 统计指定状态的订单数量，用于数据统计和展示
     *
     * @param status 订单状态，1-待付款 2-待接单 3-已接单 4-派送中 5-已完成 6-已取消
     * @return Integer 订单数量
     */
    @Select("select count(id) from orders where status = #{status}")
    Integer countStatus(Integer status);

    /**
     * 根据订单状态和下单时间查询订单
     * 查询指定状态且下单时间早于指定时间的订单，用于超时订单处理等场景
     *
     * @param status 订单状态
     * @param orderTime 下单时间（截止时间）
     * @return List<Orders> 订单列表
     */
    @Select("select * from orders where status = #{status} and order_time < #{orderTime}")
    List<Orders> getByStatusAndOrderTimeLT(Integer status, LocalDateTime orderTime);

    /**
     * 根据动态条件统计营业额数据
     * 根据订单状态、时间范围等条件统计订单总金额，用于报表统计
     *
     * @param map 查询条件，包含status（订单状态）、begin（开始时间）、end（结束时间）等
     * @return Double 订单总金额
     */
    Double sumByMap(Map<String, Object> map);

    /**
     * 根据动态条件统计订单数量
     * 根据订单状态、时间范围等条件统计订单数量，用于报表统计
     *
     * @param map 查询条件，包含status（订单状态）、begin（开始时间）、end（结束时间）等
     * @return Integer 订单数量
     */
    Integer countByMap(Map<String, Object> map);

    /**
     * 统计指定时间区间内的销量排名前10
     * 查询指定时间段内销量排名前10的菜品或套餐，用于报表统计
     *
     * @param begin 开始时间
     * @param end 结束时间
     * @return List<GoodsSalesDTO> 销量排名数据，包含商品名称和销量
     */
    List<GoodsSalesDTO> getSalesTop10(LocalDateTime begin, LocalDateTime end);
}