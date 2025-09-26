package com.sm.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

import com.sm.domain.po.Order;
import com.sm.domain.po.OrderDetail;
import com.sm.domain.vo.AnalyVo;
import com.sm.service.IOrderDetailService;
import com.sm.service.IOrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/analys")
@RequiredArgsConstructor
public class AnalyController {

    private final IOrderService orderService;

    private final IOrderDetailService orderDetailService;

    @GetMapping("/time")
    public AnalyVo getAnalyByTime(@RequestParam("start")String startTime, @RequestParam("end") String endTime){
        List<Order> list = orderService.list(new LambdaQueryWrapper<Order>().between(Order::getEndTime, startTime, endTime));
        ArrayList<Long> ids = new ArrayList<>();
        for (Order order : list){
            ids.add(order.getId());
        }
        if (ids.isEmpty()){
            return new AnalyVo(new ArrayList<>());
        }
        HashMap<String, Integer> map = new HashMap<>();
        for (OrderDetail orderDetail : orderDetailService.list(new LambdaQueryWrapper<OrderDetail>().in(OrderDetail::getOrderId,ids))) {
            map.merge(orderDetail.getName(),1,Integer::sum);
        }
        ArrayList<List<String>> ans = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : map.entrySet()) {
            ArrayList<String> strings = new ArrayList<>();
            strings.add(entry.getKey());
            strings.add(String.valueOf(entry.getValue()));
            ans.add(strings);
        }
        ans.sort((a,b)->{
            int i = Integer.parseInt(a.get(1));
            int j = Integer.parseInt(b.get(1));
            return j-i;
        });
        return new AnalyVo(ans.subList(0,Math.min(ans.size(),10)));
    }

}
