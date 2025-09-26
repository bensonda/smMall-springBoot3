package com.sm.config;

import com.alipay.api.AlipayApiException;
import com.alipay.api.AlipayClient;
import com.alipay.api.DefaultAlipayClient;
import com.alipay.api.request.AlipayTradePagePayRequest;
import com.sm.domain.po.Order;
import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@ConfigurationProperties(prefix = "alipay")
@Component
@Data
public class AlipayTemplate {

    @Value("{alipay.appId}")
    public String appId;

    @Value("{alipay.merchantPrivateKey}")
    public String merchantPrivateKey;

    @Value("{alipay.alipayPublicKey}")
    public String alipayPublicKey;

    @Value("{alipay.notifyUrl}")
    public String notifyUrl;

    @Value("{alipay.returnUrl}")
    public String returnUrl;

    @Value("{alipay.signType}")
    public String signType;

    @Value("{alipay.charset}")
    public String charset;

    private String timeout = "30m";

    @Value("{alipay.gatewayUrl}")
    public String gatewayUrl;

    public String pay(Order order) throws AlipayApiException {
        AlipayClient alipayClient = new DefaultAlipayClient(gatewayUrl, appId, merchantPrivateKey,
                "json", charset, alipayPublicKey, signType);
        AlipayTradePagePayRequest alipayRequest = new AlipayTradePagePayRequest();
        alipayRequest.setReturnUrl(returnUrl);
        alipayRequest.setNotifyUrl(notifyUrl);

        Long id = order.getId();
        Long interfaceInfoId = 2088721067900916L;
        Integer money = order.getTotalFee();
        String paymentMethod = "支付宝";
        alipayRequest.setBizContent(" {\"out_trade_no\":\"" + id + "\","
                + "\"total_amount\":\"" + money + "\","
                + "\"subject\":\"" + interfaceInfoId
                + "\","
                + "\"body\":\"" + paymentMethod + "\","
                +
                "\"timeout_express\":\"" + timeout + "\","
                +
                "\"product_code\":\"FAST_INSTANT_TRADE_PAY\"}");
        String result = alipayClient.pageExecute(alipayRequest).getBody();
        return result;
    }
}
