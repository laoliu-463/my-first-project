package com.sky.exception;

/**
 * 订单业务异常
 * 订单相关的业务逻辑异常，用于处理订单状态转换、订单操作等业务规则异常
 * 
 * @author sky
 * @since 2024-01-01
 */
public class OrderBusinessException extends BaseException {
    
    /**
     * 无参构造函数
     */
    public OrderBusinessException() {
    }

    /**
     * 带异常信息的构造函数
     *
     * @param msg 异常信息，说明订单业务异常的原因
     */
    public OrderBusinessException(String msg) {
        super(msg);
    }
}