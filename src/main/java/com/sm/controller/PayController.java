package com.sm.controller;


import com.alipay.api.AlipayApiException;
import com.sm.common.exception.BizIllegalException;
import com.sm.common.utils.BeanUtils;
import com.sm.config.AlipayTemplate;
import com.sm.domain.dto.PayApplyDTO;
import com.sm.domain.dto.PayOrderFormDTO;
import com.sm.domain.po.Order;
import com.sm.domain.vo.PayOrderVO;
import com.sm.enums.PayType;
import com.sm.service.IPayOrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "支付相关接口")
@RestController
@RequestMapping("pay-orders")
@RequiredArgsConstructor
public class PayController {

    private final IPayOrderService payOrderService;

    private final AlipayTemplate payTemplate;

    @Operation(summary = "查询支付单")
    @GetMapping
    public List<PayOrderVO> queryPayOrders(){
        return BeanUtils.copyList(payOrderService.list(), PayOrderVO.class);
    }

    @PostMapping(value = "/alipay",produces = "text/html")
    public String aliPay(@RequestBody PayApplyDTO applyDTO) throws AlipayApiException {
        Order order = new Order();
        order.setId(applyDTO.getBizOrderNo());
        order.setTotalFee(applyDTO.getAmount());
        return payTemplate.pay(order);
    }

    @Operation(summary = "生成支付单")
    @PostMapping
    public String applyPayOrder(@RequestBody PayApplyDTO applyDTO){
        if(!PayType.BALANCE.equalsValue(applyDTO.getPayType())){
            // 目前只支持余额支付
            throw new BizIllegalException("抱歉，目前只支持余额支付");
        }
        return payOrderService.applyPayOrder(applyDTO);
    }

    @Operation(summary = "尝试基于用户余额支付")
    @Parameter(description = "支付单id", name = "id")
    @PostMapping("/{id}")
    public void tryPayOrderByBalance(@PathVariable("id") Long id, @RequestBody PayOrderFormDTO payOrderFormDTO){
        payOrderFormDTO.setId(id);
        payOrderService.tryPayOrderByBalance(payOrderFormDTO);
    }

    @GetMapping("/{id}")
    public Long OrderIdByPayId(@PathVariable("id") Long id){
        return payOrderService.OrderIdByPayId(id);
    }
}
