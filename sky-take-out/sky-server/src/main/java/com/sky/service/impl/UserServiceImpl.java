package com.sky.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.sky.constant.JwtClaimsConstant;
import com.sky.context.BaseContext;
import com.sky.dto.UserLoginDTO;
import com.sky.entity.User;
import com.sky.exception.LoginFailedException;
import com.sky.mapper.UserMapper;
import com.sky.properties.JwtProperties;
import com.sky.properties.WeChatProperties;
import com.sky.service.UserService;
import com.sky.utils.HttpClientUtil;
import com.sky.utils.JwtUtil;
import com.sky.vo.UserLoginVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 用户服务实现类
 * 提供用户端用户相关的业务逻辑处理，包括微信登录、获取用户信息等功能
 * 
 * @author sky
 * @since 2024-01-01
 */
@Service
@Slf4j
public class UserServiceImpl implements UserService {

    //微信服务接口地址
    public static final String WX_LOGIN = "https://api.weixin.qq.com/sns/jscode2session";

    @Autowired
    private WeChatProperties weChatProperties;
    @Autowired
    private JwtProperties jwtProperties;
    @Autowired
    private UserMapper userMapper;

    /**
     * 微信登录
     * 通过微信授权码登录，获取用户openid并生成JWT令牌
     * 如果用户不存在则自动注册新用户
     *
     * @param userLoginDTO 登录请求参数，包含微信授权码code
     * @return UserLoginVO 登录成功返回用户信息和JWT令牌
     * @throws LoginFailedException 微信登录失败或openid为空
     */
    public UserLoginVO weChatLogin(UserLoginDTO userLoginDTO) {
        String openid = getOpenid(userLoginDTO.getCode());

        //判断openid是否为空，如果为空表示登录失败，抛出业务异常
        if(openid == null){
            throw new LoginFailedException("微信登录失败");
        }

        //判断当前用户是否为新用户
        User user = userMapper.getByOpenid(openid);

        //如果是新用户，自动完成注册
        if(user == null){
            user = User.builder()
                    .openid(openid)
                    .createTime(LocalDateTime.now())
                    .build();
            userMapper.insert(user);
        }

        //为微信用户生成jwt令牌
        Map<String, Object> claims = new HashMap<>();
        claims.put(JwtClaimsConstant.USER_ID, user.getId());
        String token = JwtUtil.createJWT(
                jwtProperties.getUserSecretKey(),
                jwtProperties.getUserTtl(),
                claims);

        UserLoginVO userLoginVO = UserLoginVO.builder()
                .id(user.getId())
                .openid(user.getOpenid())
                .token(token)
                .build();

        return userLoginVO;
    }

    /**
     * 获取当前登录用户信息
     * 从JWT令牌中获取用户ID，查询用户详细信息
     *
     * @return User 当前登录用户信息
     */
    public User getInfo() {
        // 从JWT中获取用户ID
        Long userId = BaseContext.getCurrentId();
        User user = userMapper.getById(userId);
        return user;
    }

    /**
     * 调用微信接口服务，获得微信用户的openid
     * 通过微信授权码获取用户的openid，用于用户登录和身份识别
     *
     * @param code 微信授权码，由小程序前端调用wx.login()获取
     * @return String 微信用户的openid，如果获取失败返回null
     */
    private String getOpenid(String code){
        //调用微信接口服务，获得当前微信用户的openid
        Map<String, String> map = new HashMap<>();
        map.put("appid", weChatProperties.getAppid());
        map.put("secret", weChatProperties.getSecret());
        map.put("js_code", code);
        map.put("grant_type", "authorization_code");
        String json = HttpClientUtil.doGet(WX_LOGIN, map);

        JSONObject jsonObject = JSON.parseObject(json);
        String openid = jsonObject.getString("openid");
        
        // 记录微信接口返回的详细信息，便于调试
        log.info("调用微信接口返回信息: {}", json);
        
        return openid;
    }
}