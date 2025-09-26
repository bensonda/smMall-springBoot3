package com.sm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sm.domain.po.Discount;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface DiscountMapper extends BaseMapper<Discount> {
}
