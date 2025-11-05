package com.sky.service.impl;

import com.sky.context.BaseContext;
import com.sky.entity.AddressBook;
import com.sky.exception.BaseException;
import com.sky.mapper.AddressBookMapper;
import com.sky.service.AddressBookService;
import com.sky.utils.ExcelUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 地址簿服务实现类
 * 提供地址簿相关的业务逻辑处理，包括新增、修改、删除、查询、设置默认地址、批量导入等功能
 * 
 * @author sky
 * @since 2024-01-01
 */
@Service
@Slf4j
public class AddressBookServiceImpl implements AddressBookService {
    @Autowired
    private AddressBookMapper addressBookMapper;

    /**
     * 条件查询地址列表
     * 根据条件查询地址列表，支持按用户ID、是否默认等条件查询
     *
     * @param addressBook 查询条件，包含用户ID、是否默认等
     * @return List<AddressBook> 地址列表
     */
    public List<AddressBook> list(AddressBook addressBook) {
        return addressBookMapper.list(addressBook);
    }

    /**
     * 新增地址
     * 创建新的收货地址，自动填充用户ID，默认状态为非默认地址
     * 自动填充创建时间和更新时间，以及创建人和更新人
     *
     * @param addressBook 地址信息，包含收货人、手机号、详细地址等
     */
    public void save(AddressBook addressBook) {
        addressBook.setUserId(BaseContext.getCurrentId());
        addressBook.setIsDefault(0);
        addressBookMapper.insert(addressBook);
    }

    /**
     * 根据ID查询地址
     * 查询指定地址的详细信息
     *
     * @param id 地址ID
     * @return AddressBook 地址信息，如果不存在返回null
     */
    public AddressBook getById(Long id) {
        AddressBook addressBook = addressBookMapper.getById(id);
        return addressBook;
    }

    /**
     * 根据ID修改地址
     * 更新地址的基本信息
     * 自动更新更新时间和更新人
     *
     * @param addressBook 地址信息，必须包含地址ID
     */
    public void update(AddressBook addressBook) {
        addressBookMapper.update(addressBook);
    }

    /**
     * 设置默认地址
     * 将指定地址设置为默认地址，同时将其他地址的默认状态取消
     * 用户只能有一个默认地址
     *
     * @param addressBook 地址信息，必须包含地址ID
     */
    @Transactional
    public void setDefault(AddressBook addressBook) {
        //1、将当前用户的所有地址修改为非默认地址 update address_book set is_default = ? where user_id = ?
        addressBook.setIsDefault(0);
        addressBook.setUserId(BaseContext.getCurrentId());
        addressBookMapper.updateIsDefaultByUserId(addressBook);

        //2、将当前地址改为默认地址 update address_book set is_default = ? where id = ?
        addressBook.setIsDefault(1);
        addressBookMapper.update(addressBook);
    }

    /**
     * 根据ID删除地址
     * 删除指定的收货地址
     *
     * @param id 地址ID
     */
    public void deleteById(Long id) {
        addressBookMapper.deleteById(id);
    }
    
    /**
     * 从Excel文件批量导入地址簿
     * 读取Excel文件中的地址数据，批量插入到数据库
     * 支持地址基本信息的导入，包括收货人、手机号、详细地址、省市区信息等
     * 数据校验：必填字段校验、手机号格式校验等
     *
     * @param file Excel文件，必须是.xlsx或.xls格式
     * @return int 导入成功的地址数量
     * @throws IOException 文件读取失败
     * @throws BaseException Excel文件格式错误或数据校验失败
     */
    @Transactional
    public int importAddressBooks(MultipartFile file) throws IOException {
        log.info("开始导入地址簿，文件名：{}", file.getOriginalFilename());
        
        // 1. 验证文件类型
        String filename = file.getOriginalFilename();
        if (filename == null || (!filename.endsWith(".xlsx") && !filename.endsWith(".xls"))) {
            throw new BaseException("文件格式错误，请上传Excel文件（.xlsx或.xls）");
        }
        
        // 2. 读取Excel数据
        List<Map<String, String>> dataList = ExcelUtil.readExcel(file.getInputStream(), 0, 1);
        
        if (dataList == null || dataList.isEmpty()) {
            throw new BaseException("Excel文件为空或格式错误");
        }
        
        // 3. 获取当前用户ID
        Long userId = BaseContext.getCurrentId();
        
        // 4. 转换为AddressBook对象列表
        List<AddressBook> addressBooks = new ArrayList<>();
        int rowNumber = 2; // 从第2行开始（第1行是标题）
        
        for (Map<String, String> row : dataList) {
            try {
                // 验证必填字段
                String consignee = row.get("收货人");
                String phone = row.get("手机号");
                
                if (consignee == null || consignee.trim().isEmpty()) {
                    log.warn("第{}行：收货人为空，跳过", rowNumber);
                    rowNumber++;
                    continue;
                }
                
                if (phone == null || phone.trim().isEmpty()) {
                    log.warn("第{}行：手机号为空，跳过", rowNumber);
                    rowNumber++;
                    continue;
                }
                
                // 验证手机号格式（简单验证）
                if (!phone.matches("^1[3-9]\\d{9}$")) {
                    log.warn("第{}行：手机号格式错误：{}，跳过", rowNumber, phone);
                    rowNumber++;
                    continue;
                }
                
                // 构建AddressBook对象
                AddressBook addressBook = new AddressBook();
                addressBook.setUserId(userId);
                addressBook.setConsignee(consignee.trim());
                addressBook.setPhone(phone.trim());
                
                // 性别：0女 1男
                String sex = row.get("性别");
                if (sex != null && !sex.trim().isEmpty()) {
                    if ("男".equals(sex.trim())) {
                        addressBook.setSex("1");
                    } else if ("女".equals(sex.trim())) {
                        addressBook.setSex("0");
                    } else {
                        addressBook.setSex(sex.trim());
                    }
                } else {
                    addressBook.setSex("1"); // 默认男
                }
                
                // 省市区信息
                addressBook.setProvinceCode(row.get("省级区划编号"));
                addressBook.setProvinceName(row.get("省级名称"));
                addressBook.setCityCode(row.get("市级区划编号"));
                addressBook.setCityName(row.get("市级名称"));
                addressBook.setDistrictCode(row.get("区级区划编号"));
                addressBook.setDistrictName(row.get("区级名称"));
                
                // 详细地址
                String detail = row.get("详细地址");
                if (detail != null && !detail.trim().isEmpty()) {
                    addressBook.setDetail(detail.trim());
                } else {
                    addressBook.setDetail("");
                }
                
                // 标签
                String label = row.get("标签");
                if (label != null && !label.trim().isEmpty()) {
                    addressBook.setLabel(label.trim());
                } else {
                    addressBook.setLabel("家");
                }
                
                // 是否默认：0否 1是
                String isDefaultStr = row.get("是否默认");
                if (isDefaultStr != null && ("是".equals(isDefaultStr.trim()) || "1".equals(isDefaultStr.trim()))) {
                    addressBook.setIsDefault(1);
                } else {
                    addressBook.setIsDefault(0);
                }
                
                addressBooks.add(addressBook);
                
            } catch (Exception e) {
                log.error("第{}行数据处理失败：{}", rowNumber, e.getMessage(), e);
            }
            
            rowNumber++;
        }
        
        // 5. 批量插入数据库
        if (addressBooks.isEmpty()) {
            throw new BaseException("没有有效的地址数据可导入");
        }
        
        addressBookMapper.insertBatch(addressBooks);
        
        log.info("地址簿导入成功，共导入{}条数据", addressBooks.size());
        return addressBooks.size();
    }

}






















