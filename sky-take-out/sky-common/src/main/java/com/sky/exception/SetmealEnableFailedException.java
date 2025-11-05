package com.sky.exception;

/**
 * 套餐启用失败异常
 * 当尝试启用套餐时，如果套餐内包含未启售的菜品则抛出此异常
 * 
 * @author sky
 * @since 2024-01-01
 */
public class SetmealEnableFailedException extends BaseException {

    /**
     * 无参构造函数
     */
    public SetmealEnableFailedException(){}

    /**
     * 带异常信息的构造函数
     *
     * @param msg 异常信息，通常为"套餐内包含未启售菜品，无法启售"或相关提示信息
     */
    public SetmealEnableFailedException(String msg){
        super(msg);
    }
}
