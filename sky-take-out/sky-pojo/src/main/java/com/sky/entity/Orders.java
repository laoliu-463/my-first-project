package com.sky.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单实体类
 * 对应数据库orders表，用于存储订单的基本信息
 * 
 * @author sky
 * @since 2024-01-01
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Orders implements Serializable {

    /**
     * 订单状态：待付款
     */
    public static final Integer PENDING_PAYMENT = 1;
    
    /**
     * 订单状态：待接单
     */
    public static final Integer TO_BE_CONFIRMED = 2;
    
    /**
     * 订单状态：已接单
     */
    public static final Integer CONFIRMED = 3;
    
    /**
     * 订单状态：派送中
     */
    public static final Integer DELIVERY_IN_PROGRESS = 4;
    
    /**
     * 订单状态：已完成
     */
    public static final Integer COMPLETED = 5;
    
    /**
     * 订单状态：已取消
     */
    public static final Integer CANCELLED = 6;

    /**
     * 支付状态：未支付
     */
    public static final Integer UN_PAID = 1;
    
    /**
     * 支付状态：已支付
     */
    public static final Integer PAID = 2;
    
    /**
     * 支付状态：已退款
     */
    public static final Integer REFUND = 3;

    private static final long serialVersionUID = 1L;

    /**
     * 订单ID，主键
     */
    private Long id;

    /**
     * 订单号
     */
    private String orderNumber;

    /**
     * 订单状态，1-待付款，2-待接单，3-已接单，4-派送中，5-已完成，6-已取消
     */
    private Integer status;

    /**
     * 用户ID，关联user表
     */
    private Long userId;

    /**
     * 地址ID，关联address_book表
     */
    private Long addressBookId;

    /**
     * 下单时间
     */
    private LocalDateTime orderTime;

    /**
     * 结账时间（支付完成时间）
     */
    private LocalDateTime checkoutTime;

    /**
     * 支付方式，1-微信，2-支付宝
     */
    private Integer payMethod;

    /**
     * 实收金额
     */
    private BigDecimal amount;

    /**
     * 订单备注
     */
    private String remark;

    /**
     * 用户名
     */
    private String userName;

    /**
     * 手机号
     */
    private String phone;

    /**
     * 收货地址（完整地址字符串）
     */
    private String address;

    /**
     * 收货人姓名
     */
    private String consignee;

    /**
     * 取消原因
     */
    private String cancelReason;

    /**
     * 拒绝原因（商家拒单原因）
     */
    private String rejectionReason;

    /**
     * 取消时间
     */
    private LocalDateTime cancelTime;

    /**
     * 预计送达时间
     */
    private LocalDateTime estimatedDeliveryTime;

    /**
     * 配送状态，1-立即送出，2-选择时间
     */
    private Integer deliveryStatus;

    /**
     * 送达时间
     */
    private LocalDateTime deliveryTime;

    /**
     * 打包费
     */
    private int packAmount;

    /**
     * 餐具数量
     */
    private int tablewareNumber;

    /**
     * 餐具数量状态，1-按餐量提供，0-选择具体数量
     */
    private Integer tablewareStatus;
    
    /**
     * 支付状态，1-未支付，2-已支付，3-退款
     */
    private Integer payStatus;
    
    /**
     * 订单编号（与orderNumber相同，用于兼容）
     */
    private String number;

    // getters and setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getOrderNumber() {
        return orderNumber;
    }

    public void setOrderNumber(String orderNumber) {
        this.orderNumber = orderNumber;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getAddressBookId() {
        return addressBookId;
    }

    public void setAddressBookId(Long addressBookId) {
        this.addressBookId = addressBookId;
    }

    public LocalDateTime getOrderTime() {
        return orderTime;
    }

    public void setOrderTime(LocalDateTime orderTime) {
        this.orderTime = orderTime;
    }

    public LocalDateTime getCheckoutTime() {
        return checkoutTime;
    }

    public void setCheckoutTime(LocalDateTime checkoutTime) {
        this.checkoutTime = checkoutTime;
    }

    public Integer getPayMethod() {
        return payMethod;
    }

    public void setPayMethod(Integer payMethod) {
        this.payMethod = payMethod;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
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

    public String getConsignee() {
        return consignee;
    }

    public void setConsignee(String consignee) {
        this.consignee = consignee;
    }

    public String getCancelReason() {
        return cancelReason;
    }

    public void setCancelReason(String cancelReason) {
        this.cancelReason = cancelReason;
    }

    public String getRejectionReason() {
        return rejectionReason;
    }

    public void setRejectionReason(String rejectionReason) {
        this.rejectionReason = rejectionReason;
    }

    public LocalDateTime getCancelTime() {
        return cancelTime;
    }

    public void setCancelTime(LocalDateTime cancelTime) {
        this.cancelTime = cancelTime;
    }

    public LocalDateTime getEstimatedDeliveryTime() {
        return estimatedDeliveryTime;
    }

    public void setEstimatedDeliveryTime(LocalDateTime estimatedDeliveryTime) {
        this.estimatedDeliveryTime = estimatedDeliveryTime;
    }

    public Integer getDeliveryStatus() {
        return deliveryStatus;
    }

    public void setDeliveryStatus(Integer deliveryStatus) {
        this.deliveryStatus = deliveryStatus;
    }

    public LocalDateTime getDeliveryTime() {
        return deliveryTime;
    }

    public void setDeliveryTime(LocalDateTime deliveryTime) {
        this.deliveryTime = deliveryTime;
    }

    public int getPackAmount() {
        return packAmount;
    }

    public void setPackAmount(int packAmount) {
        this.packAmount = packAmount;
    }

    public int getTablewareNumber() {
        return tablewareNumber;
    }

    public void setTablewareNumber(int tablewareNumber) {
        this.tablewareNumber = tablewareNumber;
    }

    public Integer getTablewareStatus() {
        return tablewareStatus;
    }

    public void setTablewareStatus(Integer tablewareStatus) {
        this.tablewareStatus = tablewareStatus;
    }
    
    public Integer getPayStatus() {
        return payStatus;
    }

    public void setPayStatus(Integer payStatus) {
        this.payStatus = payStatus;
    }
    
    public String getNumber() {
        return number;
    }

    public void setNumber(String number) {
        this.number = number;
    }
}