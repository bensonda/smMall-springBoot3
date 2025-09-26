package com.sm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sm.domain.po.Discount;
import com.sm.mapper.DiscountMapper;
import com.sm.service.IDiscountService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class DiscountServiceImpl extends ServiceImpl<DiscountMapper, Discount> implements IDiscountService {

    @Override
    public Integer getDiscountById(Long id) {
        Discount one = getOne(new LambdaQueryWrapper<Discount>().eq(Discount::getItemId, id));
        if (one!=null){
            if (one.getBgTime().isBefore(LocalDateTime.now()) && one.getEdTime().isAfter(LocalDateTime.now())){
                return Integer.parseInt(one.getPow());
            }
        }
        return 0;
    }
}
