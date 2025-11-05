package com.sky.exception;

/**
 * 业务异常基类
 * 所有业务异常的父类，继承自RuntimeException
 * 用于统一处理业务逻辑中的异常情况
 * 
 * @author sky
 * @since 2024-01-01
 */
public class BaseException extends RuntimeException {

    /**
     * 无参构造函数
     */
    public BaseException() {
    }

    /**
     * 带异常信息的构造函数
     *
     * @param msg 异常信息
     */
    public BaseException(String msg) {
        super(msg);
    }

}
