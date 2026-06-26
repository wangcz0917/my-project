package com.slicing.config.file;

import com.slicing.config.file.property.FileSlicingMinioClientProperties;
import com.slicing.utils.FileSlicingMinioUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(FileSlicingMinioClientProperties.class)
@ConditionalOnProperty(name = {"server.clustered.minio.enabled"}, matchIfMissing = false, havingValue = "true")
@Slf4j
public class FileSlicingMinioConfig {

    @Bean
    @Autowired
    FileSlicingMinioUtils createUtils(FileSlicingMinioClientProperties config) {
        log.info("启动文件minio集群模式");
        return new FileSlicingMinioUtils(config.getBucketName(),config.getUrl(),config.getAccesskey(),config.getSecretKey());
    }
}
