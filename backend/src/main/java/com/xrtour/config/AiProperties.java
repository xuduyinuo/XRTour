package com.xrtour.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "xrtour.ai")
public class AiProperties {
    private String chatModel = "qwen-plus";
    private String embeddingModel = "text-embedding-v4";
    private Integer maxContextItems = 5;
}
