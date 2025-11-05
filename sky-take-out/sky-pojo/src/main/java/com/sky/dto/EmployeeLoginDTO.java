package com.sky.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 员工登录数据传输对象
 * 用于接收员工登录时的用户名和密码
 * 
 * @author sky
 * @since 2024-01-01
 */
@Data
@ApiModel(description = "员工登录时传递的数据模型")
public class EmployeeLoginDTO implements Serializable {

    /**
     * 用户名
     */
    @ApiModelProperty("用户名")
    private String username;

    /**
     * 密码（未加密）
     */
    @ApiModelProperty("密码")
    private String password;

}
