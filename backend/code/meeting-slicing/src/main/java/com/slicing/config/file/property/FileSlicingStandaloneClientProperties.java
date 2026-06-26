package com.slicing.config.file.property;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix="server.standalone")
@Getter
@Setter
public class FileSlicingStandaloneClientProperties {
    /**
     * 是否启用文件单机客户端
     */
    private Boolean enabled = false;
}
