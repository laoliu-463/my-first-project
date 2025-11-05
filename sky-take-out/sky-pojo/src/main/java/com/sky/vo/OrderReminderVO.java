package com.sky.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 订单催单视图对象
 * 用于返回用户催单操作的结果信息
 * 
 * @author sky
 * @since 2024-01-01
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(description = "用户催单返回数据")
public class OrderReminderVO implements Serializable {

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

    /**
     * 是否催单成功
     */
    @ApiModelProperty("是否催单成功")
    private Boolean success;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getReminderMessage() {
        return reminderMessage;
    }

    public OrderReminderVO reminderMessage(String reminderMessage) {
        this.reminderMessage = reminderMessage;
        return this;
    }

    public Boolean getSuccess() {
        return success;
    }

    public OrderReminderVO success(Boolean success) {
        this.success = success;
        return this;
    }
}