package com.jsy.payment;

import java.math.BigDecimal;
import java.util.Map;

public interface PaymentService {

    PaymentResult createPayment(String orderId, BigDecimal amount, String description, String openid);

    PaymentResult queryPayment(String orderId);

    boolean handlePayNotify(Map<String, Object> notifyData, String signature);

    boolean handleRefund(String orderId, BigDecimal amount, String reason);

    String getType();
}
