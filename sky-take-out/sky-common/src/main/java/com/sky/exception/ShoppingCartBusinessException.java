package com.sky.exception;

/**
 * 购物车业务异常
 * 购物车相关的业务逻辑异常，用于处理购物车操作、购物车数据校验等业务规则异常
 * 
 * @author sky
 * @since 2024-01-01
 */
public class ShoppingCartBusinessException extends BaseException {
    
    /**
     * 无参构造函数
     */
    public ShoppingCartBusinessException() {
    }

    /**
     * 带异常信息的构造函数
     *
     * @param msg 异常信息，说明购物车业务异常的原因
     */
    public ShoppingCartBusinessException(String msg) {
        super(msg);
    }
}