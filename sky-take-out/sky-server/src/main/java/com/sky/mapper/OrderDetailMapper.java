package com.sky.mapper;

import com.sky.entity.OrderDetail;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 订单明细数据访问层接口
 * 提供订单明细相关的数据库操作方法，包括查询、批量插入等
 * 
 * @author sky
 * @since 2024-01-01
 */
@Mapper
public interface OrderDetailMapper {

    /**
     * 批量插入订单明细数据
     * 批量插入订单明细记录，用于下单时保存订单中的菜品或套餐信息
     *
     * @param orderDetailList 订单明细列表，包含订单ID、菜品ID或套餐ID、数量、金额等
     */
    void insertBatch(List<OrderDetail> orderDetailList);

    /**
     * 根据订单ID查询订单明细
     * 查询指定订单中包含的所有菜品或套餐明细
     *
     * @param orderId 订单ID
     * @return List<OrderDetail> 订单明细列表，包含菜品或套餐信息、数量、金额等
     */
    @Select("select * from order_detail where order_id = #{orderId}")
    List<OrderDetail> getByOrderId(Long orderId);
}

