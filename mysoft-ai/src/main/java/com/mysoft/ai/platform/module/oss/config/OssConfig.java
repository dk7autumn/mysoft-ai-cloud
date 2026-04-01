package com.mysoft.ai.platform.module.oss.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * OssType.
 *
 * @author wgq
 * @since 2026/1/26 10:01
 */
@Data
@Component
@ConfigurationProperties("platform.oss")
public class OssConfig {

    private OssType type;

    private String accessKey;

    private String secretKey;

    private String endpoint;

    private String bucketName;

    private String prefix;

    private String localPath;

}
