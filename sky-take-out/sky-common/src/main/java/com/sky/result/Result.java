package com.sky.result;

import lombok.Data;

import java.io.Serializable;

/**
 * 后端统一返回结果类
 * 封装所有API接口的返回结果，提供统一的响应格式
 * 
 * @param <T> 返回数据的类型
 * @author sky
 * @since 2024-01-01
 */
@Data
public class Result<T> implements Serializable {

    /**
     * 响应编码：1-成功，0和其他数字-失败
     */
    private Integer code;
    
    /**
     * 错误信息，成功时通常为null
     */
    private String msg;
    
    /**
     * 返回的数据，可以是任意类型
     */
    private T data;

    /**
     * 返回成功结果（无数据）
     * 用于操作成功但不需要返回数据的场景
     * 
     * @param <T> 返回数据类型
     * @return Result<T> 成功结果对象，code=1，data=null
     */
    public static <T> Result<T> success() {
        Result<T> result = new Result<T>();
        result.code = 1;
        return result;
    }

    /**
     * 返回成功结果（带数据）
     * 用于操作成功并需要返回数据的场景
     * 
     * @param <T> 返回数据类型
     * @param object 要返回的数据对象
     * @return Result<T> 成功结果对象，code=1，data=object
     */
    public static <T> Result<T> success(T object) {
        Result<T> result = new Result<T>();
        result.data = object;
        result.code = 1;
        return result;
    }

    /**
     * 返回错误结果
     * 用于操作失败时返回错误信息
     * 
     * @param <T> 返回数据类型
     * @param msg 错误信息
     * @return Result<T> 错误结果对象，code=0，msg=msg，data=null
     */
    public static <T> Result<T> error(String msg) {
        Result<T> result = new Result<>();
        result.msg = msg;
        result.code = 0;
        return result;
    }

}
