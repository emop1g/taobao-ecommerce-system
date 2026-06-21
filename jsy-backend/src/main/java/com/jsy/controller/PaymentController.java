package com.jsy.controller;

import com.jsy.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/payment")
@RequiredArgsConstructor
public class PaymentController {

    private final OrderService orderService;

    @PostMapping("/notify/wechat")
    public Map<String, String> wechatNotify(HttpServletRequest request, @RequestBody String body) {
        log.info("微信支付回调: {}", body);
        try {
            Map<String, Object> notifyData = new HashMap<>();
            notifyData.put("body", body);
            notifyData.put("nonceStr", request.getHeader("Wechatpay-Nonce"));
            notifyData.put("timeStamp", request.getHeader("Wechatpay-Timestamp"));
            notifyData.put("serial", request.getHeader("Wechatpay-Serial"));
            String signature = request.getHeader("Wechatpay-Signature");

            boolean ok = orderService.handlePaymentNotify("wechat", notifyData, signature);
            if (ok) {
                return Map.of("code", "SUCCESS", "message", "OK");
            }
        } catch (Exception e) {
            log.error("微信支付回调处理异常", e);
        }
        return Map.of("code", "FAIL", "message", "处理失败");
    }

    @PostMapping("/notify/alipay")
    public String alipayNotify(HttpServletRequest request) {
        log.info("支付宝支付回调");
        try {
            Map<String, Object> notifyData = new HashMap<>();
            request.getParameterMap().forEach((k, v) -> notifyData.put(k, v[0]));
            String signature = request.getParameter("sign");

            boolean ok = orderService.handlePaymentNotify("alipay", notifyData, signature);
            if (ok) {
                return "success";
            }
        } catch (Exception e) {
            log.error("支付宝回调处理异常", e);
        }
        return "fail";
    }
}
