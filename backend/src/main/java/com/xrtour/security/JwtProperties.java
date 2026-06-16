package com.xrtour.security;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "xrtour.jwt")
public class JwtProperties {
    private String secret;
    private long expirationMinutes;
}
