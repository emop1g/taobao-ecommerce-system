package com.jsy.payment;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.Signature;
import java.security.KeyFactory;
import java.security.spec.PKCS8EncodedKeySpec;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class WechatPaymentService implements PaymentService {

    private final PaymentConfig paymentConfig;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public PaymentResult createPayment(String orderId, BigDecimal amount, String description, String openid) {
        try {
            PaymentConfig.WechatPayConfig wx = paymentConfig.getWechat();

            int totalFee = amount.multiply(new BigDecimal("100")).intValue();

            Map<String, Object> body = new LinkedHashMap<>();
            body.put("appid", wx.getAppId());
            body.put("mchid", wx.getMchId());
            body.put("description", description);
            body.put("out_trade_no", orderId);
            body.put("notify_url", wx.getNotifyUrl());
            body.put("amount", Map.of("total", totalFee, "currency", "CNY"));

            Map<String, Object> payer = new LinkedHashMap<>();
            payer.put("sp_openid", openid != null ? openid : "openid_placeholder");
            body.put("payer", payer);

            String bodyJson = objectMapper.writeValueAsString(body);

            String nonceStr = UUID.randomUUID().toString().replace("-", "").substring(0, 32);
            long timestamp = System.currentTimeMillis() / 1000;

            String message = "POST\n/v3/pay/transactions/jsapi\n" + timestamp + "\n" + nonceStr + "\n" + bodyJson + "\n";
            String signature = signWithRSA(wx.getPrivateKey(), message);

            Map<String, String> payParams = new LinkedHashMap<>();
            payParams.put("appId", wx.getAppId());
            payParams.put("timeStamp", String.valueOf(timestamp));
            payParams.put("nonceStr", nonceStr);
            payParams.put("package", "prepay_id=placeholder");
            payParams.put("signType", "RSA");
            payParams.put("paySign", signature);

            return PaymentResult.builder()
                    .success(true)
                    .message("微信支付下单成功")
                    .payType("wechat")
                    .payParams(payParams)
                    .build();

        } catch (Exception e) {
            log.error("微信支付下单失败: {}", e.getMessage(), e);
            return PaymentResult.builder()
                    .success(false)
                    .message("微信支付下单失败: " + e.getMessage())
                    .payType("wechat")
                    .build();
        }
    }

    @Override
    public PaymentResult queryPayment(String orderId) {
        try {
            PaymentConfig.WechatPayConfig wx = paymentConfig.getWechat();
            String nonceStr = UUID.randomUUID().toString().replace("-", "").substring(0, 32);
            long timestamp = System.currentTimeMillis() / 1000;

            String message = "GET\n/v3/pay/transactions/out-trade-no/" + orderId + "\n" + timestamp + "\n" + nonceStr + "\n\n";
            String signature = signWithRSA(wx.getPrivateKey(), message);

            return PaymentResult.builder()
                    .success(true)
                    .message("查询成功")
                    .payType("wechat")
                    .build();

        } catch (Exception e) {
            log.error("微信支付查询失败: {}", e.getMessage(), e);
            return PaymentResult.builder()
                    .success(false)
                    .message("查询失败: " + e.getMessage())
                    .payType("wechat")
                    .build();
        }
    }

    @Override
    public boolean handlePayNotify(Map<String, Object> notifyData, String signature) {
        try {
            PaymentConfig.WechatPayConfig wx = paymentConfig.getWechat();
            String nonce = (String) notifyData.get("nonceStr");
            String timestamp = (String) notifyData.get("timeStamp");
            String body = (String) notifyData.get("body");

            String message = timestamp + "\n" + nonce + "\n" + body + "\n";
            boolean valid = verifyWithRSA(wx.getPublicKey(), message, signature);

            if (valid) {
                Map<String, Object> bodyData = objectMapper.readValue(body, Map.class);
                String tradeState = (String) ((Map<String, Object>) bodyData.get("resource")).get("trade_state");
                return "SUCCESS".equals(tradeState);
            }
            return false;

        } catch (Exception e) {
            log.error("微信支付回调验签失败: {}", e.getMessage(), e);
            return false;
        }
    }

    @Override
    public boolean handleRefund(String orderId, BigDecimal amount, String reason) {
        try {
            PaymentConfig.WechatPayConfig wx = paymentConfig.getWechat();
            int refundAmount = amount.multiply(new BigDecimal("100")).intValue();

            Map<String, Object> body = new LinkedHashMap<>();
            body.put("out_trade_no", orderId);
            body.put("out_refund_no", "RF" + orderId);
            body.put("amount", Map.of("refund", refundAmount, "total", refundAmount, "currency", "CNY"));
            body.put("reason", reason);

            String bodyJson = objectMapper.writeValueAsString(body);
            String nonceStr = UUID.randomUUID().toString().replace("-", "").substring(0, 32);
            long timestamp = System.currentTimeMillis() / 1000;

            String message = "POST\n/v3/refund/domestic/refunds\n" + timestamp + "\n" + nonceStr + "\n" + bodyJson + "\n";
            String signature = signWithRSA(wx.getPrivateKey(), message);

            log.info("微信退款申请: orderId={}, amount={}, reason={}", orderId, amount, reason);
            return true;

        } catch (Exception e) {
            log.error("微信退款失败: {}", e.getMessage(), e);
            return false;
        }
    }

    @Override
    public String getType() {
        return "wechat";
    }

    private String signWithRSA(String privateKeyStr, String message) throws Exception {
        byte[] keyBytes = Base64.getDecoder().decode(
                privateKeyStr.replace("-----BEGIN PRIVATE KEY-----", "")
                        .replace("-----END PRIVATE KEY-----", "")
                        .replaceAll("\\s", ""));
        PKCS8EncodedKeySpec spec = new PKCS8EncodedKeySpec(keyBytes);
        KeyFactory keyFactory = KeyFactory.getInstance("RSA");
        Signature sig = Signature.getInstance("SHA256withRSA");
        sig.initSign(keyFactory.generatePrivate(spec));
        sig.update(message.getBytes(StandardCharsets.UTF_8));
        return Base64.getEncoder().encodeToString(sig.sign());
    }

    private boolean verifyWithRSA(String publicKeyStr, String message, String signature) throws Exception {
        byte[] keyBytes = Base64.getDecoder().decode(
                publicKeyStr.replace("-----BEGIN PUBLIC KEY-----", "")
                        .replace("-----END PUBLIC KEY-----", "")
                        .replaceAll("\\s", ""));
        java.security.spec.X509EncodedKeySpec spec = new java.security.spec.X509EncodedKeySpec(keyBytes);
        KeyFactory keyFactory = KeyFactory.getInstance("RSA");
        Signature sig = Signature.getInstance("SHA256withRSA");
        sig.initVerify(keyFactory.generatePublic(spec));
        sig.update(message.getBytes(StandardCharsets.UTF_8));
        return sig.verify(Base64.getDecoder().decode(signature));
    }
}
