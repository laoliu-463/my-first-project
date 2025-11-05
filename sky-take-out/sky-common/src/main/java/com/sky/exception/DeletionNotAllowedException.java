package com.sky.exception;

/**
 * 删除不允许异常
 * 当尝试删除有关联数据的记录时抛出此异常
 * 例如：删除有关联菜品或套餐的分类时
 * 
 * @author sky
 * @since 2024-01-01
 */
public class DeletionNotAllowedException extends BaseException {

    /**
     * 带异常信息的构造函数
     *
     * @param msg 异常信息，说明为什么不允许删除的原因
     */
    public DeletionNotAllowedException(String msg) {
        super(msg);
    }

}
