package com.sky.utils;

import java.util.regex.Pattern;

/**
 * 手机号校验工具类
 * 提供中国大陆手机号的校验功能，支持格式校验、号段校验、运营商识别等
 * 
 * @author sky
 * @since 2024-01-01
 */
public class PhoneValidator {
    
    /**
     * 中国手机号正则表达式（更严格的校验）
     * 要求：1开头，第二位为3-9，共11位数字
     */
    private static final String PHONE_REGEX = "^1[3-9]\\d{9}$";
    private static final Pattern PHONE_PATTERN = Pattern.compile(PHONE_REGEX);
    
    /**
     * 中国移动手机号段正则表达式
     */
    private static final String MOBILE_REGEX = "^1(3[4-9]|4[7]|5[0-2,7-9]|7[8]|8[2-4,7-8]|9[8])\\d{8}$"; // 移动
    /**
     * 中国联通手机号段正则表达式
     */
    private static final String UNICOM_REGEX = "^1(3[0-2]|4[5]|5[5-6]|6[6]|7[1,5-6]|8[5-6])\\d{8}$"; // 联通
    /**
     * 中国电信手机号段正则表达式
     */
    private static final String TELECOM_REGEX = "^1(3[3]|4[9]|5[3]|7[3,7]|8[0-1,9]|9[9])\\d{8}$"; // 电信
    
    private static final Pattern MOBILE_PATTERN = Pattern.compile(MOBILE_REGEX);
    private static final Pattern UNICOM_PATTERN = Pattern.compile(UNICOM_REGEX);
    private static final Pattern TELECOM_PATTERN = Pattern.compile(TELECOM_REGEX);
    
    /**
     * 校验手机号格式
     * 进行基本格式校验和号段校验
     * 
     * @param phone 手机号（11位数字）
     * @return boolean true表示有效，false表示无效
     */
    public static boolean isValid(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            return false;
        }
        
        // 去除空格和特殊字符
        String cleanPhone = phone.trim().replaceAll("[\\s\\-()]", "");
        
        // 基本格式校验
        if (!PHONE_PATTERN.matcher(cleanPhone).matches()) {
            return false;
        }
        
        // 具体号段校验
        return MOBILE_PATTERN.matcher(cleanPhone).matches() ||
               UNICOM_PATTERN.matcher(cleanPhone).matches() ||
               TELECOM_PATTERN.matcher(cleanPhone).matches();
    }
    
    /**
     * 获取手机号运营商
     * 根据手机号段识别运营商
     * 
     * @param phone 手机号（11位数字）
     * @return String 运营商名称：中国移动、中国联通、中国电信、未知
     */
    public static String getCarrier(String phone) {
        if (!isValid(phone)) {
            return "未知";
        }
        
        String cleanPhone = phone.trim().replaceAll("[\\s\\-()]", "");
        
        if (MOBILE_PATTERN.matcher(cleanPhone).matches()) {
            return "中国移动";
        } else if (UNICOM_PATTERN.matcher(cleanPhone).matches()) {
            return "中国联通";
        } else if (TELECOM_PATTERN.matcher(cleanPhone).matches()) {
            return "中国电信";
        }
        
        return "未知";
    }
    
    /**
     * 校验手机号并返回详细错误信息
     * 进行完整的校验，包括格式、长度、号段等，并返回详细的错误信息
     * 
     * @param phone 手机号（11位数字）
     * @return String 校验结果，null表示通过，否则返回错误信息
     */
    public static String validateWithMessage(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            return "手机号不能为空";
        }
        
        String cleanPhone = phone.trim().replaceAll("[\\s\\-()]", "");
        
        if (cleanPhone.length() != 11) {
            return "手机号必须为11位数字";
        }
        
        if (!cleanPhone.startsWith("1")) {
            return "手机号必须以1开头";
        }
        
        if (!cleanPhone.matches("\\d+")) {
            return "手机号只能包含数字";
        }
        
        if (!PHONE_PATTERN.matcher(cleanPhone).matches()) {
            return "手机号格式不正确，请检查第二位数字";
        }
        
        if (!MOBILE_PATTERN.matcher(cleanPhone).matches() &&
            !UNICOM_PATTERN.matcher(cleanPhone).matches() &&
            !TELECOM_PATTERN.matcher(cleanPhone).matches()) {
            return "手机号号段不存在，请检查号码是否正确";
        }
        
        return null; // 校验通过
    }
}
