package com.sky.controller.user;

import com.sky.dto.UserLoginDTO;
import com.sky.entity.User;
import com.sky.result.Result;
import com.sky.service.UserService;
import com.sky.vo.UserLoginVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 用户端用户管理控制器
 * 提供用户端用户相关的接口，包括微信登录、获取用户信息等功能
 * 
 * @author sky
 * @since 2024-01-01
 */
@RestController("userUserController")
@RequestMapping("/user/user")
@Api(tags = "C端-用户管理接口")
@Slf4j
public class UserController {

    @Autowired
    private UserService userService;

    /**
     * 微信登录
     * 通过微信授权码登录，获取用户信息并生成JWT令牌
     * 如果用户不存在则自动注册新用户
     *
     * @param userLoginDTO 登录请求参数，包含微信授权码code
     * @return Result<UserLoginVO> 登录成功返回用户信息和JWT令牌
     */
    @PostMapping("/login")
    @ApiOperation("微信登录")
    public Result<UserLoginVO> login(@RequestBody UserLoginDTO userLoginDTO) {
        log.info("微信用户登录：{}", userLoginDTO.getCode());
        UserLoginVO userLoginVO = userService.weChatLogin(userLoginDTO);
        return Result.success(userLoginVO);
    }

    /**
     * 获取当前登录用户信息
     * 从JWT令牌中获取用户ID，查询用户详细信息
     *
     * @return Result<User> 当前登录用户信息
     */
    @GetMapping("/info")
    @ApiOperation("获取当前登录用户信息")
    public Result<User> getInfo() {
        User user = userService.getInfo();
        return Result.success(user);
    }
}