package com.sky.exception;

/**
 * 密码错误异常
 * 当用户登录时输入的密码不正确时抛出此异常
 * 
 * @author sky
 * @since 2024-01-01
 */
public class PasswordErrorException extends BaseException {

    /**
     * 无参构造函数
     */
    public PasswordErrorException() {
    }

    /**
     * 带异常信息的构造函数
     *
     * @param msg 异常信息，通常为"密码错误"或相关提示信息
     */
    public PasswordErrorException(String msg) {
        super(msg);
    }

}
