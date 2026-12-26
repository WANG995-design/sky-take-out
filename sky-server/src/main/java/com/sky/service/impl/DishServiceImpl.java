package com.sky.service.impl;


import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.sky.constant.MessageConstant;
import com.sky.constant.StatusConstant;
import com.sky.dto.DishDTO;
import com.sky.dto.DishPageQueryDTO;
import com.sky.entity.Dish;
import com.sky.entity.DishFlavor;
import com.sky.exception.DeletionNotAllowedException;
import com.sky.mapper.DishFlavorMapper;
import com.sky.mapper.DishMapper;
import com.sky.result.PageResult;
import com.sky.service.DishService;
import com.sky.vo.DishVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class DishServiceImpl implements DishService {

    @Autowired
    DishFlavorMapper dishFlavorMapper;
    @Autowired
    DishMapper dishMapper;

    @Override
    public PageResult page(DishPageQueryDTO dishPageQueryDTO) {
        PageHelper.startPage(dishPageQueryDTO.getPage(),dishPageQueryDTO.getPageSize());
        Page<Dish> page =  dishMapper.pageQuery(dishPageQueryDTO);
        Long title= page.getTotal();
        List<Dish> records = page.getResult();
        return new PageResult(title,records);
    }

    @Override
    public void save(DishDTO dishDTO) {
        // 由于是两个表连接 所以需要添加一下
        Dish dish = new Dish();
        BeanUtils.copyProperties(dishDTO ,dish);
        dishMapper.save(dish);

        List<DishFlavor> flavors = dishDTO.getFlavors();
        if (flavors != null && !flavors.isEmpty()) {
            flavors.forEach(f -> f.setDishId(dish.getId()));
            dishFlavorMapper.insertBatch(flavors);
    }
}

    @Override
    public void startorstop(Integer status, Long id) {
        // 启用 停用
        Dish dish = dishMapper.getDishById(id);
        dish.setStatus(status);
        dishMapper.update(dish);
    }
    @Transactional
    @Override
    public void delectById(Long id) {

        // 删除dishflower  他是结合
        //
        dishFlavorMapper.deleteByDishId(id);   // delete from dish_flavor where dish_id = ?
        dishMapper.delectById(id);
    }

    @Override
    public void deleteBatch(List<Long> ids) {
        // 1. 起售中的菜品不能删
        for (Long id : ids) {
            Dish dish = dishMapper.getDishById(id);
            if (dish != null && StatusConstant.ENABLE.equals(dish.getStatus())) {
                throw new DeletionNotAllowedException(MessageConstant.DISH_ON_SALE);
            }
        }
        // 2. 先删口味
        dishFlavorMapper.deleteByDishIds(ids);
        // 3. 再删菜品
        dishMapper.deleteByIds(ids);
    }

    @Override
    public void update(DishVO dishDVO) {
        // 修改内容
        Dish dish =  new Dish();
        BeanUtils.copyProperties(dishDVO,dish);
        dishMapper.update(dish);
        Long dishId = dish.getId();
        dishFlavorMapper.deleteByDishId(dishId);

        List<DishFlavor> flavors = dishDVO.getFlavors();
        if (flavors != null && !flavors.isEmpty()) {
            flavors.forEach(f -> f.setDishId(dishId));
            dishFlavorMapper.insertBatch(flavors);
        }
    }

    @Override
    public DishVO getById(Long id) {
        // f
        List<DishFlavor>  list = dishFlavorMapper.getfById(id);

       Dish dish = dishMapper.getDishById(id);
       DishVO dishVO = new DishVO();
       BeanUtils.copyProperties(dish,dishVO);

       dishVO.setFlavors(list);
        return dishVO;
    }

}
