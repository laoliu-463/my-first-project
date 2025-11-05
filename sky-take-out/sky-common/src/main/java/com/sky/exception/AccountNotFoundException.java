package com.sky.exception;

/**
 * 账号不存在异常
 * 当用户登录时输入的账号不存在时抛出此异常
 * 
 * @author sky
 * @since 2024-01-01
 */
public class AccountNotFoundException extends BaseException {

    /**
     * 无参构造函数
     */
    public AccountNotFoundException() {
    }

    /**
     * 带异常信息的构造函数
     *
     * @param msg 异常信息，通常为"账号不存在"或相关提示信息
     */
    public AccountNotFoundException(String msg) {
        super(msg);
    }

}
