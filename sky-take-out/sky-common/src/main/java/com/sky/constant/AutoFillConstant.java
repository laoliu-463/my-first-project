package com.sky.constant;

/**
 * 公共字段自动填充常量类
 * 定义公共字段自动填充功能中使用的方法名称常量
 * 用于AOP切面中通过反射调用实体类的setter方法
 * 
 * @author sky
 * @since 2024-01-01
 */
public class AutoFillConstant {
    
    /**
     * 设置创建时间的方法名
     */
    public static final String SET_CREATE_TIME = "setCreateTime";
    
    /**
     * 设置更新时间的方法名
     */
    public static final String SET_UPDATE_TIME = "setUpdateTime";
    
    /**
     * 设置创建人的方法名
     */
    public static final String SET_CREATE_USER = "setCreateUser";
    
    /**
     * 设置更新人的方法名
     */
    public static final String SET_UPDATE_USER = "setUpdateUser";
}
