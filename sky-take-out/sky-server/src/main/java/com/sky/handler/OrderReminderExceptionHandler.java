package com.sky.handler;

import com.sky.exception.OrderReminderException;
import com.sky.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 催单异常处理器
 * 专门处理订单催单相关的业务异常
 * 
 * @author sky
 * @since 2024-01-01
 */
@RestControllerAdvice
@Slf4j
public class OrderReminderExceptionHandler {

    /**
     * 处理订单催单异常
     * 捕获OrderReminderException异常并返回统一错误响应
     * 
     * @param ex 订单催单异常对象
     * @return Result<String> 统一错误响应
     */
    @ExceptionHandler(OrderReminderException.class)
    public Result<String> handleOrderReminderException(OrderReminderException ex) {
        log.error("催单异常: {}", ex.getMessage());
        return Result.error(ex.getMessage());
    }
}