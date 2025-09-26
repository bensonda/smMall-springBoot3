package com.sm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sm.domain.po.PayOrder;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;


/**
 * <p>
 * 支付订单 Mapper 接口
 * </p>
 *
 * @author 虎哥
 * @since 2023-05-16
 */
@Mapper
public interface PayOrderMapper extends BaseMapper<PayOrder> {
    @Update("UPDATE pay_order SET status = 2 WHERE id = #{id} AND status != 3 ")
    boolean changePay(@Param("id") Long id);

}
