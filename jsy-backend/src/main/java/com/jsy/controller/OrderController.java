package com.jsy.controller;

import com.jsy.common.Result;
import com.jsy.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin/order")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @GetMapping("/list")
    public Result<?> list(@RequestParam(defaultValue = "1") int page, @RequestParam(defaultValue = "10") int limit) {
        return orderService.list(page, limit);
    }

    @GetMapping("/{orderId}")
    public Result<?> detail(@PathVariable String orderId) {
        return orderService.getByOrderId(orderId);
    }

    @PostMapping("/deliver")
    public Result<?> deliver(@RequestBody Map<String, String> body) {
        return orderService.deliver(body.get("orderId"), body.get("deliveryId"), body.get("deliveryName"));
    }

    @PostMapping("/refund")
    public Result<?> refund(@RequestBody Map<String, String> body) {
        return orderService.refund(body.get("orderId"));
    }
}
