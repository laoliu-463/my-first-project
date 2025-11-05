package com.sky.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 微信支付配置属性类
 * 从配置文件中读取微信支付相关配置，包括小程序配置、商户配置、证书配置等
 * 
 * @author sky
 * @since 2024-01-01
 */
@Component
@ConfigurationProperties(prefix = "sky.wechat")
@Data
public class WeChatProperties {

    /**
     * 小程序的appid
     */
    private String appid;
    
    /**
     * 小程序的秘钥（secret）
     */
    private String secret;
    
    /**
     * 商户号
     */
    private String mchid;
    
    /**
     * 商户API证书的证书序列号
     */
    private String mchSerialNo;
    
    /**
     * 商户私钥文件路径
     */
    private String privateKeyFilePath;
    
    /**
     * 证书解密的密钥（API v3密钥）
     */
    private String apiV3Key;
    
    /**
     * 平台证书文件路径（微信支付平台证书）
     */
    private String weChatPayCertFilePath;
    
    /**
     * 支付成功的回调地址（支付通知URL）
     */
    private String notifyUrl;
    
    /**
     * 退款成功的回调地址（退款通知URL）
     */
    private String refundNotifyUrl;

    /**
     * 获取小程序的appid
     * @return
     */
    public String getAppid() {
        return appid;
    }

    /**
     * 获取小程序的秘钥
     * @return
     */
    public String getSecret() {
        return secret;
    }

    /**
     * 获取商户号
     * @return
     */
    public String getMchid() {
        return mchid;
    }

    /**
     * 获取商户API证书的证书序列号
     * @return
     */
    public String getMchSerialNo() {
        return mchSerialNo;
    }

    /**
     * 获取商户私钥文件路径
     * @return
     */
    public String getPrivateKeyFilePath() {
        return privateKeyFilePath;
    }

    /**
     * 获取证书解密的密钥
     * @return
     */
    public String getApiV3Key() {
        return apiV3Key;
    }

    /**
     * 获取平台证书文件路径
     * @return
     */
    public String getWeChatPayCertFilePath() {
        return weChatPayCertFilePath;
    }

    /**
     * 获取支付成功的回调地址
     * @return
     */
    public String getNotifyUrl() {
        return notifyUrl;
    }

    /**
     * 获取退款成功的回调地址
     * @return
     */
    public String getRefundNotifyUrl() {
        return refundNotifyUrl;
    }
}