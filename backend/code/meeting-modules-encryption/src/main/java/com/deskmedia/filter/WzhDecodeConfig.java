package com.deskmedia.filter;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "encrypt")
public class WzhDecodeConfig {
    private Boolean isGlobalEncryptDecrypt;
}
