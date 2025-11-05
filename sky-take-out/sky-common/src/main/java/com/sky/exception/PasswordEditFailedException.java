package com.sky.exception;

/**
 * 密码修改失败异常
 * 当用户修改密码失败时抛出此异常
 * 通常发生在密码验证失败或密码格式不正确时
 * 
 * @author sky
 * @since 2024-01-01
 */
public class PasswordEditFailedException extends BaseException{

    /**
     * 带异常信息的构造函数
     *
     * @param msg 异常信息，说明密码修改失败的原因
     */
    public PasswordEditFailedException(String msg){
        super(msg);
    }

}
