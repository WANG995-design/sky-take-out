package com.sky.service.impl;

import com.alibaba.druid.support.json.JSONUtils;
import com.github.xiaoymin.knife4j.core.util.StrUtil;
import com.sky.service.ShopService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class ShopServiceImpl implements ShopService {

    @Autowired
    private StringRedisTemplate stringRedisTemplate;
    @Override
    public void setStatus(Integer status) {


        // 查询自身状态，先存入数据库
        // 将自身状态设置到redis中
        stringRedisTemplate.opsForValue().set("shop:status",status.toString());

        log.info("设置状态：{}",status);

    }

    @Override
    public Integer getStatus(Integer status) {

        String statuss = stringRedisTemplate.opsForValue().get("shop:status");
        if (statuss == null) {
            return null;
        }
        log.info("获取状态：{}",statuss);
        return Integer.valueOf(statuss);

    }
}
