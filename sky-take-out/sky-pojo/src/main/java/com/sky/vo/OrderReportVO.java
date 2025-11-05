package com.sky.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 订单报表视图对象
 * 用于返回订单报表数据，包含日期列表、订单数列表、有效订单数列表和汇总信息
 * 数据格式为逗号分隔的字符串，便于前端图表展示
 * 
 * @author sky
 * @since 2024-01-01
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderReportVO implements Serializable {

    /**
     * 日期列表，以逗号分隔，例如：2022-10-01,2022-10-02,2022-10-03
     */
    private String dateList;

    /**
     * 每日订单数列表，以逗号分隔，例如：260,210,215
     */
    private String orderCountList;

    /**
     * 每日有效订单数列表，以逗号分隔，例如：20,21,10
     */
    private String validOrderCountList;

    /**
     * 订单总数（汇总）
     */
    private Integer totalOrderCount;

    /**
     * 有效订单数（汇总）
     */
    private Integer validOrderCount;

    /**
     * 订单完成率（百分比，0-100）
     */
    private Double orderCompletionRate;

}
