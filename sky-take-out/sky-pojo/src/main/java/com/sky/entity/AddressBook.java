package com.sky.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 地址簿实体类
 * 对应数据库address_book表，用于存储用户的收货地址信息
 * 
 * @author sky
 * @since 2024-01-01
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AddressBook implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 地址ID，主键
     */
    private Long id;

    /**
     * 用户ID，关联user表
     */
    private Long userId;

    /**
     * 收货人姓名
     */
    private String consignee;

    /**
     * 手机号
     */
    private String phone;

    /**
     * 性别，0-女，1-男
     */
    private String sex;

    /**
     * 省级区划编号
     */
    private String provinceCode;

    /**
     * 省级名称
     */
    private String provinceName;

    /**
     * 市级区划编号
     */
    private String cityCode;

    /**
     * 市级名称
     */
    private String cityName;

    /**
     * 区级区划编号
     */
    private String districtCode;

    /**
     * 区级名称
     */
    private String districtName;

    /**
     * 详细地址
     */
    private String detail;

    /**
     * 地址标签，如：家、公司、学校等
     */
    private String label;

    /**
     * 是否默认地址，0-否，1-是
     */
    private Integer isDefault;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;

    /**
     * 创建人ID
     */
    private Long createUser;

    /**
     * 更新人ID
     */
    private Long updateUser;

    /**
     * 是否删除，0-未删除，1-已删除（逻辑删除）
     */
    private Integer isDeleted;
}