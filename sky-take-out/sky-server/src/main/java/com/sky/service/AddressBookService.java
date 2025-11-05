package com.sky.service;

import com.sky.entity.AddressBook;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

/**
 * 地址簿服务接口
 * 提供地址簿相关的业务逻辑方法，包括新增、查询、修改、删除、设置默认地址、导入等
 * 
 * @author sky
 * @since 2024-01-01
 */
public interface AddressBookService {

    /**
     * 查询地址列表
     * 根据条件查询当前用户的地址列表
     * 
     * @param addressBook 地址簿实体对象，作为查询条件，通常包含用户ID
     * @return List<AddressBook> 地址列表
     */
    List<AddressBook> list(AddressBook addressBook);

    /**
     * 新增地址
     * 添加新的收货地址
     * 
     * @param addressBook 地址簿实体对象，包含收货人、手机号、详细地址等信息
     */
    void save(AddressBook addressBook);

    /**
     * 根据ID查询地址
     * 查询指定地址的详细信息
     * 
     * @param id 地址ID
     * @return AddressBook 地址簿实体对象
     */
    AddressBook getById(Long id);

    /**
     * 修改地址
     * 更新地址的基本信息
     * 
     * @param addressBook 地址簿实体对象，必须包含地址ID和要修改的信息
     */
    void update(AddressBook addressBook);

    /**
     * 设置默认地址
     * 将指定地址设置为用户的默认地址，同时取消其他地址的默认状态
     * 
     * @param addressBook 地址簿实体对象，包含地址ID和用户ID
     */
    void setDefault(AddressBook addressBook);

    /**
     * 根据ID删除地址
     * 删除指定的收货地址
     * 
     * @param id 地址ID
     */
    void deleteById(Long id);
    
    /**
     * 从Excel导入地址簿
     * 从Excel文件中批量导入地址簿数据
     * 
     * @param file Excel文件
     * @return int 导入成功的数量
     * @throws IOException 文件读取失败时抛出异常
     */
    int importAddressBooks(MultipartFile file) throws IOException;

}
