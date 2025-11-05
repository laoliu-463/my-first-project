package com.sky.exception;

/**
 * 用户未登录异常
 * 当用户访问需要登录的接口但未登录时抛出此异常
 * 通常在JWT拦截器中检测到未携带有效Token时抛出
 * 
 * @author sky
 * @since 2024-01-01
 */
public class UserNotLoginException extends BaseException {

    /**
     * 无参构造函数
     */
    public UserNotLoginException() {
    }

    /**
     * 带异常信息的构造函数
     *
     * @param msg 异常信息，通常为"用户未登录"或相关提示信息
     */
    public UserNotLoginException(String msg) {
        super(msg);
    }

}
