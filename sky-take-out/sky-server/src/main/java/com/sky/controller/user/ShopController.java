package com.sky.controller.user;

import com.sky.constant.RedisConstant;
import com.sky.result.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 用户端店铺管理控制器
 * 提供用户端店铺营业状态查询接口，用于小程序展示店铺营业状态
 * 从Redis中查询店铺营业状态
 * 
 * @author sky
 * @since 2024-01-01
 */
@RestController("userShopController")
@RequestMapping("/user/shop")
@Api(tags = "C端-店铺管理接口")
@Slf4j
public class ShopController {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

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
        log.info("用户端查询店铺营业状态：{}", status == null ? "未设置" : (status == 1 ? "营业中" : "打烊中"));
        // 默认为营业中
        status = status == null ? 1 : status;
        return Result.success(status);
    }
}
