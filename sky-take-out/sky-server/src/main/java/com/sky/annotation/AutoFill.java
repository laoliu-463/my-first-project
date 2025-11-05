package com.sky.annotation;

import com.sky.enumeration.OperationType;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 自动填充注解
 * 用于标识Mapper方法，在执行前需要自动填充公共字段（创建时间、更新时间、创建人、更新人）
 * 配合AutoFillAspect切面使用，实现公共字段的自动填充
 * 
 * @author sky
 * @since 2024-01-01
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface AutoFill {
    /**
     * 操作类型
     * INSERT：插入操作，填充创建时间、更新时间、创建人、更新人
     * UPDATE：更新操作，填充更新时间、更新人
     */
    OperationType value();
}
