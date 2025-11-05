package com.sky.constant;

/**
 * 信息提示常量类
 * 定义系统中使用的各种提示信息常量，统一管理错误消息和提示文本
 * 
 * @author sky
 * @since 2024-01-01
 */
public class MessageConstant {

    /**
     * 密码错误提示信息
     */
    public static final String PASSWORD_ERROR = "密码错误";
    
    /**
     * 账号不存在提示信息
     */
    public static final String ACCOUNT_NOT_FOUND = "账号不存在";
    
    /**
     * 账号被锁定提示信息
     */
    public static final String ACCOUNT_LOCKED = "账号被锁定";
    
    /**
     * 未知错误提示信息
     */
    public static final String UNKNOWN_ERROR = "未知错误";
    
    /**
     * 用户未登录提示信息
     */
    public static final String USER_NOT_LOGIN = "用户未登录";
    
    /**
     * 分类关联了套餐，不能删除提示信息
     */
    public static final String CATEGORY_BE_RELATED_BY_SETMEAL = "当前分类关联了套餐,不能删除";
    
    /**
     * 分类关联了菜品，不能删除提示信息
     */
    public static final String CATEGORY_BE_RELATED_BY_DISH = "当前分类关联了菜品,不能删除";
    
    /**
     * 购物车数据为空，不能下单提示信息
     */
    public static final String SHOPPING_CART_IS_NULL = "购物车数据为空，不能下单";
    
    /**
     * 用户地址为空，不能下单提示信息
     */
    public static final String ADDRESS_BOOK_IS_NULL = "用户地址为空，不能下单";
    
    /**
     * 登录失败提示信息
     */
    public static final String LOGIN_FAILED = "登录失败";
    
    /**
     * 文件上传失败提示信息
     */
    public static final String UPLOAD_FAILED = "文件上传失败";
    
    /**
     * 套餐内包含未启售菜品，无法启售提示信息
     */
    public static final String SETMEAL_ENABLE_FAILED = "套餐内包含未启售菜品，无法启售";
    
    /**
     * 密码修改失败提示信息
     */
    public static final String PASSWORD_EDIT_FAILED = "密码修改失败";
    
    /**
     * 起售中的菜品不能删除提示信息
     */
    public static final String DISH_ON_SALE = "起售中的菜品不能删除";
    
    /**
     * 起售中的套餐不能删除提示信息
     */
    public static final String SETMEAL_ON_SALE = "起售中的套餐不能删除";
    
    /**
     * 当前菜品关联了套餐，不能删除提示信息
     */
    public static final String DISH_BE_RELATED_BY_SETMEAL = "当前菜品关联了套餐,不能删除";
    
    /**
     * 订单状态错误提示信息
     */
    public static final String ORDER_STATUS_ERROR = "订单状态错误";
    
    /**
     * 订单不存在提示信息
     */
    public static final String ORDER_NOT_FOUND = "订单不存在";
    
    /**
     * 账号已存在提示信息
     */
    public static final String USERNAME_ALREADY_EXISTS = "账号已存在";
    
    /**
     * 分类名称已存在提示信息
     */
    public static final String CATEGORY_NAME_ALREADY_EXISTS = "分类名称已存在";
    
    /**
     * 分类不存在提示信息
     */
    public static final String CATEGORY_NOT_FOUND = "分类不存在";
    
    /**
     * 当前订单状态不支持催单提示信息
     */
    public static final String ORDER_REMINDER_NOT_ALLOWED = "当前订单状态不支持催单";
}