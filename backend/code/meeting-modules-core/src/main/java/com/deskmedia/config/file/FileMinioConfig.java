package com.deskmedia.config.file;

import com.deskmedia.config.file.property.FileMinioClientProperties;
import com.deskmedia.utils.FileMinioUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(FileMinioClientProperties.class)
@ConditionalOnProperty(name = {"server.clustered.minio.enabled"}, matchIfMissing = false, havingValue = "true")
@Slf4j
public class FileMinioConfig {

    @Bean
    @Autowired
    FileMinioUtils createUtils(FileMinioClientProperties config) {
        log.info("启动文件minio集群模式");
        return new FileMinioUtils(config.getBucketName(),config.getUrl(),config.getAccesskey(),config.getSecretKey());
    }
}
