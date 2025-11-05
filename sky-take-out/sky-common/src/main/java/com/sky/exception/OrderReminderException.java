package com.sky.exception;

/**
 * 订单催单异常
 * 当用户催单时，如果订单状态不支持催单则抛出此异常
 * 例如：订单已完成、已取消等状态不支持催单
 * 
 * @author sky
 * @since 2024-01-01
 */
public class OrderReminderException extends BaseException {

    /**
     * 带异常信息的构造函数
     *
     * @param msg 异常信息，说明为什么不能催单的原因
     */
    public OrderReminderException(String msg) {
        super(msg);
    }

}