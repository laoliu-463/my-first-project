package com.sky.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单提交数据传输对象
 * 用于接收用户下单时的订单信息
 * 
 * @author sky
 * @since 2024-01-01
 */
@Data
@ApiModel(description = "用户下单DTO")
public class OrdersSubmitDTO implements Serializable {

    /**
     * 收货人姓名
     */
    @ApiModelProperty("收货人")
    private String consignee;

    /**
     * 手机号
     */
    @ApiModelProperty("手机号")
    private String phone;

    /**
     * 收货地址（完整地址字符串）
     */
    @ApiModelProperty("地址")
    private String address;

    /**
     * 订单备注
     */
    @ApiModelProperty("备注")
    private String remark;

    /**
     * 付款方式，1-微信，2-支付宝
     */
    @ApiModelProperty("付款方式")
    private Integer payMethod;
    
    /**
     * 地址簿ID，关联address_book表
     */
    @ApiModelProperty("地址簿id")
    private Long addressBookId;
    
    /**
     * 配送状态，1-立即配送，0-选择具体时间
     */
    @ApiModelProperty("配送状态：1立即配送 0选择具体时间")
    private Integer deliveryStatus;
    
    /**
     * 预计送达时间
     */
    @ApiModelProperty("预计送达时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime estimatedDeliveryTime;
    
    /**
     * 打包费
     */
    @ApiModelProperty("打包费")
    private Integer packAmount;
    
    /**
     * 餐具数量
     */
    @ApiModelProperty("餐具数量")
    private Integer tablewareNumber;
    
    /**
     * 餐具状态，1-按餐量提供，0-选择具体数量
     */
    @ApiModelProperty("餐具状态：1按餐量提供 0选择具体数量")
    private Integer tablewareStatus;

    public String getConsignee() {
        return consignee;
    }

    public void setConsignee(String consignee) {
        this.consignee = consignee;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public Integer getPayMethod() {
        return payMethod;
    }

    public void setPayMethod(Integer payMethod) {
        this.payMethod = payMethod;
    }
    
    public Long getAddressBookId() {
        return addressBookId;
    }

    public void setAddressBookId(Long addressBookId) {
        this.addressBookId = addressBookId;
    }
    
    public Integer getDeliveryStatus() {
        return deliveryStatus;
    }

    public void setDeliveryStatus(Integer deliveryStatus) {
        this.deliveryStatus = deliveryStatus;
    }

    public LocalDateTime getEstimatedDeliveryTime() {
        return estimatedDeliveryTime;
    }

    public void setEstimatedDeliveryTime(LocalDateTime estimatedDeliveryTime) {
        this.estimatedDeliveryTime = estimatedDeliveryTime;
    }

    public Integer getPackAmount() {
        return packAmount;
    }

    public void setPackAmount(Integer packAmount) {
        this.packAmount = packAmount;
    }

    public Integer getTablewareNumber() {
        return tablewareNumber;
    }

    public void setTablewareNumber(Integer tablewareNumber) {
        this.tablewareNumber = tablewareNumber;
    }

    public Integer getTablewareStatus() {
        return tablewareStatus;
    }

    public void setTablewareStatus(Integer tablewareStatus) {
        this.tablewareStatus = tablewareStatus;
    }
}