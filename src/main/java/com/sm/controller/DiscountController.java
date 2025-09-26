package com.sm.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sm.domain.po.Discount;
import com.sm.domain.query.DiscountPageQuery;
import com.sm.service.IDiscountService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/discounts")
@RequiredArgsConstructor
public class DiscountController {

    private final IDiscountService discountService;

    @GetMapping("/page")
    public DiscountPageQuery pageDiscount(@RequestParam("pageNo") Long pageNo, @RequestParam("pageSize")Long pageSize,@RequestParam("name")String name){
        LambdaQueryWrapper<Discount> wrapper = new LambdaQueryWrapper<>();
        if (name!=null&&name!=""){
            Long id = Long.valueOf(name);
            wrapper.eq(Discount::getItemId,id);
        }
        Page<Discount> page = new Page<>(pageNo, pageSize);
        Page<Discount> discountPage = discountService.page(page,wrapper);
        return new DiscountPageQuery(discountPage.getTotal(),discountPage.getRecords());
    }
    @GetMapping("/{id}")
    public Integer getDiscountById(@PathVariable("id") Long id){
        return discountService.getDiscountById(id);
    }
    @PutMapping
    public boolean updateDiscount(@RequestBody Discount discount){
        return discountService.updateById(discount);
    }
    @PostMapping
    public boolean addDiscount(@RequestBody Discount discount){
        return discountService.save(discount);
    }
    @DeleteMapping("/{id}")
    public boolean deleteDiscount(@PathVariable("id") Long id) {
        return discountService.removeById(id);
    }
}
