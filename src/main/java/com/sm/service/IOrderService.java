package com.sm.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sm.domain.dto.OrderDetailDTO;
import com.sm.domain.dto.OrderFormDTO;
import com.sm.domain.po.Order;
import com.sm.domain.po.OrderDetail;
import com.sm.domain.vo.OrderDetailVo;


import java.util.List;


/**
 * <p>
 *  服务类
 * </p>
 *
 * @author 虎哥
 * @since 2023-05-05
 */
public interface IOrderService extends IService<Order> {

    Long createOrder(OrderFormDTO orderFormDTO);

    void markOrderPaySuccess(Long orderId);

    List<OrderDetailDTO> getItemIdByOrderId(Long orderId);

    List<OrderDetailVo> getOrderLByUserId(Long userId);

    List<OrderDetailDTO> orderDetailItemId(Long orderId);

    boolean updateOrderDetails(Long orderId, Long itemId, Integer is);

    List<OrderDetail> getOrderDetailL(Long orderId);

    Boolean changeOrderStatus(Long orderId, Integer status);

    boolean cancelOrder(Long orderId);
}
