package com.sm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sm.domain.po.Order;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;


/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author 虎哥
 * @since 2023-05-05
 */
@Mapper
public interface OrderMapper extends BaseMapper<Order> {

    @Update("UPDATE `order` JOIN pay_order ON `order`.id = pay_order.biz_order_no  SET `order`.status = 5 WHERE pay_order.id=#{l}")
    void changeStatus(@Param("l")Long l);
}
