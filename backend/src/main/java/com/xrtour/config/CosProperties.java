package com.xrtour.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "xrtour.cos")
public class CosProperties {
    private String secretId;
    private String secretKey;
    private String bucket;
    private String region;
    private String domain;
    private long maxSizeMb;
}
