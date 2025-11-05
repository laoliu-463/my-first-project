package com.sky.utils;

import java.util.regex.Pattern;

/**
 * 综合校验工具类
 * 提供各种数据校验功能，包括用户名、姓名、性别等字段的校验
 * 支持综合校验员工信息
 * 
 * @author sky
 * @since 2024-01-01
 */
public class ValidationUtils {
    
    /**
     * 用户名正则表达式：3-32位字母数字下划线
     */
    private static final String USERNAME_REGEX = "^[a-zA-Z0-9_]{3,32}$";
    private static final Pattern USERNAME_PATTERN = Pattern.compile(USERNAME_REGEX);
    
    /**
     * 姓名正则表达式：2-20位中文或英文（可包含空格）
     */
    private static final String NAME_REGEX = "^[\\u4e00-\\u9fa5a-zA-Z\\s]{2,20}$";
    private static final Pattern NAME_PATTERN = Pattern.compile(NAME_REGEX);
    
    /**
     * 校验用户名
     * 校验用户名格式：3-32位字母数字下划线
     * 
     * @param username 用户名
     * @return String 校验结果，null表示通过，否则返回错误信息
     */
    public static String validateUsername(String username) {
        if (username == null || username.trim().isEmpty()) {
            return "用户名不能为空";
        }
        
        String cleanUsername = username.trim();
        
        if (cleanUsername.length() < 3) {
            return "用户名至少3位";
        }
        
        if (cleanUsername.length() > 32) {
            return "用户名最多32位";
        }
        
        if (!USERNAME_PATTERN.matcher(cleanUsername).matches()) {
            return "用户名只能包含字母、数字和下划线";
        }
        
        return null;
    }
    
    /**
     * 校验姓名
     * 校验姓名格式：2-20位中文或英文（可包含空格）
     * 
     * @param name 姓名
     * @return String 校验结果，null表示通过，否则返回错误信息
     */
    public static String validateName(String name) {
        if (name == null || name.trim().isEmpty()) {
            return "姓名不能为空";
        }
        
        String cleanName = name.trim();
        
        if (cleanName.length() < 2) {
            return "姓名至少2位";
        }
        
        if (cleanName.length() > 20) {
            return "姓名最多20位";
        }
        
        if (!NAME_PATTERN.matcher(cleanName).matches()) {
            return "姓名只能包含中文、英文字母和空格";
        }
        
        return null;
    }
    
    /**
     * 校验性别
     * 校验性别格式：支持0/1、男/女、M/F等格式
     * 
     * @param sex 性别
     * @return String 校验结果，null表示通过，否则返回错误信息
     */
    public static String validateSex(String sex) {
        if (sex == null || sex.trim().isEmpty()) {
            return "性别不能为空";
        }
        
        String cleanSex = sex.trim();
        if (!"0".equals(cleanSex) && !"1".equals(cleanSex) && 
            !"男".equals(cleanSex) && !"女".equals(cleanSex) &&
            !"M".equals(cleanSex) && !"F".equals(cleanSex)) {
            return "性别格式不正确，请选择男/女或1/0";
        }
        
        return null;
    }
    
    /**
     * 综合校验员工信息
     * 依次校验用户名、姓名、手机号、性别、身份证号，如果任何一项校验失败则返回错误信息
     * 
     * @param username 用户名
     * @param name 姓名
     * @param phone 手机号
     * @param sex 性别
     * @param idNumber 身份证号
     * @return String 校验结果，null表示所有校验通过，否则返回第一个校验失败的错误信息
     */
    public static String validateEmployeeInfo(String username, String name, String phone, String sex, String idNumber) {
        // 校验用户名
        String usernameError = validateUsername(username);
        if (usernameError != null) {
            return usernameError;
        }
        
        // 校验姓名
        String nameError = validateName(name);
        if (nameError != null) {
            return nameError;
        }
        
        // 校验手机号
        String phoneError = PhoneValidator.validateWithMessage(phone);
        if (phoneError != null) {
            return phoneError;
        }
        
        // 校验性别
        String sexError = validateSex(sex);
        if (sexError != null) {
            return sexError;
        }
        
        // 校验身份证
        String idCardError = IdCardValidator.validateWithMessage(idNumber);
        if (idCardError != null) {
            return idCardError;
        }
        
        return null; // 所有校验通过
    }
}
