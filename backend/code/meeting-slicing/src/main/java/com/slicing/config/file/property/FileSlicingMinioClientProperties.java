package com.slicing.config.file.property;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix="server.clustered.minio")
@Getter
@Setter
public class FileSlicingMinioClientProperties {
    /**
     * 是否启用Minio客户端
     */
    private Boolean enabled = false;

    private String bucketName = "uploadfile";

    private String url = "http://127.0.0.1:9000";

    private String accesskey = "minioadmin";

    private String secretKey = "minioadmin";
}
