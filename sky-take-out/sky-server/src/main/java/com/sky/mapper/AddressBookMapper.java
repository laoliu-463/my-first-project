package com.sky.mapper;

import com.sky.entity.AddressBook;
import org.apache.ibatis.annotations.*;
import java.util.List;

/**
 * 地址簿数据访问层接口
 * 提供地址簿相关的数据库操作方法，包括查询、新增、修改、删除等
 * 
 * @author sky
 * @since 2024-01-01
 */
@Mapper
public interface AddressBookMapper {

    /**
     * 条件查询地址列表
     * 根据条件查询地址列表，支持按用户ID、是否默认等条件查询
     *
     * @param addressBook 查询条件，包含用户ID、是否默认等
     * @return List<AddressBook> 地址列表
     */
    List<AddressBook> list(AddressBook addressBook);

    /**
     * 新增地址
     * 插入新的收货地址记录
     *
     * @param addressBook 地址信息，包含用户ID、收货人、手机号、详细地址等
     */
    @Insert("insert into address_book" +
            "        (user_id, consignee, phone, sex, province_code, province_name, city_code, city_name, district_code," +
            "         district_name, detail, label, is_default)" +
            "        values (#{userId}, #{consignee}, #{phone}, #{sex}, #{provinceCode}, #{provinceName}, #{cityCode}, #{cityName}," +
            "                #{districtCode}, #{districtName}, #{detail}, #{label}, #{isDefault})")
    void insert(AddressBook addressBook);

    /**
     * 根据ID查询地址
     * 查询指定地址的详细信息
     *
     * @param id 地址ID
     * @return AddressBook 地址信息，如果不存在返回null
     */
    @Select("select * from address_book where id = #{id}")
    AddressBook getById(Long id);

    /**
     * 根据ID修改地址
     * 更新地址的基本信息
     *
     * @param addressBook 地址信息，必须包含地址ID
     */
    void update(AddressBook addressBook);

    /**
     * 根据用户ID修改是否默认地址
     * 批量更新指定用户的所有地址的默认状态，用于设置默认地址
     *
     * @param addressBook 地址信息，包含用户ID和是否默认状态
     */
    @Update("update address_book set is_default = #{isDefault} where user_id = #{userId}")
    void updateIsDefaultByUserId(AddressBook addressBook);

    /**
     * 根据ID删除地址
     * 删除指定的收货地址记录
     *
     * @param id 地址ID
     */
    @Delete("delete from address_book where id = #{id}")
    void deleteById(Long id);
    
    /**
     * 批量插入地址
     * 批量插入地址记录，用于Excel导入等场景
     *
     * @param addressBooks 地址列表
     */
    void insertBatch(List<AddressBook> addressBooks);

}






















