package com.sky.controller.admin;

import com.github.pagehelper.Page;
import com.sky.dto.DishDTO;
import com.sky.dto.DishPageQueryDTO;
import com.sky.entity.Category;
import com.sky.entity.Dish;
import com.sky.result.PageResult;
import com.sky.result.Result;
import com.sky.service.CategoryService;
import com.sky.service.DishService;
import com.sky.vo.DishVO;
import io.swagger.annotations.Api;
import io.swagger.models.auth.In;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin/dish")
@Slf4j
@Api("菜品相关接口")
public class DishController {

    @Autowired
    private DishService dishService;

    @Autowired
    private CategoryService categoryService;
    @GetMapping("/list")
    public Result<List<Category>> getTypeById(Integer type ){
        // tong guo id cha xun 所有的信息 是list 结合

        List<Category>  list = categoryService.getTypeById(type);

        return Result.success(list);
    }

    @PostMapping
    public Result save(@RequestBody DishDTO dishDTO){
        // 新增菜品
        dishService.save(dishDTO);

        return  Result.success();
    }
    @PostMapping("/status/{status}")
    public Result startorstop(@PathVariable Integer status, Long id){
        dishService.startorstop(status,id);
        return Result.success();
    }

    @GetMapping("/page")
    public Result<PageResult> page(DishPageQueryDTO dishPageQueryDTO){
      PageResult page =  dishService.page(dishPageQueryDTO);
        return Result.success(page) ;
    }

    @DeleteMapping
    public Result delete(@RequestParam List<Long> ids) {
        dishService.deleteBatch(ids);
        return Result.success();
    }

    @GetMapping("/{id}")
    public  Result<DishVO> getDishById(@PathVariable Long id ){

       DishVO dishVO = dishService.getById(id);

       return Result.success(dishVO);
    }

    @PutMapping
    public  Result updateDish(@RequestBody DishVO dishDVO){

       dishService.update(dishDVO);

        return Result.success();
    }
}
