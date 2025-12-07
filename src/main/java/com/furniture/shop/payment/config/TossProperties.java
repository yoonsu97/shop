package com.furniture.shop.payment.config;

import lombok.Getter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Getter
@Component
@ConfigurationProperties(prefix = "toss")
public class TossProperties {
    private String secretKey;
    private String clientKey;

    public void setSecretKey(String secretKey) { this.secretKey = secretKey; }
    public void setClientKey(String clientKey) { this.clientKey = clientKey; }
}
