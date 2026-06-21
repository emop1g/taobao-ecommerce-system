package com.jsy.payment;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@Service
public class SimulationPaymentService implements PaymentService {

    @Override
    public PaymentResult createPayment(String orderId, BigDecimal amount, String description, String openid) {
        Map<String, String> params = new HashMap<>();
        params.put("orderId", orderId);
        params.put("amount", amount.toString());
        params.put("mode", "simulation");

        return PaymentResult.builder()
                .success(true)
                .message("模拟支付下单成功，请在确认支付页面完成支付")
                .payType("simulation")
                .payParams(params)
                .redirectUrl("/checkout?payOrder=" + orderId)
                .build();
    }

    @Override
    public PaymentResult queryPayment(String orderId) {
        return PaymentResult.builder()
                .success(true)
                .message("模拟支付查询：待支付")
                .payType("simulation")
                .build();
    }

    @Override
    public boolean handlePayNotify(Map<String, Object> notifyData, String signature) {
        return true;
    }

    @Override
    public boolean handleRefund(String orderId, BigDecimal amount, String reason) {
        return true;
    }

    @Override
    public String getType() {
        return "simulation";
    }
}
