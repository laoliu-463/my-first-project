package com.sky.mapper;

import com.sky.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * 用户数据访问层接口
 * 提供用户相关的数据库操作方法，包括查询、新增、统计等
 * 
 * @author sky
 * @since 2024-01-01
 */
@Mapper
public interface UserMapper {

    /**
     * 根据openid查询用户
     * 通过微信openid查询用户信息，用于微信登录
     *
     * @param openid 微信用户唯一标识
     * @return User 用户信息，如果不存在返回null
     */
    @Select("select * from user where openid = #{openid}")
    User getByOpenid(String openid);

    /**
     * 插入用户数据
     * 插入新的用户记录，用于微信用户注册
     *
     * @param user 用户信息，包含openid、创建时间等
     */
    void insert(User user);

    /**
     * 根据ID查询用户
     * 查询指定用户的详细信息
     *
     * @param id 用户ID
     * @return User 用户信息，如果不存在返回null
     */
    @Select("select * from user where id = #{id}")
    User getById(Long id);
    
    /**
     * 根据注册日期统计用户数量
     * 统计指定日期注册的用户数量，用于用户统计报表
     *
     * @param date 日期
     * @return Integer 用户数量
     */
    @Select("select count(id) from user where date(create_time) = #{date}")
    Integer countByJoinDate(LocalDate date);
    
    /**
     * 统计指定日期之前注册的用户数量
     * 统计在指定日期之前注册的用户总数，用于用户统计报表
     *
     * @param date 日期（截止日期）
     * @return Integer 用户数量
     */
    @Select("select count(id) from user where date(create_time) < #{date}")
    Integer countByJoinDateBefore(LocalDate date);
    
    /**
     * 根据日期范围统计用户数量
     * 统计指定日期范围内注册的用户数量，用于用户统计报表
     *
     * @param beginDate 开始日期
     * @param endDate 结束日期
     * @return Integer 用户数量
     */
    @Select("select count(id) from user where date(create_time) >= #{beginDate} and date(create_time) <= #{endDate}")
    Integer countByJoinDateBetween(LocalDate beginDate, LocalDate endDate);
    
    /**
     * 根据条件统计用户数量
     * 根据时间范围等条件统计用户数量，用于数据统计
     *
     * @param map 查询条件，包含begin（开始时间）、end（结束时间）等
     * @return Integer 用户数量
     */
    Integer countByMap(Map<String, Object> map);
    
    /**
     * 统计总用户数
     * 统计系统中的所有用户总数
     *
     * @return Integer 用户总数
     */
    @Select("select count(id) from user")
    Integer countTotal();
    
    /**
     * 统计活跃用户数（最近30天有订单的用户）
     * 统计指定时间范围内有订单的用户数量，用于数据统计
     *
     * @param beginTime 开始时间
     * @param endTime 结束时间
     * @return Integer 活跃用户数
     */
    @Select("select count(distinct user_id) from orders where order_time >= #{beginTime} and order_time <= #{endTime}")
    Integer countActiveUsers(LocalDateTime beginTime, LocalDateTime endTime);
}