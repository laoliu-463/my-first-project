package com.sky.exception;

/**
 * 分类名称已存在异常
 * 当尝试创建或修改分类时，如果分类名称在同一类型下已存在则抛出此异常
 * 
 * @author sky
 * @since 2024-01-01
 */
public class CategoryNameAlreadyExistsException extends BaseException {

    /**
     * 无参构造函数
     */
    public CategoryNameAlreadyExistsException() {
    }

    /**
     * 带异常信息的构造函数
     *
     * @param msg 异常信息，通常为"分类名称已存在"或相关提示信息
     */
    public CategoryNameAlreadyExistsException(String msg) {
        super(msg);
    }

}
