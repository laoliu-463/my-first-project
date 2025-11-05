package com.sky.enumeration;

/**
 * 数据库操作类型枚举
 * 用于标识数据库操作类型，配合@AutoFill注解使用
 * 指定公共字段自动填充的触发时机
 * 
 * @author sky
 * @since 2024-01-01
 */
public enum OperationType {

    /**
     * 更新操作
     * 当执行UPDATE操作时，自动填充更新时间和更新人
     */
    UPDATE,

    /**
     * 插入操作
     * 当执行INSERT操作时，自动填充创建时间、更新时间、创建人、更新人
     */
    INSERT

}
