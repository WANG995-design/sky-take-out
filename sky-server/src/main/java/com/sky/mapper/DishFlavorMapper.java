package com.sky.mapper;

import com.sky.entity.DishFlavor;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface DishFlavorMapper {

    /**
     * 批量插入菜品口味
     */
    void insertBatch(@Param("flavors") List<DishFlavor> flavors);

    /**
     * 根据菜品id删除口味
     */
    void deleteByDishId(Long dishId);

    /**
     * 根据菜品id集合批量删除口味
     */
    void deleteByDishIds(@Param("ids") List<Long> ids);

    /**
     * 根据菜品id查询口味（修改菜品时的数据回显）
     */
    List<DishFlavor> getfById(Long id);
}
