package com.sky.json;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;

import java.io.IOException;
import java.math.BigDecimal;

/**
 * BigDecimal自定义反序列化器
 * 支持将JSON字符串类型的数字转换为BigDecimal类型
 * 用于处理前端传递的字符串数字，避免反序列化失败
 * 
 * @author sky
 * @since 2024-01-01
 */
public class BigDecimalDeserializer extends JsonDeserializer<BigDecimal> {

    /**
     * 反序列化方法
     * 将JSON字符串转换为BigDecimal对象
     * 
     * @param p JSON解析器
     * @param ctxt 反序列化上下文
     * @return BigDecimal 转换后的BigDecimal对象，如果输入为空则返回null
     * @throws IOException 如果数字格式无效则抛出异常
     */
    @Override
    public BigDecimal deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
        String value = p.getText();
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        try {
            return new BigDecimal(value.trim());
        } catch (NumberFormatException e) {
            throw new IOException("Invalid BigDecimal value: " + value, e);
        }
    }
}
