package com.jsy.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jsy.common.Result;
import com.jsy.entity.*;
import com.jsy.mapper.*;
import com.jsy.payment.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final StoreOrderMapper orderMapper;
    private final StoreCartMapper cartMapper;
    private final StoreProductMapper productMapper;
    private final UserMapper userMapper;
    private final StoreCouponMapper couponMapper;
    private final StoreCouponUserMapper couponUserMapper;
    private final PaymentConfig paymentConfig;
    private final List<PaymentService> paymentServices;

    public Result<?> list(int page, int limit) {
        Page<StoreOrder> p = orderMapper.selectPage(new Page<>(page, limit),
                new LambdaQueryWrapper<StoreOrder>().orderByDesc(StoreOrder::getId));
        return Result.list(p.getRecords(), p.getTotal());
    }

    public Result<?> getByOrderId(String orderId) {
        return Result.ok(orderMapper.selectOne(
                new LambdaQueryWrapper<StoreOrder>().eq(StoreOrder::getOrderId, orderId)));
    }

    public Result<?> myOrders(Integer uid) {
        return Result.ok(orderMapper.selectList(
                new LambdaQueryWrapper<StoreOrder>().eq(StoreOrder::getUid, uid).orderByDesc(StoreOrder::getId)));
    }

    @Transactional
    public Result<?> create(Integer uid, String cartIds, String address) {
        return create(uid, cartIds, address, 0);
    }

    @Transactional
    public Result<?> create(Integer uid, String cartIds, String address, Integer couponId) {
        String[] ids = cartIds.split(",");
        BigDecimal totalPrice = BigDecimal.ZERO;
        int totalNum = 0;
        List<Map<String, Object>> items = new ArrayList<>();

        for (String idStr : ids) {
            int cartId = Integer.parseInt(idStr);
            StoreCart cart = cartMapper.selectById(cartId);
            if (cart == null) continue;
            StoreProduct product = productMapper.selectById(cart.getProductId());
            if (product == null) continue;

            BigDecimal price = product.getPrice();
            totalPrice = totalPrice.add(price.multiply(new BigDecimal(cart.getCartNum())));
            totalNum += cart.getCartNum();

            Map<String, Object> item = new HashMap<>();
            item.put("productId", product.getId());
            item.put("productName", product.getStoreName());
            item.put("price", price);
            item.put("cartNum", cart.getCartNum());
            items.add(item);

            // 清空购物车
            cart.setIsDel(1);
            cartMapper.updateById(cart);
        }

        if (items.isEmpty()) return Result.error("无可结算商品");

        String orderId = "JSY" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + String.format("%04d", new Random().nextInt(10000));

        User user = userMapper.selectById(uid);
        String phone = "";
        String name = "用户";
        if (user != null) {
            phone = user.getPhone() != null ? user.getPhone() : "";
            name = user.getNickname() != null ? user.getNickname() : ("用户" + (phone.length() >= 4 ? phone.substring(phone.length() - 4) : phone));
        }

        StoreOrder order = new StoreOrder();
        order.setOrderId(orderId);
        order.setUid(uid);
        order.setRealName(name);
        order.setUserPhone(phone);
        order.setUserAddress(address);
        order.setCartId(cartIds);
        order.setTotalNum(totalNum);
        order.setTotalPrice(totalPrice);
        order.setTotalPostage(BigDecimal.ZERO);

        // 优惠券抵扣
        BigDecimal couponDiscount = BigDecimal.ZERO;
        if (couponId != null && couponId > 0) {
            StoreCoupon coupon = couponMapper.selectById(couponId);
            if (coupon != null) {
                couponDiscount = coupon.getCouponPrice();
                // 标记优惠券已使用
                StoreCouponUser cu = couponUserMapper.selectOne(
                    new LambdaQueryWrapper<StoreCouponUser>().eq(StoreCouponUser::getUid, uid).eq(StoreCouponUser::getCouponId, couponId).eq(StoreCouponUser::getStatus, 0));
                if (cu != null) {
                    cu.setStatus(1);
                    cu.setUseTime(LocalDateTime.now());
                    couponUserMapper.updateById(cu);
                }
            }
        }
        order.setCouponId(couponId != null ? couponId : 0);
        order.setCouponPrice(couponDiscount);
        order.setPayPrice(totalPrice.subtract(couponDiscount));
        order.setPayType("simulation");
        order.setPaid(0);
        order.setStatus(0); // 待付款 → 用户点支付 → 待发货 → 管理员发货 → 待收货 → 用户确认 → 已完成
        orderMapper.insert(order);

        return Result.ok(Map.of("orderId", orderId, "totalPrice", totalPrice, "payPrice", order.getPayPrice(), "couponDiscount", couponDiscount));
    }

    @Transactional
    public Result<?> deliver(String orderId, String deliveryId, String deliveryName) {
        StoreOrder order = orderMapper.selectOne(
                new LambdaQueryWrapper<StoreOrder>().eq(StoreOrder::getOrderId, orderId));
        if (order == null) return Result.error("订单不存在");
        order.setDeliveryId(deliveryId);
        order.setDeliveryName(deliveryName);
        order.setDeliveryTime(LocalDateTime.now());
        order.setStatus(2);
        orderMapper.updateById(order);
        return Result.ok("发货成功");
    }

    public Result<?> refund(String orderId) {
        StoreOrder order = orderMapper.selectOne(
                new LambdaQueryWrapper<StoreOrder>().eq(StoreOrder::getOrderId, orderId));
        if (order == null) return Result.error("订单不存在");
        order.setRefundStatus(3);
        order.setRefundPrice(order.getPayPrice());
        order.setStatus(5);
        orderMapper.updateById(order);
        return Result.ok("退款成功");
    }

    public PaymentResult createPayment(String orderId, String payType) {
        StoreOrder order = orderMapper.selectOne(
                new LambdaQueryWrapper<StoreOrder>().eq(StoreOrder::getOrderId, orderId));
        if (order == null) {
            return PaymentResult.builder().success(false).message("订单不存在").build();
        }
        if (order.getPaid() == 1) {
            return PaymentResult.builder().success(false).message("订单已支付").build();
        }

        PaymentService service = getPaymentService(payType != null ? payType : paymentConfig.getActive());
        PaymentResult result = service.createPayment(orderId, order.getPayPrice(), order.getOrderId(), null);
        if (result.isSuccess()) {
            order.setPayType(result.getPayType());
            orderMapper.updateById(order);
        }
        return result;
    }

    @Transactional
    public Result<?> pay(String orderId) {
        StoreOrder order = orderMapper.selectOne(
                new LambdaQueryWrapper<StoreOrder>().eq(StoreOrder::getOrderId, orderId));
        if (order == null) return Result.error("订单不存在");
        if (order.getPaid() == 1) return Result.error("订单已支付");

        String activePayType = order.getPayType() != null && !"simulation".equals(order.getPayType())
                ? order.getPayType() : paymentConfig.getActive();

        if ("simulation".equals(activePayType)) {
            order.setPaid(1);
            order.setStatus(1);
            order.setPayTime(LocalDateTime.now());
            order.setPayType("simulation");
            orderMapper.updateById(order);
            return Result.ok("支付成功");
        }

        PaymentResult pr = createPayment(orderId, activePayType);
        if (pr.isSuccess()) {
            return Result.ok(Map.of("payType", pr.getPayType(), "payParams", pr.getPayParams(),
                    "redirectUrl", pr.getRedirectUrl() != null ? pr.getRedirectUrl() : "",
                    "qrCodeUrl", pr.getQrCodeUrl() != null ? pr.getQrCodeUrl() : ""));
        }
        return Result.error(pr.getMessage());
    }

    @Transactional
    public boolean handlePaymentNotify(String payType, Map<String, Object> notifyData, String signature) {
        PaymentService service = getPaymentService(payType);
        if (!service.handlePayNotify(notifyData, signature)) {
            return false;
        }

        String tradeNo = (String) notifyData.getOrDefault("out_trade_no",
                notifyData.getOrDefault("tradeNo", ""));
        if (tradeNo.isEmpty()) return false;

        StoreOrder order = orderMapper.selectOne(
                new LambdaQueryWrapper<StoreOrder>().eq(StoreOrder::getOrderId, tradeNo));
        if (order != null && order.getPaid() == 0) {
            order.setPaid(1);
            order.setStatus(1);
            order.setPayTime(LocalDateTime.now());
            order.setPayType(payType);
            orderMapper.updateById(order);
        }
        return true;
    }

    public Result<?> handleRefund(String orderId) {
        StoreOrder order = orderMapper.selectOne(
                new LambdaQueryWrapper<StoreOrder>().eq(StoreOrder::getOrderId, orderId));
        if (order == null) return Result.error("订单不存在");

        PaymentService service = getPaymentService(order.getPayType() != null ? order.getPayType() : "simulation");
        boolean ok = service.handleRefund(orderId, order.getPayPrice(), "用户申请退款");
        if (ok) {
            order.setRefundStatus(3);
            order.setRefundPrice(order.getPayPrice());
            order.setStatus(5);
            orderMapper.updateById(order);
            return Result.ok("退款成功");
        }
        return Result.error("退款失败");
    }

    private PaymentService getPaymentService(String type) {
        return paymentServices.stream()
                .filter(s -> s.getType().equals(type))
                .findFirst()
                .orElseGet(() -> paymentServices.stream()
                        .filter(s -> s.getType().equals("simulation"))
                        .findFirst()
                        .orElseThrow(() -> new RuntimeException("无可用支付服务")));
    }

    public Result<?> confirmReceive(String orderId) {
        StoreOrder order = orderMapper.selectOne(
                new LambdaQueryWrapper<StoreOrder>().eq(StoreOrder::getOrderId, orderId));
        if (order == null) return Result.error("订单不存在");
        order.setStatus(4);
        orderMapper.updateById(order);
        return Result.ok("已确认收货");
    }
}
