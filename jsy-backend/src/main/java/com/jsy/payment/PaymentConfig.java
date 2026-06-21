package com.jsy.payment;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "payment")
public class PaymentConfig {
    private String active = "simulation";
    private WechatPayConfig wechat = new WechatPayConfig();
    private AlipayConfig alipay = new AlipayConfig();

    @Data
    public static class WechatPayConfig {
        private String appId;
        private String mchId;
        private String apiV3Key;
        private String privateKey;
        private String publicKey;
        private String serialNo;
        private String notifyUrl;
    }

    @Data
    public static class AlipayConfig {
        private String appId;
        private String privateKey;
        private String alipayPublicKey;
        private String gateway = "https://openapi.alipay.com/gateway.do";
        private String notifyUrl;
        private String returnUrl;
    }
}
