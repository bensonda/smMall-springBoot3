package com.sm.controller;


import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import com.sm.common.domain.PageDTO;
import com.sm.common.domain.PageQuery;
import com.sm.common.utils.BeanUtils;
import com.sm.common.utils.UserContext;
import com.sm.domain.dto.OrderDetailDTO;
import com.sm.domain.dto.OrderFormDTO;
import com.sm.domain.po.Order;
import com.sm.domain.po.OrderDetail;
import com.sm.domain.vo.OrderAllVo;
import com.sm.domain.vo.OrderDetailVo;
import com.sm.domain.vo.OrderVO;
import com.sm.domain.vo.Ordermin;
import com.sm.service.IOrderDetailService;
import com.sm.service.IOrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.apache.ibatis.annotations.Param;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@Tag(name = "订单管理接口")
@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {
    private final IOrderService orderService;
    private final IOrderDetailService orderDetailService;

    @Operation(summary = "根据id查询订单")
    @GetMapping("/{id}")
    public OrderVO queryOrderById(@Param("订单id")@PathVariable("id") Long orderId) {
        return BeanUtils.copyBean(orderService.getById(orderId), OrderVO.class);
    }
    @GetMapping("/page")
    public PageDTO<OrderAllVo> queryOrderByPage(PageQuery query,@RequestParam("name")String sid) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        if (sid != null&&sid!=""){
            Long id = Long.valueOf(sid);
            wrapper.eq(Order::getId, id).or().eq(Order::getUserId,id);
        }
        // 1.分页查询
        Page<Order> result = orderService.page(query.toMpPage("update_time", false),wrapper);
        PageDTO<OrderAllVo> dto = PageDTO.of(result, OrderAllVo.class);
        for (OrderAllVo orderAllVo : dto.getList()) {
            List<OrderDetail> list = orderDetailService.list(
                    new LambdaQueryWrapper<OrderDetail>().eq(OrderDetail::getOrderId, orderAllVo.getId()));
            orderAllVo.setItems(BeanUtils.copyList(list, Ordermin.class));
        }
        // 2.封装并返回
        return dto;
    }
    @GetMapping("/pageid")
    public PageDTO<OrderDetailVo> queryOrderByPageAndId(PageQuery query,@RequestParam("name")String name) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<Order>().eq(Order::getUserId, UserContext.getUser());
        if(name.matches("\\d+")){
            wrapper.eq(Order::getId, Long.valueOf(name));
        }
        // 1.分页查询
        Page<Order> result = orderService.page(query.toMpPage("update_time", false),wrapper);
        PageDTO<Order> dto = PageDTO.of(result, Order.class);
        ArrayList<OrderDetailVo> ans = new ArrayList<>();
        PageDTO<OrderDetailVo> res = PageDTO.of(result, OrderDetailVo.class);
        for (Order o : dto.getList()) {
            List<OrderDetail> orderDetails = orderDetailService.list(new LambdaQueryWrapper<OrderDetail>().eq(OrderDetail::getOrderId, o.getId()));
            OrderDetailVo detailVo = new OrderDetailVo();
            detailVo.setOrderId(o.getId());
            detailVo.setStatus(o.getStatus());
            detailVo.setList(orderDetails);
            ans.add(detailVo);
        }
        res.setList(ans);
        // 2.封装并返回
        return res;
    }

    @Operation(summary = "创建订单")
    @PostMapping
    public Long createOrder(@RequestBody OrderFormDTO orderFormDTO){
        return orderService.createOrder(orderFormDTO);
    }
    @PutMapping("/change/")
    public Boolean changeOrderStatus(@RequestParam("orderId") Long orderId,
                                     @RequestParam("status") Integer status){
        return orderService.changeOrderStatus(orderId,status);
    }
    @Operation(summary = "标记订单已支付")
    @Parameter(name = "orderId", description = "订单id", example = "path")
    @PutMapping("/{orderId}")
    public void markOrderPaySuccess(@PathVariable("orderId") Long orderId) {
        orderService.markOrderPaySuccess(orderId);
    }

    @GetMapping("/detail/{id}")
    public List<OrderDetailDTO> orderDetailItemId(@PathVariable("id") Long orderId){
        return orderService.orderDetailItemId(orderId);
    }
    @GetMapping("/user/{userId}")
    public List<OrderDetailVo> getByUserId(@PathVariable("userId") Long userId){
        return orderService.getOrderLByUserId(userId);
    }

    @GetMapping("/orderdetail/{id}")
    public List<OrderDetail> getOrderDetailL(@PathVariable("id")Long orderId){
        return orderService.getOrderDetailL(orderId);
    }
    @PostMapping("/orderdetail")
    public boolean updateOrderDetails(@RequestParam("orderId") Long orderId,@RequestParam("itemId") Long itemId,
                                      @RequestParam("is") Integer is){
        return orderService.updateOrderDetails(orderId,itemId,is);
    }
    @DeleteMapping("/{id}")
    public boolean delete(@PathVariable("id")Long id){
        return orderService.removeById(id);
    }

    @PutMapping("/cancel/")
    public boolean cancel(@RequestParam("orderId")Long orderId){
        return orderService.cancelOrder(orderId);
    }
}
