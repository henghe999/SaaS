package com.cloudpos.framework.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "cloudpos.jwt")
public class JwtProperties {

    private String secret = "CloudPOSSecretCloudPOSSecretCloudPOS123456";
    private long accessTokenExpireMinutes = 120;
    private long refreshTokenExpireDays = 7;
}
