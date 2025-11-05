package com.sky.service;

import com.sky.vo.BusinessDataVO;
import com.sky.vo.OrderReportVO;
import com.sky.vo.SalesTop10ReportVO;
import com.sky.vo.TurnoverReportVO;
import com.sky.vo.UserReportVO;

import java.time.LocalDate;

/**
 * 报表服务接口
 * 提供数据报表相关的业务逻辑方法，包括营业额统计、用户统计、订单统计、销量排名等
 * 
 * @author sky
 * @since 2024-01-01
 */
public interface ReportService {

    /**
     * 营业额统计
     * 统计指定时间范围内的营业额数据，按日期分组
     * 
     * @param beginDate 开始日期
     * @param endDate 结束日期
     * @return TurnoverReportVO 营业额报表视图对象，包含日期列表和营业额列表
     */
    TurnoverReportVO getTurnoverReport(LocalDate beginDate, LocalDate endDate);
    
    /**
     * 用户统计
     * 统计指定时间范围内的用户数据，包括新增用户和总用户数，按日期分组
     * 
     * @param beginDate 开始日期
     * @param endDate 结束日期
     * @return UserReportVO 用户统计报表视图对象，包含日期列表、新增用户列表、总用户列表
     */
    UserReportVO getUserReport(LocalDate beginDate, LocalDate endDate);
    
    /**
     * 订单统计
     * 统计指定时间范围内的订单数据，包括订单总数、有效订单数、订单完成率等，按日期分组
     * 
     * @param beginDate 开始日期
     * @param endDate 结束日期
     * @return OrderReportVO 订单统计报表视图对象，包含日期列表、订单数列表、有效订单数列表等
     */
    OrderReportVO getOrderReport(LocalDate beginDate, LocalDate endDate);
    
    /**
     * 销量排名统计
     * 统计指定时间范围内销量排名前10的商品数据
     * 
     * @param beginDate 开始日期
     * @param endDate 结束日期
     * @return SalesTop10ReportVO 销量排名统计报表视图对象，包含商品名称列表和销量列表
     */
    SalesTop10ReportVO getSalesTop10Report(LocalDate beginDate, LocalDate endDate);
    
    /**
     * 获取运营数据
     * 统计指定时间范围内的运营数据汇总，包括营业额、有效订单数、订单完成率、平均客单价、新增用户数等
     * 
     * @param beginDate 开始日期
     * @param endDate 结束日期
     * @return BusinessDataVO 运营数据视图对象，包含营业额、有效订单数、订单完成率、平均客单价、新增用户数等
     */
    BusinessDataVO getBusinessData(LocalDate beginDate, LocalDate endDate);
}