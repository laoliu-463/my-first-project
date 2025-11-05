package com.sky.constant;

/**
 * Redis常量类
 * 定义Redis中使用的键名常量
 * 用于统一管理Redis键名，避免硬编码
 * 
 * @author sky
 * @since 2024-01-01
 */
public class RedisConstant {

    /**
     * 店铺营业状态Redis键名
     * 用于存储店铺的营业状态（1-营业中，0-打烊）
     */
    public static final String SHOP_STATUS_KEY = "shop:status";
    
    /**
     * 套餐缓存Redis键名前缀
     * 完整的键名格式：setmeal:{categoryId}
     * 用于缓存套餐列表数据，提高查询性能
     */
    public static final String SETMEAL_KEY = "setmeal:";
}
