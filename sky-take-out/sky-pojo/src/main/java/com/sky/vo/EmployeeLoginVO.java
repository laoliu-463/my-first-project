package com.sky.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 员工登录视图对象
 * 用于返回员工登录成功后的信息，包含员工ID、用户名、姓名和JWT令牌
 * 
 * @author sky
 * @since 2024-01-01
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(description = "员工登录返回的数据格式")
public class EmployeeLoginVO implements Serializable {

    /**
     * 员工ID，主键
     */
    @ApiModelProperty("主键值")
    private Long id;

    /**
     * 用户名
     */
    @ApiModelProperty("用户名")
    private String userName;

    /**
     * 员工姓名
     */
    @ApiModelProperty("姓名")
    private String name;

    /**
     * JWT令牌，用于后续请求的身份验证
     */
    @ApiModelProperty("jwt令牌")
    private String token;

}
