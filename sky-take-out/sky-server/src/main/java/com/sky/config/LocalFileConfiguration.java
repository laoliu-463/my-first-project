package com.sky.config;

import com.sky.properties.LocalFileProperties;
import com.sky.utils.LocalFileUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 本地文件存储配置类
 * 用于创建 LocalFileUtil 工具类对象
 */
@Configuration
@Slf4j
public class LocalFileConfiguration {

    /**
     * 创建本地文件上传工具类对象
     * @param localFileProperties 本地文件存储配置属性
     * @return LocalFileUtil 工具类实例
     */
    @Bean
    @ConditionalOnMissingBean
    public LocalFileUtil localFileUtil(LocalFileProperties localFileProperties) {
        log.info("开始创建本地文件上传工具类对象：{}", localFileProperties);
        return new LocalFileUtil(
                localFileProperties.getUploadPath(),
                localFileProperties.getAccessUrl()
        );
    }
}
