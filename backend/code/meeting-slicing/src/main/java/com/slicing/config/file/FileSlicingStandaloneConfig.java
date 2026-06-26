package com.slicing.config.file;

import com.slicing.config.file.property.FileSlicingStandaloneClientProperties;
import com.slicing.utils.FileSlicingStandaloneUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(FileSlicingStandaloneClientProperties.class)
@ConditionalOnProperty(name = {"server.standalone.enabled"}, matchIfMissing = false, havingValue = "true")
@Slf4j
public class FileSlicingStandaloneConfig {
    @Bean
    @Autowired
    FileSlicingStandaloneUtils createUtils() {
        log.info("启动文件单机模式");
        return new FileSlicingStandaloneUtils();
    }
}
