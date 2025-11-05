package com.sky.controller.user;

import com.sky.context.BaseContext;
import com.sky.entity.AddressBook;
import com.sky.result.Result;
import com.sky.service.AddressBookService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

/**
 * 用户端地址簿管理控制器
 * 提供用户端地址簿相关的管理接口，包括新增、修改、删除、查询、设置默认地址、批量导入等功能
 * 
 * @author sky
 * @since 2024-01-01
 */
@RestController
@RequestMapping("/user/addressBook")
@Api(tags = "C端地址簿接口")
@Slf4j
public class AddressBookController {

    @Autowired
    private AddressBookService addressBookService;

    /**
     * 查询当前登录用户的所有地址信息
     * 查询当前登录用户的所有收货地址
     *
     * @return Result<List<AddressBook>> 地址列表
     */
    @GetMapping("/list")
    @ApiOperation("查询当前登录用户的所有地址信息")
    public Result<List<AddressBook>> list() {
        AddressBook addressBook = new AddressBook();
        addressBook.setUserId(BaseContext.getCurrentId());
        List<AddressBook> list = addressBookService.list(addressBook);
        return Result.success(list);
    }

    /**
     * 新增地址
     * 创建新的收货地址，自动填充用户ID
     * 自动填充创建时间和更新时间，以及创建人和更新人
     *
     * @param addressBook 地址信息，包含收货人、手机号、详细地址等
     * @return Result<String> 新增成功
     */
    @PostMapping
    @ApiOperation("新增地址")
    public Result<String> save(@RequestBody AddressBook addressBook) {
        addressBookService.save(addressBook);
        return Result.success();
    }

    /**
     * 根据ID查询地址
     * 查询指定地址的详细信息
     *
     * @param id 地址ID
     * @return Result<AddressBook> 地址信息
     */
    @GetMapping("/{id}")
    @ApiOperation("根据id查询地址")
    public Result<AddressBook> getById(@PathVariable Long id) {
        AddressBook addressBook = addressBookService.getById(id);
        return Result.success(addressBook);
    }

    /**
     * 根据ID修改地址
     * 更新地址的基本信息
     * 自动更新更新时间和更新人
     *
     * @param addressBook 地址信息，必须包含地址ID
     * @return Result<String> 修改成功
     */
    @PutMapping
    @ApiOperation("根据id修改地址")
    public Result<String> update(@RequestBody AddressBook addressBook) {
        addressBookService.update(addressBook);
        return Result.success();
    }

    /**
     * 设置默认地址
     * 将指定地址设置为默认地址，同时将其他地址的默认状态取消
     * 用户只能有一个默认地址
     *
     * @param addressBook 地址信息，必须包含地址ID
     * @return Result<String> 设置成功
     */
    @PutMapping("/default")
    @ApiOperation("设置默认地址")
    public Result<String> setDefault(@RequestBody AddressBook addressBook) {
        addressBookService.setDefault(addressBook);
        return Result.success();
    }

    /**
     * 根据ID删除地址
     * 删除指定的收货地址
     *
     * @param id 地址ID
     * @return Result<String> 删除成功
     */
    @DeleteMapping
    @ApiOperation("根据id删除地址")
    public Result<String> deleteById(Long id) {
        addressBookService.deleteById(id);
        return Result.success();
    }

    /**
     * 查询默认地址
     * 查询当前登录用户的默认收货地址
     * 如果用户没有设置默认地址，则返回错误
     *
     * @return Result<AddressBook> 默认地址信息
     */
    @GetMapping("default")
    @ApiOperation("查询默认地址")
    public Result<AddressBook> getDefault() {
        //SQL:select * from address_book where user_id = ? and is_default = 1
        AddressBook addressBook = new AddressBook();
        addressBook.setIsDefault(1);
        addressBook.setUserId(BaseContext.getCurrentId());
        List<AddressBook> list = addressBookService.list(addressBook);

        if (list != null && list.size() == 1) {
            return Result.success(list.get(0));
        }

        return Result.error("没有查询到默认地址");
    }
    
    /**
     * 批量导入地址簿
     * 从Excel文件批量导入地址数据
     * 支持地址基本信息的导入，包括收货人、手机号、详细地址等
     *
     * @param file Excel文件，包含地址数据
     * @return Result<String> 导入结果，包含导入成功的记录数
     * @throws IOException 文件读取失败
     */
    @PostMapping("/import")
    @ApiOperation("批量导入地址簿")
    public Result<String> importAddressBooks(MultipartFile file) {
        log.info("批量导入地址簿: {}", file.getOriginalFilename());
        try {
            int count = addressBookService.importAddressBooks(file);
            return Result.success("成功导入" + count + "条地址数据");
        } catch (IOException e) {
            log.error("导入地址簿失败: {}", e.getMessage());
            return Result.error("导入失败：" + e.getMessage());
        }
    }

}
