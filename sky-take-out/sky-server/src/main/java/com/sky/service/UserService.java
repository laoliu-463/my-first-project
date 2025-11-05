package com.sky.service;

import com.sky.dto.UserLoginDTO;
import com.sky.entity.User;
import com.sky.vo.UserLoginVO;

/**
 * 用户服务接口
 * 提供用户相关的业务逻辑方法，包括微信登录、获取用户信息等
 * 
 * @author sky
 * @since 2024-01-01
 */
public interface UserService {

    /**
     * 微信登录
     * 通过微信授权码进行登录，如果用户不存在则自动注册
     * 
     * @param userLoginDTO 用户登录数据传输对象，包含微信授权码
     * @return UserLoginVO 用户登录视图对象，包含用户ID、openid和JWT令牌
     */
    UserLoginVO weChatLogin(UserLoginDTO userLoginDTO);

    /**
     * 获取当前登录用户信息
     * 从ThreadLocal中获取当前登录用户的ID，然后查询用户详细信息
     * 
     * @return User 用户实体对象，包含用户基本信息
     */
    User getInfo();
}
