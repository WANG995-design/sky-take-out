package com.sky.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * MinIO 配置属性
 */
@Component
@ConfigurationProperties(prefix = "sky.minio")
@Data
public class MinioProperties {

    /** MinIO 服务地址，如 http://localhost:9000 */
    private String endpoint;

    /** Access Key */
    private String accessKey;

    /** Secret Key */
    private String secretKey;

    /** Bucket 名称 */
    private String bucketName;

    /** 浏览器访问图片用的地址前缀，不配置则使用 endpoint */
    private String publicUrl;

}
