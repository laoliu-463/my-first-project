package com.sky.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 用户登录视图对象
 * 用于返回微信用户登录成功后的信息，包含用户ID、openid和JWT令牌
 * 
 * @author sky
 * @since 2024-01-01
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(description = "用户登录返回数据")
public class UserLoginVO implements Serializable {

    /**
     * 用户ID，主键
     */
    @ApiModelProperty("主键值")
    private Long id;

    /**
     * 微信用户唯一标识
     */
    @ApiModelProperty("微信用户唯一标识")
    private String openid;

    /**
     * JWT令牌，用于后续请求的身份验证
     */
    @ApiModelProperty("jwt令牌")
    private String token;

}