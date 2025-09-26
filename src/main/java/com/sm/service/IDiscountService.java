package com.sm.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sm.domain.po.Discount;


public interface IDiscountService extends IService<Discount> {
    Integer getDiscountById(Long id);
}
