package com.sm.domain.vo;


import com.sm.domain.po.OrderDetail;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
public class OrderDetailVo implements Serializable {
    /**
     * 订单id
     */
    private Long orderId;

    private Integer status;

    private List<OrderDetail> list;
}
