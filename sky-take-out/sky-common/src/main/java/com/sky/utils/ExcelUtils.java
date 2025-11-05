package com.sky.utils;

import com.sky.vo.BusinessDataVO;
import com.sky.vo.TurnoverReportVO;
import com.sky.vo.UserReportVO;
import com.sky.vo.OrderReportVO;
import com.sky.vo.SalesTop10ReportVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Excel导出工具类
 * 提供Excel报表导出功能，支持导出运营数据、用户统计、订单统计、销量排名等报表
 * 
 * @author sky
 * @since 2024-01-01
 */
@Slf4j
public class ExcelUtils {

    /**
     * 导出运营数据报表Excel（单日数据）
     * 导出指定日期的运营数据统计报表
     * 
     * @param response HTTP响应对象，用于设置响应头和输出流
     * @param date 统计日期
     * @param turnover 营业额（元）
     * @param validOrderCount 有效订单数
     * @param orderCompletionRate 订单完成率（百分比，0-100）
     * @param unitPrice 平均客单价（元）
     * @param newUserCount 新增用户数
     */
    public static void exportBusinessReport(HttpServletResponse response, LocalDate date, Double turnover, 
                                          Integer validOrderCount, Double orderCompletionRate, Double unitPrice, 
                                          Integer newUserCount) {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("运营数据");
            
            // 设置标题
            Row titleRow = sheet.createRow(0);
            Cell titleCell = titleRow.createCell(0);
            titleCell.setCellValue("运营数据统计表");
            
            // 设置表头
            Row headerRow = sheet.createRow(2);
            String[] headers = {"日期", "营业额", "有效订单", "订单完成率", "平均客单价", "新增用户"};
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
            }
            
            // 设置数据
            Row dataRow = sheet.createRow(3);
            dataRow.createCell(0).setCellValue(date.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
            dataRow.createCell(1).setCellValue(turnover);
            dataRow.createCell(2).setCellValue(validOrderCount);
            dataRow.createCell(3).setCellValue(orderCompletionRate);
            dataRow.createCell(4).setCellValue(unitPrice);
            dataRow.createCell(5).setCellValue(newUserCount);
            
            // 设置响应头
            String fileName = URLEncoder.encode("运营数据统计表.xlsx", StandardCharsets.UTF_8.toString());
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setHeader("Content-Disposition", "attachment; filename=" + fileName);
            
            // 写入输出流
            OutputStream outputStream = response.getOutputStream();
            workbook.write(outputStream);
            outputStream.flush();
        } catch (IOException e) {
            log.error("导出Excel失败", e);
        }
    }
    
    /**
     * 导出运营数据报表Excel（时间段数据）
     * 导出指定时间段内的运营数据统计报表
     * 
     * @param response HTTP响应对象，用于设置响应头和输出流
     * @param begin 开始日期
     * @param end 结束日期
     * @param businessDataVO 运营数据视图对象，包含营业额、有效订单数、订单完成率、平均客单价、新增用户数等
     */
    public static void exportBusinessReport(HttpServletResponse response, LocalDate begin, LocalDate end, 
                                          BusinessDataVO businessDataVO) {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("运营数据");
            
            // 设置标题
            Row titleRow = sheet.createRow(0);
            Cell titleCell = titleRow.createCell(0);
            titleCell.setCellValue("运营数据统计表");
            
            // 时间范围
            Row dateRangeRow = sheet.createRow(1);
            dateRangeRow.createCell(0).setCellValue("时间范围：" + begin.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")) + 
                                                   " 至 " + end.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
            
            // 设置表头
            Row headerRow = sheet.createRow(2);
            String[] headers = {"营业额", "有效订单", "订单完成率", "平均客单价", "新增用户"};
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
            }
            
            // 设置数据
            Row dataRow = sheet.createRow(3);
            dataRow.createCell(0).setCellValue(businessDataVO.getTurnover());
            dataRow.createCell(1).setCellValue(businessDataVO.getValidOrderCount());
            dataRow.createCell(2).setCellValue(String.format("%.2f%%", businessDataVO.getOrderCompletionRate() * 100));
            dataRow.createCell(3).setCellValue(businessDataVO.getUnitPrice());
            dataRow.createCell(4).setCellValue(businessDataVO.getNewUserCount());
            
            // 设置响应头
            String fileName = URLEncoder.encode("运营数据统计表.xlsx", StandardCharsets.UTF_8.toString());
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setHeader("Content-Disposition", "attachment; filename=" + fileName);
            
            // 写入输出流
            OutputStream outputStream = response.getOutputStream();
            workbook.write(outputStream);
            outputStream.flush();
        } catch (IOException e) {
            log.error("导出Excel失败", e);
        }
    }
    
    /**
     * 导出完整运营数据报表Excel（包含所有统计信息）
     * 导出包含数据汇总、营业额明细、用户统计、订单统计、销量排名等所有信息的综合报表
     * 
     * @param response HTTP响应对象，用于设置响应头和输出流
     * @param begin 开始日期
     * @param end 结束日期
     * @param turnoverReportVO 营业额统计数据，包含日期列表和营业额列表
     * @param userReportVO 用户统计数据，包含日期列表、新增用户列表、总用户列表
     * @param orderReportVO 订单统计数据，包含日期列表、订单数列表、有效订单数列表等
     * @param salesTop10ReportVO 销量排名统计数据，包含商品名称列表和销量列表
     * @param businessDataVO 运营统计数据，包含汇总的营业额、订单数、订单完成率等
     */
    public static void exportCompleteBusinessReport(HttpServletResponse response, LocalDate begin, LocalDate end,
                                                 TurnoverReportVO turnoverReportVO, UserReportVO userReportVO, 
                                                 OrderReportVO orderReportVO, SalesTop10ReportVO salesTop10ReportVO,
                                                 BusinessDataVO businessDataVO) {
        try (Workbook workbook = new XSSFWorkbook()) {
            // 创建汇总sheet
            Sheet summarySheet = workbook.createSheet("数据汇总");
            
            // 设置标题
            Row titleRow = summarySheet.createRow(0);
            Cell titleCell = titleRow.createCell(0);
            titleCell.setCellValue("运营数据统计汇总");
            
            // 时间范围
            Row dateRangeRow = summarySheet.createRow(1);
            dateRangeRow.createCell(0).setCellValue("时间范围：" + begin.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")) + 
                                                   " 至 " + end.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
            
            // 汇总数据
            Row summaryHeaderRow = summarySheet.createRow(3);
            summaryHeaderRow.createCell(0).setCellValue("指标");
            summaryHeaderRow.createCell(1).setCellValue("数值");
            
            int rowNum = 4;
            Row turnoverRow = summarySheet.createRow(rowNum++);
            turnoverRow.createCell(0).setCellValue("营业额");
            turnoverRow.createCell(1).setCellValue(businessDataVO.getTurnover());
            
            Row validOrderRow = summarySheet.createRow(rowNum++);
            validOrderRow.createCell(0).setCellValue("有效订单数");
            validOrderRow.createCell(1).setCellValue(businessDataVO.getValidOrderCount());
            
            Row totalOrderRow = summarySheet.createRow(rowNum++);
            totalOrderRow.createCell(0).setCellValue("订单总数");
            totalOrderRow.createCell(1).setCellValue(orderReportVO.getTotalOrderCount());
            
            Row completionRateRow = summarySheet.createRow(rowNum++);
            completionRateRow.createCell(0).setCellValue("订单完成率");
            completionRateRow.createCell(1).setCellValue(String.format("%.2f%%", businessDataVO.getOrderCompletionRate() * 100));
            
            Row unitPriceRow = summarySheet.createRow(rowNum++);
            unitPriceRow.createCell(0).setCellValue("平均客单价");
            unitPriceRow.createCell(1).setCellValue(businessDataVO.getUnitPrice());
            
            Row newUserRow = summarySheet.createRow(rowNum++);
            newUserRow.createCell(0).setCellValue("新增用户数");
            newUserRow.createCell(1).setCellValue(businessDataVO.getNewUserCount());
            
            // 创建营业额明细sheet
            Sheet turnoverSheet = workbook.createSheet("营业额明细");
            Row turnoverTitleRow = turnoverSheet.createRow(0);
            turnoverTitleRow.createCell(0).setCellValue("营业额统计明细");
            
            Row turnoverDateRangeRow = turnoverSheet.createRow(1);
            turnoverDateRangeRow.createCell(0).setCellValue("时间范围：" + begin.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")) + 
                                                   " 至 " + end.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
            
            Row turnoverHeaderRow = turnoverSheet.createRow(2);
            turnoverHeaderRow.createCell(0).setCellValue("日期");
            turnoverHeaderRow.createCell(1).setCellValue("营业额");
            
            String[] turnoverDateList = turnoverReportVO.getDateList().split(",");
            String[] turnoverList = turnoverReportVO.getTurnoverList().split(",");
            
            for (int i = 0; i < turnoverDateList.length; i++) {
                Row dataRow = turnoverSheet.createRow(3 + i);
                dataRow.createCell(0).setCellValue(turnoverDateList[i]);
                dataRow.createCell(1).setCellValue(Double.parseDouble(turnoverList[i]));
            }
            
            // 创建用户统计sheet
            Sheet userSheet = workbook.createSheet("用户统计");
            Row userTitleRow = userSheet.createRow(0);
            userTitleRow.createCell(0).setCellValue("用户统计");
            
            Row userDateRangeRow = userSheet.createRow(1);
            userDateRangeRow.createCell(0).setCellValue("时间范围：" + begin.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")) + 
                                                   " 至 " + end.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
            
            Row userHeaderRow = userSheet.createRow(2);
            userHeaderRow.createCell(0).setCellValue("日期");
            userHeaderRow.createCell(1).setCellValue("新增用户");
            userHeaderRow.createCell(2).setCellValue("总用户");
            
            String[] userDateList = userReportVO.getDateList().split(",");
            String[] newUserList = userReportVO.getNewUserList().split(",");
            String[] totalUserList = userReportVO.getTotalUserList().split(",");
            
            for (int i = 0; i < userDateList.length; i++) {
                Row dataRow = userSheet.createRow(3 + i);
                dataRow.createCell(0).setCellValue(userDateList[i]);
                dataRow.createCell(1).setCellValue(Integer.parseInt(newUserList[i]));
                dataRow.createCell(2).setCellValue(Integer.parseInt(totalUserList[i]));
            }
            
            // 创建订单统计sheet
            Sheet orderSheet = workbook.createSheet("订单统计");
            Row orderTitleRow = orderSheet.createRow(0);
            orderTitleRow.createCell(0).setCellValue("订单统计");
            
            Row orderDateRangeRow = orderSheet.createRow(1);
            orderDateRangeRow.createCell(0).setCellValue("时间范围：" + begin.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")) + 
                                                   " 至 " + end.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
            
            Row orderSummaryRow1 = orderSheet.createRow(2);
            orderSummaryRow1.createCell(0).setCellValue("订单总数：" + orderReportVO.getTotalOrderCount());
            orderSummaryRow1.createCell(1).setCellValue("有效订单数：" + orderReportVO.getValidOrderCount());
            
            Row orderSummaryRow2 = orderSheet.createRow(3);
            orderSummaryRow2.createCell(0).setCellValue("订单完成率：" + String.format("%.2f%%", orderReportVO.getOrderCompletionRate() * 100));
            
            Row orderHeaderRow = orderSheet.createRow(5);
            orderHeaderRow.createCell(0).setCellValue("日期");
            orderHeaderRow.createCell(1).setCellValue("订单总数");
            orderHeaderRow.createCell(2).setCellValue("有效订单数");
            
            String[] orderDateList = orderReportVO.getDateList().split(",");
            String[] orderCountList = orderReportVO.getOrderCountList().split(",");
            String[] validOrderCountList = orderReportVO.getValidOrderCountList().split(",");
            
            for (int i = 0; i < orderDateList.length; i++) {
                Row dataRow = orderSheet.createRow(6 + i);
                dataRow.createCell(0).setCellValue(orderDateList[i]);
                dataRow.createCell(1).setCellValue(Integer.parseInt(orderCountList[i]));
                dataRow.createCell(2).setCellValue(Integer.parseInt(validOrderCountList[i]));
            }
            
            // 创建销量排名sheet
            Sheet salesSheet = workbook.createSheet("销量排名Top10");
            Row salesTitleRow = salesSheet.createRow(0);
            salesTitleRow.createCell(0).setCellValue("商品销量排名Top10");
            
            Row salesDateRangeRow = salesSheet.createRow(1);
            salesDateRangeRow.createCell(0).setCellValue("时间范围：" + begin.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")) + 
                                                   " 至 " + end.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
            
            Row salesHeaderRow = salesSheet.createRow(2);
            salesHeaderRow.createCell(0).setCellValue("排名");
            salesHeaderRow.createCell(1).setCellValue("商品名称");
            salesHeaderRow.createCell(2).setCellValue("销量");
            
            String[] nameList = salesTop10ReportVO.getNameList().split(",");
            String[] numberList = salesTop10ReportVO.getNumberList().split(",");
            
            for (int i = 0; i < nameList.length; i++) {
                Row dataRow = salesSheet.createRow(3 + i);
                dataRow.createCell(0).setCellValue(i + 1);
                dataRow.createCell(1).setCellValue(nameList[i]);
                dataRow.createCell(2).setCellValue(Integer.parseInt(numberList[i]));
            }
            
            // 设置响应头
            String fileName = URLEncoder.encode("运营数据统计报表.xlsx", StandardCharsets.UTF_8.toString());
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setHeader("Content-Disposition", "attachment; filename=" + fileName);
            
            // 写入输出流
            OutputStream outputStream = response.getOutputStream();
            workbook.write(outputStream);
            outputStream.flush();
        } catch (IOException e) {
            log.error("导出完整运营数据Excel失败", e);
        }
    }
    
    /**
     * 导出用户数据报表Excel
     * 导出指定时间段内的用户统计数据报表
     * 
     * @param response HTTP响应对象，用于设置响应头和输出流
     * @param userReportVO 用户统计数据，包含日期列表、新增用户列表、总用户列表
     * @param begin 开始日期
     * @param end 结束日期
     */
    public static void exportUserReport(HttpServletResponse response, UserReportVO userReportVO, LocalDate begin, LocalDate end) {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("用户统计");
            
            // 设置标题
            Row titleRow = sheet.createRow(0);
            Cell titleCell = titleRow.createCell(0);
            titleCell.setCellValue("用户统计报表");
            
            // 时间范围
            Row dateRangeRow = sheet.createRow(1);
            dateRangeRow.createCell(0).setCellValue("时间范围：" + begin.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")) + 
                                                   " 至 " + end.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
            
            // 设置表头
            Row headerRow = sheet.createRow(2);
            String[] headers = {"日期", "新增用户", "总用户"};
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
            }
            
            // 解析数据
            String[] dateList = userReportVO.getDateList().split(",");
            String[] newUserList = userReportVO.getNewUserList().split(",");
            String[] totalUserList = userReportVO.getTotalUserList().split(",");
            
            // 设置数据
            for (int i = 0; i < dateList.length; i++) {
                Row dataRow = sheet.createRow(3 + i);
                dataRow.createCell(0).setCellValue(dateList[i]);
                dataRow.createCell(1).setCellValue(Integer.parseInt(newUserList[i]));
                dataRow.createCell(2).setCellValue(Integer.parseInt(totalUserList[i]));
            }
            
            // 设置响应头
            String fileName = URLEncoder.encode("用户统计报表.xlsx", StandardCharsets.UTF_8.toString());
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setHeader("Content-Disposition", "attachment; filename=" + fileName);
            
            // 写入输出流
            OutputStream outputStream = response.getOutputStream();
            workbook.write(outputStream);
            outputStream.flush();
        } catch (IOException e) {
            log.error("导出用户统计Excel失败", e);
        }
    }
    
    /**
     * 导出订单统计报表Excel
     * 导出指定时间段内的订单统计数据报表
     * 
     * @param response HTTP响应对象，用于设置响应头和输出流
     * @param orderReportVO 订单统计数据，包含日期列表、订单数列表、有效订单数列表等
     * @param begin 开始日期
     * @param end 结束日期
     */
    public static void exportOrderReport(HttpServletResponse response, OrderReportVO orderReportVO, LocalDate begin, LocalDate end) {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("订单统计");
            
            // 设置标题
            Row titleRow = sheet.createRow(0);
            Cell titleCell = titleRow.createCell(0);
            titleCell.setCellValue("订单统计报表");
            
            // 时间范围
            Row dateRangeRow = sheet.createRow(1);
            dateRangeRow.createCell(0).setCellValue("时间范围：" + begin.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")) + 
                                                   " 至 " + end.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
            
            // 汇总数据
            Row summaryRow1 = sheet.createRow(2);
            summaryRow1.createCell(0).setCellValue("订单总数：" + orderReportVO.getTotalOrderCount());
            summaryRow1.createCell(1).setCellValue("有效订单数：" + orderReportVO.getValidOrderCount());
            
            Row summaryRow2 = sheet.createRow(3);
            summaryRow2.createCell(0).setCellValue("订单完成率：" + String.format("%.2f%%", orderReportVO.getOrderCompletionRate() * 100));
            
            // 设置表头
            Row headerRow = sheet.createRow(5);
            String[] headers = {"日期", "订单总数", "有效订单数"};
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
            }
            
            // 解析数据
            String[] dateList = orderReportVO.getDateList().split(",");
            String[] orderCountList = orderReportVO.getOrderCountList().split(",");
            String[] validOrderCountList = orderReportVO.getValidOrderCountList().split(",");
            
            // 设置数据
            for (int i = 0; i < dateList.length; i++) {
                Row dataRow = sheet.createRow(6 + i);
                dataRow.createCell(0).setCellValue(dateList[i]);
                dataRow.createCell(1).setCellValue(Integer.parseInt(orderCountList[i]));
                dataRow.createCell(2).setCellValue(Integer.parseInt(validOrderCountList[i]));
            }
            
            // 设置响应头
            String fileName = URLEncoder.encode("订单统计报表.xlsx", StandardCharsets.UTF_8.toString());
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setHeader("Content-Disposition", "attachment; filename=" + fileName);
            
            // 写入输出流
            OutputStream outputStream = response.getOutputStream();
            workbook.write(outputStream);
            outputStream.flush();
        } catch (IOException e) {
            log.error("导出订单统计Excel失败", e);
        }
    }
    
    /**
     * 导出销量排名统计报表Excel
     * 导出指定时间段内的商品销量排名统计报表（Top10）
     * 
     * @param response HTTP响应对象，用于设置响应头和输出流
     * @param salesTop10ReportVO 销量排名统计数据，包含商品名称列表和销量列表
     * @param begin 开始日期
     * @param end 结束日期
     */
    public static void exportSalesTop10Report(HttpServletResponse response, SalesTop10ReportVO salesTop10ReportVO, LocalDate begin, LocalDate end) {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("销量排名统计");
            
            // 设置标题
            Row titleRow = sheet.createRow(0);
            Cell titleCell = titleRow.createCell(0);
            titleCell.setCellValue("销量排名统计报表");
            
            // 时间范围
            Row dateRangeRow = sheet.createRow(1);
            dateRangeRow.createCell(0).setCellValue("时间范围：" + begin.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")) + 
                                                   " 至 " + end.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
            
            // 设置表头
            Row headerRow = sheet.createRow(2);
            String[] headers = {"商品名称", "销量"};
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
            }
            
            // 解析数据
            String[] nameList = salesTop10ReportVO.getNameList().split(",");
            String[] numberList = salesTop10ReportVO.getNumberList().split(",");
            
            // 设置数据
            for (int i = 0; i < nameList.length; i++) {
                Row dataRow = sheet.createRow(3 + i);
                dataRow.createCell(0).setCellValue(nameList[i]);
                dataRow.createCell(1).setCellValue(Integer.parseInt(numberList[i]));
            }
            
            // 设置响应头
            String fileName = URLEncoder.encode("销量排名统计报表.xlsx", StandardCharsets.UTF_8.toString());
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setHeader("Content-Disposition", "attachment; filename=" + fileName);
            
            // 写入输出流
            OutputStream outputStream = response.getOutputStream();
            workbook.write(outputStream);
            outputStream.flush();
        } catch (IOException e) {
            log.error("导出销量排名统计Excel失败", e);
        }
    }
}