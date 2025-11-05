package com.sky.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtBuilder;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Map;

/**
 * JWT工具类
 * 提供JWT令牌的生成和解析功能，使用HS256算法进行签名
 * 
 * @author sky
 * @since 2024-01-01
 */
public class JwtUtil {
    /**
     * 生成JWT令牌
     * 使用HS256算法进行签名，私钥使用固定密钥
     * 
     * @param secretKey JWT密钥，用于签名和验证
     * @param ttlMillis JWT过期时间（毫秒）
     * @param claims 要设置到JWT中的自定义信息（Claims），如用户ID、用户名等
     * @return String JWT令牌字符串
     */
    public static String createJWT(String secretKey, long ttlMillis, Map<String, Object> claims) {
        // 指定签名的时候使用的签名算法，也就是header那部分
        SignatureAlgorithm signatureAlgorithm = SignatureAlgorithm.HS256;

        // 生成JWT的时间
        long expMillis = System.currentTimeMillis() + ttlMillis;
        Date exp = new Date(expMillis);

        // 设置jwt的body
        JwtBuilder builder = Jwts.builder()
                // 如果有私有声明，一定要先设置这个自己创建的私有的声明，这个是给builder的claim赋值，一旦写在标准的声明赋值之后，就是覆盖了那些标准的声明的
                .setClaims(claims)
                // 设置签名使用的签名算法和签名使用的秘钥
                .signWith(signatureAlgorithm, secretKey.getBytes(StandardCharsets.UTF_8))
                // 设置过期时间
                .setExpiration(exp);

        return builder.compact();
    }

    /**
     * 解析JWT令牌
     * 验证JWT令牌的有效性并解析其中的Claims信息
     * 
     * @param secretKey JWT密钥，必须与生成JWT时使用的密钥一致，否则会抛出异常
     *                  此密钥一定要保留好在服务端，不能暴露出去，否则签名就可以被伪造
     *                  如果对接多个客户端建议改造成多个密钥
     * @param token 加密后的JWT令牌字符串
     * @return Claims JWT中解析出的Claims信息，包含用户ID、用户名等自定义信息
     * @throws io.jsonwebtoken.ExpiredJwtException 如果JWT已过期
     * @throws io.jsonwebtoken.SignatureException 如果签名验证失败
     */
    public static Claims parseJWT(String secretKey, String token) {
        // 得到DefaultJwtParser
        Claims claims = Jwts.parser()
                // 设置签名的秘钥
                .setSigningKey(secretKey.getBytes(StandardCharsets.UTF_8))
                // 设置需要解析的jwt
                .parseClaimsJws(token).getBody();
        return claims;
    }

}
