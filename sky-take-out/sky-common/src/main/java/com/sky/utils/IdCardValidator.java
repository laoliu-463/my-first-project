package com.sky.utils;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.regex.Pattern;

/**
 * 身份证校验工具类
 * 提供中国大陆18位身份证号码的校验功能，包括格式校验、校验码校验、地区码校验、出生日期校验等
 * 支持从身份证号提取出生日期和性别信息
 * 
 * @author sky
 * @since 2024-01-01
 */
public class IdCardValidator {
    
    /**
     * 18位身份证正则表达式
     * 前17位为数字，最后一位为数字或X
     */
    private static final String ID_CARD_REGEX = "^\\d{17}[\\dXx]$";
    private static final Pattern ID_CARD_PATTERN = Pattern.compile(ID_CARD_REGEX);
    
    /**
     * 身份证校验码权重数组
     * 用于计算身份证校验码
     */
    private static final int[] WEIGHTS = {7, 9, 10, 5, 8, 4, 2, 1, 6, 3, 7, 9, 10, 5, 8, 4, 2};
    
    /**
     * 校验码对应表
     * 根据余数查找对应的校验码
     */
    private static final char[] CHECK_CODES = {'1', '0', 'X', '9', '8', '7', '6', '5', '4', '3', '2'};
    
    /**
     * 校验身份证号是否有效
     * 进行基本格式校验和校验码校验
     * 
     * @param idCard 身份证号（18位）
     * @return boolean true表示有效，false表示无效
     */
    public static boolean isValid(String idCard) {
        if (idCard == null || idCard.trim().isEmpty()) {
            return false;
        }
        
        String cleanIdCard = idCard.trim().toUpperCase();
        
        // 基本格式校验
        if (!ID_CARD_PATTERN.matcher(cleanIdCard).matches()) {
            return false;
        }
        
        // 校验码校验
        return validateCheckCode(cleanIdCard);
    }
    
    /**
     * 校验身份证号并返回详细错误信息
     * 进行完整的校验，包括格式、长度、地区码、出生日期、校验码等
     * 
     * @param idCard 身份证号（18位）
     * @return String 校验结果，null表示通过，否则返回错误信息
     */
    public static String validateWithMessage(String idCard) {
        if (idCard == null || idCard.trim().isEmpty()) {
            return "身份证号不能为空";
        }
        
        String cleanIdCard = idCard.trim().toUpperCase();
        
        if (cleanIdCard.length() != 18) {
            return "身份证号必须为18位";
        }
        
        if (!cleanIdCard.matches("\\d{17}[\\dX]")) {
            return "身份证号格式不正确，前17位必须为数字，最后一位为数字或X";
        }
        
        // 地区码校验（前6位）
        String areaCode = cleanIdCard.substring(0, 6);
        if (!isValidAreaCode(areaCode)) {
            return "身份证号地区码不正确";
        }
        
        // 出生日期校验
        String birthDateStr = cleanIdCard.substring(6, 14);
        if (!isValidBirthDate(birthDateStr)) {
            return "身份证号出生日期不正确";
        }
        
        // 校验码校验
        if (!validateCheckCode(cleanIdCard)) {
            return "身份证号校验码不正确";
        }
        
        return null; // 校验通过
    }
    
    /**
     * 校验身份证校验码
     * 根据身份证前17位数字和权重数组计算校验码，并与第18位进行比对
     * 
     * @param idCard 身份证号（18位）
     * @return boolean true表示校验码正确，false表示校验码错误
     */
    private static boolean validateCheckCode(String idCard) {
        int sum = 0;
        for (int i = 0; i < 17; i++) {
            sum += Character.getNumericValue(idCard.charAt(i)) * WEIGHTS[i];
        }
        
        int remainder = sum % 11;
        char expectedCheckCode = CHECK_CODES[remainder];
        char actualCheckCode = idCard.charAt(17);
        
        return expectedCheckCode == actualCheckCode;
    }
    
    /**
     * 校验地区码（简化版）
     * 校验身份证前6位地区码是否在有效范围内
     * 注意：实际应用中应该有完整的地区码表进行精确校验
     * 
     * @param areaCode 地区码（6位数字）
     * @return boolean true表示有效，false表示无效
     */
    private static boolean isValidAreaCode(String areaCode) {
        // 这里只是简单校验，实际应用中应该有完整的地区码表
        try {
            int code = Integer.parseInt(areaCode);
            return code >= 110000 && code <= 820000; // 大概范围
        } catch (NumberFormatException e) {
            return false;
        }
    }
    
    /**
     * 校验出生日期
     * 校验身份证第7-14位（YYYYMMDD格式）是否为有效的日期
     * 
     * @param birthDateStr 出生日期字符串（YYYYMMDD格式，8位）
     * @return boolean true表示有效，false表示无效
     */
    private static boolean isValidBirthDate(String birthDateStr) {
        try {
            int year = Integer.parseInt(birthDateStr.substring(0, 4));
            int month = Integer.parseInt(birthDateStr.substring(4, 6));
            int day = Integer.parseInt(birthDateStr.substring(6, 8));
            
            // 年份范围校验
            if (year < 1900 || year > LocalDate.now().getYear()) {
                return false;
            }
            
            // 月份校验
            if (month < 1 || month > 12) {
                return false;
            }
            
            // 日期校验
            if (day < 1 || day > 31) {
                return false;
            }
            
            // 使用LocalDate校验日期是否真实存在
            LocalDate birthDate = LocalDate.of(year, month, day);
            return birthDate.format(DateTimeFormatter.ofPattern("yyyyMMdd")).equals(birthDateStr);
            
        } catch (Exception e) {
            return false;
        }
    }
    
    /**
     * 从身份证号提取出生日期
     * 从身份证号第7-14位提取出生日期
     * 
     * @param idCard 身份证号（18位）
     * @return String 出生日期，格式：yyyy-MM-dd，如果身份证号无效则返回null
     */
    public static String getBirthDate(String idCard) {
        if (!isValid(idCard)) {
            return null;
        }
        
        String birthDateStr = idCard.substring(6, 14);
        String year = birthDateStr.substring(0, 4);
        String month = birthDateStr.substring(4, 6);
        String day = birthDateStr.substring(6, 8);
        
        return year + "-" + month + "-" + day;
    }
    
    /**
     * 从身份证号提取性别
     * 根据身份证号第17位（倒数第二位）的奇偶性判断性别
     * 
     * @param idCard 身份证号（18位）
     * @return String 性别：1-男，0-女，如果身份证号无效则返回null
     */
    public static String getGender(String idCard) {
        if (!isValid(idCard)) {
            return null;
        }
        
        int genderCode = Character.getNumericValue(idCard.charAt(16));
        return genderCode % 2 == 1 ? "1" : "0";
    }
}
