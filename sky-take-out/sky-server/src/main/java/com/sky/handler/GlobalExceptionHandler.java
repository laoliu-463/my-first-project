package com.sky.handler;

import com.sky.constant.MessageConstant;
import com.sky.exception.BaseException;
import com.sky.exception.CategoryNameAlreadyExistsException;
import com.sky.exception.LoginFailedException;
import com.sky.exception.UsernameAlreadyExistsException;
import com.sky.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.sql.SQLIntegrityConstraintViolationException;

/**
 * 全局异常处理器
 * 统一处理项目中抛出的业务异常和系统异常，返回统一的错误响应格式
 * 
 * @author sky
 * @since 2024-01-01
 */
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    /**
     * 捕获业务异常
     * 捕获所有继承自BaseException的业务异常
     * 
     * @param ex 业务异常对象
     * @return Result 统一错误响应
     */
    @ExceptionHandler
    public Result exceptionHandler(BaseException ex){
        log.error("异常信息：{}", ex.getMessage());
        return Result.error(ex.getMessage());
    }

    /**
     * 捕获用户名已存在异常
     * 处理用户名重复的业务异常
     * 
     * @param ex 用户名已存在异常对象
     * @return Result<String> 统一错误响应
     */
    @ExceptionHandler
    public Result<String> usernameAlreadyExistsHandler(UsernameAlreadyExistsException ex){
        log.error("用户名已存在异常：{}", ex.getMessage());
        return Result.error(ex.getMessage());
    }

    /**
     * 捕获分类名称已存在异常
     * 处理分类名称重复的业务异常
     * 
     * @param ex 分类名称已存在异常对象
     * @return Result<String> 统一错误响应
     */
    @ExceptionHandler
    public Result<String> categoryNameAlreadyExistsHandler(CategoryNameAlreadyExistsException ex){
        log.error("分类名称已存在异常：{}", ex.getMessage());
        return Result.error(ex.getMessage());
    }
    
    /**
     * 捕获登录失败异常
     * 处理登录失败的业务异常
     * 
     * @param ex 登录失败异常对象
     * @return Result<String> 统一错误响应
     */
    @ExceptionHandler
    public Result<String> loginFailedHandler(LoginFailedException ex){
        log.error("登录失败异常：{}", ex.getMessage());
        return Result.error(ex.getMessage());
    }
    
    /**
     * 捕获SQL完整性约束违反异常
     * 处理数据库唯一约束、外键约束等违反的异常
     * 特别处理用户名重复的情况
     * 
     * @param ex SQL完整性约束违反异常对象
     * @return Result 统一错误响应
     */
    @ExceptionHandler
    public Result exceptionHandler(SQLIntegrityConstraintViolationException ex){
        String message = ex.getMessage();
        if(message.contains("Duplicate entry")){
            String[] split = message.split("'");
            String username = split[1];
            String msg = username + MessageConstant.USERNAME_ALREADY_EXISTS;
            return Result.error(msg);
        }else{
            return Result.error(MessageConstant.UNKNOWN_ERROR);
        }
    }
    
    /**
     * 捕获HTTP消息不可读异常
     * 处理JSON格式错误、请求体格式错误等异常
     * 
     * @param ex HTTP消息不可读异常对象
     * @return Result 统一错误响应
     */
    @ExceptionHandler
    public Result exceptionHandler(HttpMessageNotReadableException ex){
        log.error("HTTP消息不可读异常：{}", ex.getMessage());
        String message = ex.getMessage();
        if (message != null && message.contains("JSON parse error")) {
            return Result.error("请求数据格式错误，请检查JSON格式");
        }
        return Result.error("请求数据格式错误");
    }

    /**
     * 捕获所有未处理的异常
     * 作为兜底异常处理器，捕获所有未被其他异常处理器处理的异常
     * 
     * @param ex 异常对象
     * @return Result 统一错误响应
     */
    @ExceptionHandler
    public Result exceptionHandler(Exception ex){
        log.error("未处理的异常：{}", ex.getMessage(), ex);
        return Result.error("系统错误：" + ex.getMessage());
    }

}