package com.sky.controller.admin;

import com.sky.result.Result;
import com.sky.service.ReportService;
import com.sky.utils.ExcelUtils;
import com.sky.vo.BusinessDataVO;
import com.sky.vo.OrderReportVO;
import com.sky.vo.SalesTop10ReportVO;
import com.sky.vo.TurnoverReportVO;
import com.sky.vo.UserReportVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletResponse;
import java.time.LocalDate;

/**
 * 报表管理控制器
 * 提供各类数据统计报表的查询和导出功能，包括营业额统计、用户统计、订单统计、销量排名等
 * 支持Excel报表导出功能
 * 
 * @author sky
 * @since 2024-01-01
 */
@RestController
@RequestMapping("/admin/report")
@Api(tags = "管理端-报表管理接口")
@Slf4j
public class ReportController {

    @Autowired
    private ReportService reportService;

    /**
     * 营业额统计
     * 统计指定时间范围内的营业额数据，包括每日营业额和营业额总和
     *
     * @param begin 开始日期，格式：yyyy-MM-dd
     * @param end 结束日期，格式：yyyy-MM-dd
     * @return Result<TurnoverReportVO> 营业额报表数据，包含日期列表和营业额列表
     */
    @GetMapping({"/turnover", "/turnoverStatistics"})
    @ApiOperation("营业额统计")
    public Result<TurnoverReportVO> turnoverReport(
            @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate begin,
            @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate end) {
        log.info("营业额统计：begin={}, end={}", begin, end);
        TurnoverReportVO turnoverReportVO = reportService.getTurnoverReport(begin, end);
        return Result.success(turnoverReportVO);
    }
    
    /**
     * 用户统计
     * 统计指定时间范围内的用户数据，包括新增用户数和用户总数
     *
     * @param begin 开始日期，格式：yyyy-MM-dd
     * @param end 结束日期，格式：yyyy-MM-dd
     * @return Result<UserReportVO> 用户统计报表数据，包含日期列表、新增用户列表、总用户列表
     */
    @GetMapping({"/user", "/userStatistics"})
    @ApiOperation("用户统计")
    public Result<UserReportVO> userReport(
            @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate begin,
            @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate end) {
        log.info("用户统计：begin={}, end={}", begin, end);
        UserReportVO userReportVO = reportService.getUserReport(begin, end);
        return Result.success(userReportVO);
    }
    
    /**
     * 导出用户统计Excel报表
     * 将用户统计数据导出为Excel文件供下载
     *
     * @param begin 开始日期，格式：yyyy-MM-dd
     * @param end 结束日期，格式：yyyy-MM-dd
     * @param response HTTP响应对象，用于文件下载
     */
    @GetMapping("/export/user")
    @ApiOperation("导出用户统计Excel报表")
    public void exportUserReport(
            @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate begin,
            @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate end,
            HttpServletResponse response) {
        log.info("导出用户统计Excel报表：begin={}, end={}", begin, end);
        UserReportVO userReportVO = reportService.getUserReport(begin, end);
        try {
            // 调用Excel工具类导出报表
            ExcelUtils.exportUserReport(response, userReportVO, begin, end);
        } catch (Exception e) {
            log.error("导出用户统计Excel报表失败", e);
        }
    }
    
    /**
     * 订单统计
     * 统计指定时间范围内的订单数据，包括订单数、完成订单数、取消订单数等
     *
     * @param begin 开始日期，格式：yyyy-MM-dd
     * @param end 结束日期，格式：yyyy-MM-dd
     * @return Result<OrderReportVO> 订单统计报表数据，包含日期列表、订单数列表、有效订单数列表
     */
    @GetMapping({"/orders", "/ordersStatistics"})
    @ApiOperation("订单统计")
    public Result<OrderReportVO> orderReport(
            @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate begin,
            @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate end) {
        log.info("订单统计：begin={}, end={}", begin, end);
        OrderReportVO orderReportVO = reportService.getOrderReport(begin, end);
        return Result.success(orderReportVO);
    }
    
    /**
     * 导出订单统计Excel报表
     * 将订单统计数据导出为Excel文件供下载
     *
     * @param begin 开始日期，格式：yyyy-MM-dd
     * @param end 结束日期，格式：yyyy-MM-dd
     * @param response HTTP响应对象，用于文件下载
     */
    @GetMapping("/export/orders")
    @ApiOperation("导出订单统计Excel报表")
    public void exportOrderReport(
            @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate begin,
            @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate end,
            HttpServletResponse response) {
        log.info("导出订单统计Excel报表：begin={}, end={}", begin, end);
        OrderReportVO orderReportVO = reportService.getOrderReport(begin, end);
        try {
            // 调用Excel工具类导出报表
            ExcelUtils.exportOrderReport(response, orderReportVO, begin, end);
        } catch (Exception e) {
            log.error("导出订单统计Excel报表失败", e);
        }
    }
    
    /**
     * 销量排名统计
     * 统计指定时间范围内销量排名前10的菜品或套餐
     *
     * @param begin 开始日期，格式：yyyy-MM-dd
     * @param end 结束日期，格式：yyyy-MM-dd
     * @return Result<SalesTop10ReportVO> 销量排名统计报表数据，包含菜品名称列表和销量列表
     */
    @GetMapping("/top10")
    @ApiOperation("销量排名统计")
    public Result<SalesTop10ReportVO> top10Report(
            @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate begin,
            @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate end) {
        log.info("销量排名统计：begin={}, end={}", begin, end);
        SalesTop10ReportVO salesTop10ReportVO = reportService.getSalesTop10Report(begin, end);
        return Result.success(salesTop10ReportVO);
    }
    
    /**
     * 导出销量排名统计Excel报表
     * 将销量排名统计数据导出为Excel文件供下载
     *
     * @param begin 开始日期，格式：yyyy-MM-dd
     * @param end 结束日期，格式：yyyy-MM-dd
     * @param response HTTP响应对象，用于文件下载
     */
    @GetMapping("/export/top10")
    @ApiOperation("导出销量排名统计Excel报表")
    public void exportTop10Report(
            @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate begin,
            @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate end,
            HttpServletResponse response) {
        log.info("导出销量排名统计Excel报表：begin={}, end={}", begin, end);
        SalesTop10ReportVO salesTop10ReportVO = reportService.getSalesTop10Report(begin, end);
        try {
            // 调用Excel工具类导出报表
            ExcelUtils.exportSalesTop10Report(response, salesTop10ReportVO, begin, end);
        } catch (Exception e) {
            log.error("导出销量排名统计Excel报表失败", e);
        }
    }
    
    /**
     * 导出运营数据Excel报表
     * 导出包含营业额、用户、订单、销量排名等完整运营数据的Excel报表
     *
     * @param begin 开始日期，格式：yyyy-MM-dd
     * @param end 结束日期，格式：yyyy-MM-dd
     * @param response HTTP响应对象，用于文件下载
     */
    @GetMapping("/export")
    @ApiOperation("导出运营数据Excel报表")
    public void exportBusinessReport(
            @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate begin,
            @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate end,
            HttpServletResponse response) {
        log.info("导出运营数据Excel报表：begin={}, end={}", begin, end);
        try {
            // 获取各类统计数据
            TurnoverReportVO turnoverReportVO = reportService.getTurnoverReport(begin, end);
            UserReportVO userReportVO = reportService.getUserReport(begin, end);
            OrderReportVO orderReportVO = reportService.getOrderReport(begin, end);
            SalesTop10ReportVO salesTop10ReportVO = reportService.getSalesTop10Report(begin, end);
            BusinessDataVO businessDataVO = reportService.getBusinessData(begin, end);
            
            // 调用Excel工具类导出完整报表
            ExcelUtils.exportCompleteBusinessReport(response, begin, end, turnoverReportVO, userReportVO, 
                    orderReportVO, salesTop10ReportVO, businessDataVO);
        } catch (Exception e) {
            log.error("导出运营数据Excel报表失败", e);
        }
    }
}