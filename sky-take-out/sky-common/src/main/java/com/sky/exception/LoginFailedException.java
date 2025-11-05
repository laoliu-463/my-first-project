package com.sky.exception;

/**
 * 登录失败异常
 * 当用户登录失败时抛出此异常
 * 这是一个通用的登录失败异常，通常用于封装其他登录相关的异常
 * 
 * @author sky
 * @since 2024-01-01
 */
public class LoginFailedException extends BaseException{
    
    /**
     * 带异常信息的构造函数
     *
     * @param msg 异常信息，说明登录失败的原因
     */
    public LoginFailedException(String msg){
        super(msg);
    }
}