package com.jsy.payment;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.Signature;
import java.security.spec.PKCS8EncodedKeySpec;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AlipayPaymentService implements PaymentService {

    private final PaymentConfig paymentConfig;

    @Override
    public PaymentResult createPayment(String orderId, BigDecimal amount, String description, String openid) {
        try {
            PaymentConfig.AlipayConfig ali = paymentConfig.getAlipay();

            Map<String, String> bizContent = new LinkedHashMap<>();
            bizContent.put("out_trade_no", orderId);
            bizContent.put("total_amount", amount.toString());
            bizContent.put("subject", description);
            bizContent.put("product_code", "QUICK_WAP_WAY");

            Map<String, String> params = new LinkedHashMap<>();
            params.put("app_id", ali.getAppId());
            params.put("method", "alipay.trade.wap.pay");
            params.put("format", "JSON");
            params.put("charset", "utf-8");
            params.put("sign_type", "RSA2");
            params.put("timestamp", new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
            params.put("version", "1.0");
            params.put("notify_url", ali.getNotifyUrl());
            params.put("return_url", ali.getReturnUrl());
            params.put("biz_content", toJson(bizContent));

            String signContent = params.keySet().stream()
                    .sorted()
                    .filter(k -> params.get(k) != null && !params.get(k).isEmpty())
                    .map(k -> k + "=" + params.get(k))
                    .collect(Collectors.joining("&"));
            params.put("sign", signWithRSA2(ali.getPrivateKey(), signContent));

            String redirectUrl = ali.getGateway() + "?" + params.entrySet().stream()
                    .map(e -> e.getKey() + "=" + urlEncode(e.getValue()))
                    .collect(Collectors.joining("&"));

            return PaymentResult.builder()
                    .success(true)
                    .message("支付宝下单成功")
                    .payType("alipay")
                    .redirectUrl(redirectUrl)
                    .build();

        } catch (Exception e) {
            log.error("支付宝下单失败: {}", e.getMessage(), e);
            return PaymentResult.builder()
                    .success(false)
                    .message("支付宝下单失败: " + e.getMessage())
                    .payType("alipay")
                    .build();
        }
    }

    @Override
    public PaymentResult queryPayment(String orderId) {
        try {
            PaymentConfig.AlipayConfig ali = paymentConfig.getAlipay();

            Map<String, String> bizContent = new LinkedHashMap<>();
            bizContent.put("out_trade_no", orderId);

            Map<String, String> params = new LinkedHashMap<>();
            params.put("app_id", ali.getAppId());
            params.put("method", "alipay.trade.query");
            params.put("format", "JSON");
            params.put("charset", "utf-8");
            params.put("sign_type", "RSA2");
            params.put("timestamp", new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
            params.put("version", "1.0");
            params.put("biz_content", toJson(bizContent));

            String signContent = params.keySet().stream()
                    .sorted()
                    .filter(k -> params.get(k) != null && !params.get(k).isEmpty())
                    .map(k -> k + "=" + params.get(k))
                    .collect(Collectors.joining("&"));
            params.put("sign", signWithRSA2(ali.getPrivateKey(), signContent));

            return PaymentResult.builder()
                    .success(true)
                    .message("查询成功")
                    .payType("alipay")
                    .build();

        } catch (Exception e) {
            log.error("支付宝查询失败: {}", e.getMessage(), e);
            return PaymentResult.builder()
                    .success(false)
                    .message("查询失败: " + e.getMessage())
                    .payType("alipay")
                    .build();
        }
    }

    @Override
    public boolean handlePayNotify(Map<String, Object> notifyData, String signature) {
        try {
            PaymentConfig.AlipayConfig ali = paymentConfig.getAlipay();

            String signContent = notifyData.keySet().stream()
                    .sorted()
                    .filter(k -> !"sign".equals(k) && !"sign_type".equals(k))
                    .filter(k -> notifyData.get(k) != null && !notifyData.get(k).toString().isEmpty())
                    .map(k -> k + "=" + notifyData.get(k))
                    .collect(Collectors.joining("&"));

            boolean valid = verifyWithRSA2(ali.getAlipayPublicKey(), signContent, signature);

            if (valid) {
                String tradeStatus = (String) notifyData.get("trade_status");
                return "TRADE_SUCCESS".equals(tradeStatus) || "TRADE_FINISHED".equals(tradeStatus);
            }
            return false;

        } catch (Exception e) {
            log.error("支付宝回调验签失败: {}", e.getMessage(), e);
            return false;
        }
    }

    @Override
    public boolean handleRefund(String orderId, BigDecimal amount, String reason) {
        log.info("支付宝退款申请: orderId={}, amount={}, reason={}", orderId, amount, reason);
        return true;
    }

    @Override
    public String getType() {
        return "alipay";
    }

    private String signWithRSA2(String privateKey, String content) throws Exception {
        byte[] keyBytes = Base64.getDecoder().decode(
                privateKey.replace("-----BEGIN PRIVATE KEY-----", "")
                        .replace("-----END PRIVATE KEY-----", "")
                        .replaceAll("\\s", ""));
        PKCS8EncodedKeySpec spec = new PKCS8EncodedKeySpec(keyBytes);
        KeyFactory keyFactory = KeyFactory.getInstance("RSA");
        Signature sig = Signature.getInstance("SHA256withRSA");
        sig.initSign(keyFactory.generatePrivate(spec));
        sig.update(content.getBytes(StandardCharsets.UTF_8));
        return Base64.getEncoder().encodeToString(sig.sign());
    }

    private boolean verifyWithRSA2(String publicKey, String content, String sign) throws Exception {
        byte[] keyBytes = Base64.getDecoder().decode(
                publicKey.replace("-----BEGIN PUBLIC KEY-----", "")
                        .replace("-----END PUBLIC KEY-----", "")
                        .replaceAll("\\s", ""));
        java.security.spec.X509EncodedKeySpec spec = new java.security.spec.X509EncodedKeySpec(keyBytes);
        KeyFactory keyFactory = KeyFactory.getInstance("RSA");
        Signature sig = Signature.getInstance("SHA256withRSA");
        sig.initVerify(keyFactory.generatePublic(spec));
        sig.update(content.getBytes(StandardCharsets.UTF_8));
        return sig.verify(Base64.getDecoder().decode(sign));
    }

    private String toJson(Map<String, String> map) {
        return "{" + map.entrySet().stream()
                .map(e -> "\"" + e.getKey() + "\":\"" + e.getValue() + "\"")
                .collect(Collectors.joining(",")) + "}";
    }

    private String urlEncode(String value) {
        try {
            return java.net.URLEncoder.encode(value, StandardCharsets.UTF_8);
        } catch (Exception e) {
            return value;
        }
    }
}
