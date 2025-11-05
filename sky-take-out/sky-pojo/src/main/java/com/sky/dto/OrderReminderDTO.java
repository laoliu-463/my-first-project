package com.sky.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 订单催单数据传输对象
 * 用于接收用户催单请求的参数
 * 
 * @author sky
 * @since 2024-01-01
 */
@Data
@ApiModel(description = "用户催单数据")
public class OrderReminderDTO implements Serializable {
    
    /**
     * 订单ID
     */
    @ApiModelProperty("订单id")
    private Long id;

    /**
     * 催单信息（用户催单时的留言）
     */
    @ApiModelProperty("催单信息")
    private String reminderMessage;
}