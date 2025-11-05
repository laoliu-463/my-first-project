package com.sky.exception;

/**
 * 用户名已存在异常
 * 当尝试创建或修改员工时，如果用户名已存在则抛出此异常
 * 
 * @author sky
 * @since 2024-01-01
 */
public class UsernameAlreadyExistsException extends BaseException {

    /**
     * 无参构造函数
     * 默认异常信息为"账号已存在"
     */
    public UsernameAlreadyExistsException() {
        super("账号已存在");
    }

    /**
     * 带异常信息的构造函数
     *
     * @param message 异常信息
     */
    public UsernameAlreadyExistsException(String message) {
        super(message);
    }

}




