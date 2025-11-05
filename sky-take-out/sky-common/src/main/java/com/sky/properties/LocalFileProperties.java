package com.sky.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 本地文件存储配置属性类
 * 从配置文件中读取本地文件存储相关配置，包括上传路径和访问URL前缀
 * 
 * @author sky
 * @since 2024-01-01
 */
@Component
@ConfigurationProperties(prefix = "sky.localfile")
@Data
public class LocalFileProperties {

    /**
     * 本地上传路径，文件保存的目录路径
     */
    private String uploadPath;
    
    /**
     * 访问URL前缀，用于生成文件访问URL
     */
    private String accessUrl;
}
