package com.sky.service;

import com.sky.dto.DishDTO;
import com.sky.dto.DishPageQueryDTO;
import com.sky.result.PageResult;
import com.sky.vo.DishVO;

import java.util.List;

public interface DishService {


    PageResult page(DishPageQueryDTO dishPageQueryDTOs);

    void save(DishDTO dishDTO);

    void startorstop(Integer status, Long id);

    void delectById(Long id);

    void deleteBatch(List<Long> ids);

    void update(DishVO dishDTO);

    DishVO getById(Long id);
}
