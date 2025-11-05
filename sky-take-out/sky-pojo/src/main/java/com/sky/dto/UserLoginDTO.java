package com.sky.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 用户登录数据传输对象
 * 用于接收微信用户登录时的授权码
 * 
 * @author sky
 * @since 2024-01-01
 */
@Data
@ApiModel(description = "用户登录DTO")
public class UserLoginDTO implements Serializable {

    /**
     * 微信授权码，由小程序前端调用wx.login()获取
     */
    @ApiModelProperty("微信授权码")
    private String code;

}