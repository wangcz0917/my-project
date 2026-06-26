package com.deskmedia.config.file;

import com.deskmedia.config.file.property.FileStandaloneClientProperties;
import com.deskmedia.utils.FileStandaloneUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(FileStandaloneClientProperties.class)
@ConditionalOnProperty(name = {"server.standalone.enabled"}, matchIfMissing = false, havingValue = "true")
@Slf4j
public class FileStandaloneConfig {
    @Bean
    @Autowired
    FileStandaloneUtils createUtils() {
        log.info("启动文件单机模式");
        return new FileStandaloneUtils();
    }
}
