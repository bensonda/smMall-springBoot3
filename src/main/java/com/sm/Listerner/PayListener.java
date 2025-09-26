package com.sm.Listerner;


import com.sm.mapper.ItemMapper;
import com.sm.mapper.OrderMapper;
import com.sm.mapper.PayOrderMapper;
import com.sm.service.IItemService;
import com.sm.service.IPayOrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
@RequiredArgsConstructor
public class PayListener {
    private final PayOrderMapper payOrderMapper;
    @Lazy
    private final IItemService itemService;


    private final OrderMapper orderMapper;

    private final IPayOrderService payOrderService;

    @RabbitListener(queues = "payQueue")
    
    public void change(Message message){
        //超时订单也发消息错误
        String string = new String(message.getBody());
        Long l = Long.valueOf(string);
        try {
            boolean b = payOrderMapper.changePay(l);
            if (b){
                orderMapper.changeStatus(l);
                Long orderId = payOrderService.OrderIdByPayId(l);
                itemService.reStock(orderId);
            }
        } catch (Exception e) {
            throw new RuntimeException();
        }
    }
}

