package com.sky.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 用户统计视图对象
 * 用于返回用户统计数据，包含总用户数、新增用户数、活跃用户数等
 * 
 * @author sky
 * @since 2024-01-01
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserStatisticsVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 总用户数
     */
    private Integer totalUsers;

    /**
     * 新增用户数
     */
    private Integer newUsers;

    /**
     * 活跃用户数（最近30天有订单的用户）
     */
    private Integer activeUsers;

    /**
     * 用户增长率（百分比，0-100）
     */
    private Double growthRate;

    /**
     * 统计日期
     */
    private String date;
}

