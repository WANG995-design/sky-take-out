package com.sky.controller.admin;

import com.sky.result.Result;
import com.sky.service.ShopService;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.*;

@RestController
@Slf4j
@RequestMapping("/admin/shop")
@Api(tags = "店铺相关接口")
public class ShopController {

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Autowired
    private ShopService shopservice;


    @PutMapping("/{status}")
    public Result setStatus(@PathVariable Integer status){

        shopservice.setStatus(status);

        return Result.success(status);
    }

    @GetMapping("status")
    public Result<Integer> getStatus(Integer status){
        Integer status1 = shopservice.getStatus(status);
        return Result.success(status1);
    }
}
