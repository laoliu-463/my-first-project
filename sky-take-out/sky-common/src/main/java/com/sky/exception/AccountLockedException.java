package com.sky.exception;

/**
 * 账号被锁定异常
 * 当用户账号状态为禁用时抛出此异常
 * 通常发生在登录时账号状态为禁用状态
 * 
 * @author sky
 * @since 2024-01-01
 */
public class AccountLockedException extends BaseException {

    /**
     * 无参构造函数
     */
    public AccountLockedException() {
    }

    /**
     * 带异常信息的构造函数
     *
     * @param msg 异常信息，通常为"账号被锁定"或相关提示信息
     */
    public AccountLockedException(String msg) {
        super(msg);
    }

}
