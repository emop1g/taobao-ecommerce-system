package com.jsy.controller.h5;

import com.jsy.common.Result;
import com.jsy.payment.PaymentResult;
import com.jsy.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/h5/order")
@RequiredArgsConstructor
public class H5OrderController {

    private final OrderService orderService;

    @GetMapping("/my/{uid}")
    public Result<?> myOrders(@PathVariable Integer uid) {
        return orderService.myOrders(uid);
    }

    @PostMapping("/create")
    public Result<?> create(@RequestBody Map<String, Object> body) {
        Integer couponId = body.get("couponId") != null ? (Integer) body.get("couponId") : 0;
        return orderService.create(
                (Integer) body.get("uid"),
                (String) body.get("cartIds"),
                (String) body.get("address"),
                couponId);
    }

    @PostMapping("/prepay")
    public Result<?> prepay(@RequestBody Map<String, Object> body) {
        String orderId = (String) body.get("orderId");
        String payType = (String) body.getOrDefault("payType", null);
        PaymentResult result = orderService.createPayment(orderId, payType);
        if (result.isSuccess()) {
            return Result.ok(result);
        }
        return Result.error(result.getMessage());
    }

    @PostMapping("/pay")
    public Result<?> pay(@RequestBody Map<String, String> body) {
        return orderService.pay(body.get("orderId"));
    }

    @PostMapping("/refund")
    public Result<?> refund(@RequestBody Map<String, String> body) {
        return orderService.handleRefund(body.get("orderId"));
    }

    @PostMapping("/confirm")
    public Result<?> confirm(@RequestBody Map<String, String> body) {
        return orderService.confirmReceive(body.get("orderId"));
    }
}
