package com.sky.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 阿里云OSS配置属性类
 * 从配置文件中读取阿里云OSS对象存储相关配置，包括端点、访问密钥、存储桶名称等
 * 
 * @author sky
 * @since 2024-01-01
 */
@Component
@ConfigurationProperties(prefix = "sky.alioss")
@Data
public class AliOssProperties {

    /**
     * OSS服务端点（Endpoint）
     */
    private String endpoint;
    
    /**
     * 阿里云AccessKey ID
     */
    private String accessKeyId;
    
    /**
     * 阿里云AccessKey Secret
     */
    private String accessKeySecret;
    
    /**
     * OSS存储桶名称（Bucket Name）
     */
    private String bucketName;

}
