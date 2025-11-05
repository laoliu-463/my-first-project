package com.sky.service.impl;

import com.sky.entity.Orders;
import com.sky.mapper.OrderMapper;
import com.sky.mapper.UserMapper;
import com.sky.service.ReportService;
import com.sky.vo.BusinessDataVO;
import com.sky.vo.OrderReportVO;
import com.sky.vo.SalesTop10ReportVO;
import com.sky.vo.TurnoverReportVO;
import com.sky.vo.UserReportVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 报表服务实现类
 * 提供各类数据统计报表的业务逻辑处理，包括营业额统计、用户统计、订单统计、销量排名等
 * 
 * @author sky
 * @since 2024-01-01
 */
@Service
@Slf4j
public class ReportServiceImpl implements ReportService {

    @Autowired
    private OrderMapper orderMapper;
    
    @Autowired
    private UserMapper userMapper;

    /**
     * 营业额统计
     * 统计指定时间范围内的营业额数据，包括每日营业额和营业额总和
     * 只统计已完成订单的营业额
     *
     * @param beginDate 开始日期
     * @param endDate 结束日期
     * @return TurnoverReportVO 营业额报表数据，包含日期列表和营业额列表
     * @throws IllegalArgumentException 起始日期或结束日期为空，或起始日期晚于结束日期
     */
    @Override
    public TurnoverReportVO getTurnoverReport(LocalDate beginDate, LocalDate endDate) {
        log.info("开始营业额统计，起始日期：{}，结束日期：{}", beginDate, endDate);
        
        // 参数验证
        if (beginDate == null || endDate == null) {
            log.error("营业额统计参数错误：起始日期或结束日期为空");
            throw new IllegalArgumentException("起始日期和结束日期不能为空");
        }
        
        if (beginDate.isAfter(endDate)) {
            log.error("营业额统计参数错误：起始日期晚于结束日期");
            throw new IllegalArgumentException("起始日期不能晚于结束日期");
        }
        
        // 计算日期跨度
        long daysBetween = beginDate.until(endDate).getDays() + 1;
        log.info("统计日期跨度：{}天", daysBetween);
        
        // 构造日期列表
        List<LocalDate> dateList = new ArrayList<>();
        LocalDate currentDate = beginDate;
        while (!currentDate.isAfter(endDate)) {
            dateList.add(currentDate);
            currentDate = currentDate.plusDays(1);
        }

        // 查询每天的营业额
        double totalTurnover = 0.0;
        List<Double> turnoverList = new ArrayList<>();
        
        for (LocalDate date : dateList) {
            try {
                // 当天起始时间和结束时间
                LocalDateTime beginTime = LocalDateTime.of(date, LocalTime.MIN);
                LocalDateTime endTime = LocalDateTime.of(date, LocalTime.MAX);
                Map<String, Object> map = new HashMap<>();
                map.put("status", Orders.COMPLETED);
                map.put("begin", beginTime);
                map.put("end", endTime);
                
                // 查询当天已完成订单的总金额
                Double turnover = orderMapper.sumByMap(map);
                turnover = turnover != null ? turnover : 0.0;
                turnoverList.add(turnover);
                totalTurnover += turnover;
                
                log.debug("日期：{}，营业额：{}", date, turnover);
            } catch (Exception e) {
                log.error("查询日期{}营业额失败：{}", date, e.getMessage(), e);
                turnoverList.add(0.0);
            }
        }

        // 格式化日期和营业额数据
        String dateListStr = dateList.stream()
                .map(date -> date.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")))
                .collect(Collectors.joining(","));

        String turnoverListStr = turnoverList.stream()
                .map(String::valueOf)
                .collect(Collectors.joining(","));

        log.info("营业额统计完成，总营业额：{}，平均日营业额：{}", 
            totalTurnover, totalTurnover / dateList.size());

        return TurnoverReportVO.builder()
                .dateList(dateListStr)
                .turnoverList(turnoverListStr)
                .build();
    }
    
    /**
     * 用户统计
     * 统计指定时间范围内的用户数据，包括新增用户数和用户总数
     *
     * @param beginDate 开始日期
     * @param endDate 结束日期
     * @return UserReportVO 用户统计报表数据，包含日期列表、新增用户列表、总用户列表
     * @throws IllegalArgumentException 起始日期或结束日期为空，或起始日期晚于结束日期
     */
    @Override
    public UserReportVO getUserReport(LocalDate beginDate, LocalDate endDate) {
        log.info("开始用户统计，起始日期：{}，结束日期：{}", beginDate, endDate);
        
        // 参数验证
        if (beginDate == null || endDate == null) {
            log.error("用户统计参数错误：起始日期或结束日期为空");
            throw new IllegalArgumentException("起始日期和结束日期不能为空");
        }
        
        if (beginDate.isAfter(endDate)) {
            log.error("用户统计参数错误：起始日期晚于结束日期");
            throw new IllegalArgumentException("起始日期不能晚于结束日期");
        }
        
        // 计算日期跨度
        long daysBetween = beginDate.until(endDate).getDays() + 1;
        log.info("统计日期跨度：{}天", daysBetween);
        
        // 构造日期列表
        List<LocalDate> dateList = new ArrayList<>();
        LocalDate currentDate = beginDate;
        while (!currentDate.isAfter(endDate)) {
            dateList.add(currentDate);
            currentDate = currentDate.plusDays(1);
        }

        // 查询每天的新增用户数
        int totalNewUsers = 0;
        List<Integer> newUserList = new ArrayList<>();
        
        for (LocalDate date : dateList) {
            try {
                Integer newUsers = userMapper.countByJoinDate(date);
                newUsers = newUsers != null ? newUsers : 0;
                newUserList.add(newUsers);
                totalNewUsers += newUsers;
                
                log.debug("日期：{}，新增用户：{}", date, newUsers);
            } catch (Exception e) {
                log.error("查询日期{}新增用户数失败：{}", date, e.getMessage(), e);
                newUserList.add(0);
            }
        }

        // 查询每天的总用户数
        List<Integer> totalUserList = new ArrayList<>();
        Integer finalTotalUsers = 0;
        
        for (int i = 0; i < dateList.size(); i++) {
            try {
                LocalDate date = dateList.get(i);
                Integer totalUser = userMapper.countByJoinDateBefore(date.plusDays(1));
                totalUser = totalUser != null ? totalUser : 0;
                totalUserList.add(totalUser);
                finalTotalUsers = totalUser;
                
                log.debug("日期：{}，总用户数：{}", date, totalUser);
            } catch (Exception e) {
                log.error("查询日期{}总用户数失败：{}", dateList.get(i), e.getMessage(), e);
                totalUserList.add(0);
            }
        }

        // 格式化日期和用户数据
        String dateListStr = dateList.stream()
                .map(date -> date.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")))
                .collect(Collectors.joining(","));

        String newUserListStr = newUserList.stream()
                .map(String::valueOf)
                .collect(Collectors.joining(","));

        String totalUserListStr = totalUserList.stream()
                .map(String::valueOf)
                .collect(Collectors.joining(","));

        log.info("用户统计完成，期间新增用户：{}，期末总用户数：{}，平均日新增：{}", 
            totalNewUsers, finalTotalUsers, (double)totalNewUsers / dateList.size());

        return UserReportVO.builder()
                .dateList(dateListStr)
                .newUserList(newUserListStr)
                .totalUserList(totalUserListStr)
                .build();
    }
    
    /**
     * 订单统计
     * 统计指定时间范围内的订单数据，包括订单数、完成订单数、订单完成率等
     *
     * @param beginDate 开始日期
     * @param endDate 结束日期
     * @return OrderReportVO 订单统计报表数据，包含日期列表、订单数列表、有效订单数列表、订单完成率
     * @throws IllegalArgumentException 起始日期或结束日期为空，或起始日期晚于结束日期
     */
    @Override
    public OrderReportVO getOrderReport(LocalDate beginDate, LocalDate endDate) {
        log.info("开始订单统计，起始日期：{}，结束日期：{}", beginDate, endDate);
        
        // 参数验证
        if (beginDate == null || endDate == null) {
            log.error("订单统计参数错误：起始日期或结束日期为空");
            throw new IllegalArgumentException("起始日期和结束日期不能为空");
        }
        
        if (beginDate.isAfter(endDate)) {
            log.error("订单统计参数错误：起始日期晚于结束日期");
            throw new IllegalArgumentException("起始日期不能晚于结束日期");
        }
        
        // 计算日期跨度
        long daysBetween = beginDate.until(endDate).getDays() + 1;
        log.info("统计日期跨度：{}天", daysBetween);
        
        // 构造日期列表
        List<LocalDate> dateList = new ArrayList<>();
        LocalDate currentDate = beginDate;
        while (!currentDate.isAfter(endDate)) {
            dateList.add(currentDate);
            currentDate = currentDate.plusDays(1);
        }

        // 查询每天的订单总数和有效订单数
        List<Integer> orderCountList = new ArrayList<>();
        List<Integer> validOrderCountList = new ArrayList<>();
        
        for (LocalDate date : dateList) {
            try {
                // 当天起始时间和结束时间
                LocalDateTime beginTime = LocalDateTime.of(date, LocalTime.MIN);
                LocalDateTime endTime = LocalDateTime.of(date, LocalTime.MAX);
                
                // 查询当天订单总数
                Map<String, Object> map = new HashMap<>();
                map.put("begin", beginTime);
                map.put("end", endTime);
                Integer orderCount = orderMapper.countByMap(map);
                orderCount = orderCount != null ? orderCount : 0;
                orderCountList.add(orderCount);
                
                // 查询当天有效订单数（已完成的订单）
                map.put("status", Orders.COMPLETED);
                Integer validOrderCount = orderMapper.countByMap(map);
                validOrderCount = validOrderCount != null ? validOrderCount : 0;
                validOrderCountList.add(validOrderCount);
                
                log.debug("日期：{}，订单总数：{}，有效订单数：{}", date, orderCount, validOrderCount);
            } catch (Exception e) {
                log.error("查询日期{}订单数据失败：{}", date, e.getMessage(), e);
                orderCountList.add(0);
                validOrderCountList.add(0);
            }
        }

        // 计算订单总数和有效订单数
        Integer totalOrderCount = orderCountList.stream().mapToInt(Integer::intValue).sum();
        Integer validOrderCount = validOrderCountList.stream().mapToInt(Integer::intValue).sum();
        
        // 计算订单完成率
        Double orderCompletionRate = 0.0;
        if (totalOrderCount != 0) {
            orderCompletionRate = validOrderCount.doubleValue() / totalOrderCount;
        }

        // 格式化日期和订单数据
        String dateListStr = dateList.stream()
                .map(date -> date.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")))
                .collect(Collectors.joining(","));

        String orderCountListStr = orderCountList.stream()
                .map(String::valueOf)
                .collect(Collectors.joining(","));

        String validOrderCountListStr = validOrderCountList.stream()
                .map(String::valueOf)
                .collect(Collectors.joining(","));

        log.info("订单统计完成，订单总数：{}，有效订单数：{}，订单完成率：{}", 
            totalOrderCount, validOrderCount, String.format("%.2f%%", orderCompletionRate * 100));

        return OrderReportVO.builder()
                .dateList(dateListStr)
                .orderCountList(orderCountListStr)
                .validOrderCountList(validOrderCountListStr)
                .totalOrderCount(totalOrderCount)
                .validOrderCount(validOrderCount)
                .orderCompletionRate(orderCompletionRate)
                .build();
    }
    
    /**
     * 销量排名统计
     * 统计指定时间范围内销量排名前10的菜品或套餐
     *
     * @param beginDate 开始日期
     * @param endDate 结束日期
     * @return SalesTop10ReportVO 销量排名统计报表数据，包含菜品名称列表和销量列表
     * @throws IllegalArgumentException 起始日期或结束日期为空，或起始日期晚于结束日期
     */
    @Override
    public SalesTop10ReportVO getSalesTop10Report(LocalDate beginDate, LocalDate endDate) {
        log.info("开始销量排名统计，起始日期：{}，结束日期：{}", beginDate, endDate);
        
        // 参数验证
        if (beginDate == null || endDate == null) {
            log.error("销量排名统计参数错误：起始日期或结束日期为空");
            throw new IllegalArgumentException("起始日期和结束日期不能为空");
        }
        
        if (beginDate.isAfter(endDate)) {
            log.error("销量排名统计参数错误：起始日期晚于结束日期");
            throw new IllegalArgumentException("起始日期不能晚于结束日期");
        }
        
        // 计算日期跨度
        long daysBetween = beginDate.until(endDate).getDays() + 1;
        log.info("统计日期跨度：{}天", daysBetween);
        
        // 查询指定时间区间内的销量排名前10的商品
        List<com.sky.dto.GoodsSalesDTO> salesTop10 = null;
        try {
            LocalDateTime begin = LocalDateTime.of(beginDate, LocalTime.MIN);
            LocalDateTime end = LocalDateTime.of(endDate, LocalTime.MAX);
            salesTop10 = orderMapper.getSalesTop10(begin, end);
            log.info("查询到{}个商品销量数据", salesTop10 != null ? salesTop10.size() : 0);
        } catch (Exception e) {
            log.error("查询销量排名数据失败：{}", e.getMessage(), e);
            salesTop10 = new ArrayList<>();
        }
        
        // 提取商品名称和销量
        List<String> names = new ArrayList<>();
        List<Integer> numbers = new ArrayList<>();
        int totalSales = 0;
        
        if (salesTop10 != null && !salesTop10.isEmpty()) {
            for (int i = 0; i < salesTop10.size(); i++) {
                try {
                    com.sky.dto.GoodsSalesDTO item = salesTop10.get(i);
                    String name = item.getName();
                    Integer number = item.getNumber() != null ? item.getNumber() : 0;
                    
                    names.add(name);
                    numbers.add(number);
                    totalSales += number;
                    
                    log.debug("排名{}：{}，销量：{}", i + 1, name, number);
                } catch (Exception e) {
                    log.error("处理第{}个销量数据失败：{}", i + 1, e.getMessage());
                }
            }
        }

        // 格式化商品名称和销量数据
        String nameListStr = names.isEmpty() ? "" : String.join(",", names);
        String numberListStr = numbers.isEmpty() ? "" : numbers.stream()
                .map(String::valueOf)
                .collect(Collectors.joining(","));

        log.info("销量排名统计完成，共{}个商品，总销量：{}，Top1：{}（销量：{}）", 
            names.size(), 
            totalSales,
            names.isEmpty() ? "无" : names.get(0),
            numbers.isEmpty() ? 0 : numbers.get(0));

        return SalesTop10ReportVO.builder()
                .nameList(nameListStr)
                .numberList(numberListStr)
                .build();
    }
    
    /**
     * 获取运营数据
     * 统计指定时间范围内的运营数据，包括营业额、有效订单数、订单完成率、平均客单价、新增用户数
     *
     * @param beginDate 开始日期
     * @param endDate 结束日期
     * @return BusinessDataVO 运营数据，包含营业额、有效订单数、订单完成率、平均客单价、新增用户数
     * @throws IllegalArgumentException 起始日期或结束日期为空
     */
    @Override
    public BusinessDataVO getBusinessData(LocalDate beginDate, LocalDate endDate) {
        log.info("开始获取运营数据，起始日期：{}，结束日期：{}", beginDate, endDate);
        
        // 参数验证
        if (beginDate == null || endDate == null) {
            log.error("获取运营数据参数错误：起始日期或结束日期为空");
            throw new IllegalArgumentException("起始日期和结束日期不能为空");
        }
        
        // 构造日期列表
        List<LocalDate> dateList = new ArrayList<>();
        LocalDate currentDate = beginDate;
        while (!currentDate.isAfter(endDate)) {
            dateList.add(currentDate);
            currentDate = currentDate.plusDays(1);
        }
        
        // 营业额统计
        Double turnover = 0.0;
        for (LocalDate date : dateList) {
            try {
                LocalDateTime beginTime = LocalDateTime.of(date, LocalTime.MIN);
                LocalDateTime endTime = LocalDateTime.of(date, LocalTime.MAX);
                Map<String, Object> map = new HashMap<>();
                map.put("status", Orders.COMPLETED);
                map.put("begin", beginTime);
                map.put("end", endTime);
                Double dailyTurnover = orderMapper.sumByMap(map);
                if (dailyTurnover != null) {
                    turnover += dailyTurnover;
                }
            } catch (Exception e) {
                log.error("查询日期{}营业额失败：{}", date, e.getMessage());
            }
        }
        log.info("营业额统计完成：{}", turnover);
        
        // 有效订单数统计
        Integer validOrderCount = 0;
        for (LocalDate date : dateList) {
            try {
                LocalDateTime beginTime = LocalDateTime.of(date, LocalTime.MIN);
                LocalDateTime endTime = LocalDateTime.of(date, LocalTime.MAX);
                Map<String, Object> map = new HashMap<>();
                map.put("status", Orders.COMPLETED);
                map.put("begin", beginTime);
                map.put("end", endTime);
                Integer dailyValidOrderCount = orderMapper.countByMap(map);
                if (dailyValidOrderCount != null) {
                    validOrderCount += dailyValidOrderCount;
                }
            } catch (Exception e) {
                log.error("查询日期{}有效订单数失败：{}", date, e.getMessage());
            }
        }
        log.info("有效订单数统计完成：{}", validOrderCount);
        
        // 订单总数统计
        Integer totalOrderCount = 0;
        for (LocalDate date : dateList) {
            try {
                LocalDateTime beginTime = LocalDateTime.of(date, LocalTime.MIN);
                LocalDateTime endTime = LocalDateTime.of(date, LocalTime.MAX);
                Map<String, Object> map = new HashMap<>();
                map.put("begin", beginTime);
                map.put("end", endTime);
                Integer dailyOrderCount = orderMapper.countByMap(map);
                if (dailyOrderCount != null) {
                    totalOrderCount += dailyOrderCount;
                }
            } catch (Exception e) {
                log.error("查询日期{}订单总数失败：{}", date, e.getMessage());
            }
        }
        log.info("订单总数统计完成：{}", totalOrderCount);
        
        // 订单完成率
        Double orderCompletionRate = 0.0;
        if (totalOrderCount != 0) {
            orderCompletionRate = validOrderCount.doubleValue() / totalOrderCount;
        }
        log.info("订单完成率：{}", orderCompletionRate);
        
        // 平均客单价
        Double unitPrice = 0.0;
        if (validOrderCount != 0) {
            unitPrice = turnover / validOrderCount;
        }
        log.info("平均客单价：{}", unitPrice);
        
        // 新增用户数
        Integer newUserCount = 0;
        try {
            newUserCount = userMapper.countByJoinDateBetween(beginDate, endDate);
        } catch (Exception e) {
            log.error("查询新增用户数失败：{}", e.getMessage());
        }
        log.info("新增用户数：{}", newUserCount);
        
        log.info("运营数据获取完成");
        
        return BusinessDataVO.builder()
                .turnover(turnover)
                .validOrderCount(validOrderCount)
                .orderCompletionRate(orderCompletionRate)
                .unitPrice(unitPrice)
                .newUserCount(newUserCount)
                .build();
    }
}