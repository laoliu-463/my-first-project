package com.sky.constant;

/**
 * JWT Claims常量类
 * 定义JWT令牌中Claims的键名常量
 * 用于在JWT令牌中存储用户信息
 * 
 * @author sky
 * @since 2024-01-01
 */
public class JwtClaimsConstant {

    /**
     * 员工ID键名
     * 用于管理端JWT令牌中存储员工ID
     */
    public static final String EMP_ID = "empId";

    /**
     * 用户ID键名
     * 用于用户端JWT令牌中存储用户ID
     */
    public static final String USER_ID = "userId";

    /**
     * 手机号键名
     * 用于JWT令牌中存储用户手机号
     */
    public static final String PHONE = "phone";

    /**
     * 用户名校称
     * 用于JWT令牌中存储用户名
     */
    public static final String USERNAME = "username";

    /**
     * 姓名键名
     * 用于JWT令牌中存储用户姓名
     */
    public static final String NAME = "name";

}
