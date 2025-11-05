package com.sky.controller.admin;

import com.sky.constant.RedisConstant;
import com.sky.result.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.*;

/**
 * 店铺管理控制器（管理端）
 * 提供店铺营业状态的管理接口，包括设置营业状态和查询营业状态
 * 使用Redis存储店铺营业状态，提高查询性能
 * 
 * @author sky
 * @since 2024-01-01
 */
@RestController("adminShopController")
@RequestMapping("/admin/shop")
@Api(tags = "店铺管理接口")
@Slf4j
public class ShopController {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    /**
     * 设置店铺营业状态
     * 修改店铺的营业状态，状态信息存储在Redis中
     *
     * @param status 营业状态，1-营业中，0-打烊中
     * @return Result<String> 设置成功
     */
    @PutMapping("/{status}")
    @ApiOperation("设置店铺营业状态")
    public Result<String> setStatus(@PathVariable Integer status) {
        log.info("设置店铺营业状态为：{}", status == 1 ? "营业中" : "打烊中");
        redisTemplate.opsForValue().set(RedisConstant.SHOP_STATUS_KEY, status);
        return Result.success();
    }

    /**
     * 查询店铺营业状态
     * 从Redis中查询店铺的营业状态，如果未设置则默认为营业中
     *
     * @return Result<Integer> 营业状态，1-营业中，0-打烊中
     */
    @GetMapping("/status")
    @ApiOperation("查询店铺营业状态")
    public Result<Integer> getStatus() {
        Integer status = (Integer) redisTemplate.opsForValue().get(RedisConstant.SHOP_STATUS_KEY);
        log.info("查询店铺营业状态：{}", status == null ? "未设置" : (status == 1 ? "营业中" : "打烊中"));
        // 默认为营业中
        status = status == null ? 1 : status;
        return Result.success(status);
    }
}
