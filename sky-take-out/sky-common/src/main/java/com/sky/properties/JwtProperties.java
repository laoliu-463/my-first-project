package com.sky.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * JWT配置属性类
 * 从配置文件中读取JWT相关配置，包括管理端和用户端的密钥、过期时间、令牌名称等
 * 
 * @author sky
 * @since 2024-01-01
 */
@Component
@ConfigurationProperties(prefix = "sky.jwt")
@Data
public class JwtProperties {

    /**
     * 管理端员工生成JWT令牌相关配置
     */
    /**
     * 管理端JWT密钥，用于签名和验证管理端令牌
     */
    private String adminSecretKey;
    
    /**
     * 管理端JWT过期时间（毫秒）
     */
    private long adminTtl;
    
    /**
     * 管理端JWT令牌在请求头中的名称
     */
    private String adminTokenName;

    /**
     * 用户端微信用户生成JWT令牌相关配置
     */
    /**
     * 用户端JWT密钥，用于签名和验证用户端令牌
     */
    private String userSecretKey;
    
    /**
     * 用户端JWT过期时间（毫秒）
     */
    private long userTtl;
    
    /**
     * 用户端JWT令牌在请求头中的名称
     */
    private String userTokenName;

}
