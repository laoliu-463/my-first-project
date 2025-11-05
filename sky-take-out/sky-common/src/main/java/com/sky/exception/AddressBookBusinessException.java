package com.sky.exception;

/**
 * 地址簿业务异常
 * 地址簿相关的业务逻辑异常，用于处理地址簿操作、地址数据校验等业务规则异常
 * 
 * @author sky
 * @since 2024-01-01
 */
public class AddressBookBusinessException extends BaseException {
    
    /**
     * 无参构造函数
     */
    public AddressBookBusinessException() {
    }

    /**
     * 带异常信息的构造函数
     *
     * @param msg 异常信息，说明地址簿业务异常的原因
     */
    public AddressBookBusinessException(String msg) {
        super(msg);
    }
}