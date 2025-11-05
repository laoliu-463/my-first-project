package com.sky.Aspect;

import java.lang.reflect.Method;
import java.time.LocalDateTime;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;

import com.sky.annotation.AutoFill;
import com.sky.constant.AutoFillConstant;
import com.sky.context.BaseContext;
import com.sky.enumeration.OperationType;

import lombok.extern.slf4j.Slf4j;

/**
 * 公共字段自动填充切面类
 * 使用AOP切面实现公共字段（创建时间、更新时间、创建人、更新人）的自动填充
 * 在Mapper方法执行前自动填充这些字段
 * 
 * @author sky
 * @since 2024-01-01
 */
@Aspect
@Component
@Slf4j
public class AutoFillAspect {
    
    /**
     * 定义切入点
     * 拦截所有Mapper接口中带有@AutoFill注解的方法
     */
    @Pointcut("execution(* com.sky.mapper.*.*(..)) && @annotation(com.sky.annotation.AutoFill)")
    public void pointCut() {

    }
    
    /**
     * 前置通知，进行公共字段自动填充
     * 在Mapper方法执行前，根据操作类型（INSERT或UPDATE）自动填充公共字段
     * 
     * @param joinPoint 连接点，包含被拦截方法的信息
     */
    @Before("pointCut()")
    public void autoFill(JoinPoint joinPoint) {
    log.info("开始进行公共字段自动填充...");
    //获取到当前被拦截的数据库操作类型
   MethodSignature signature = (MethodSignature) joinPoint.getSignature();
  AutoFill autoFill = signature.getMethod().getAnnotation(AutoFill.class);
    OperationType operationType = autoFill.value();
    //获取被拦截方法参数--实体对象
   Object[] args = joinPoint.getArgs();
   if(args.length == 0||args[0] == null) {
    return;
   }
   Object entity = args[0];
    //准备赋值的数据
   LocalDateTime now = LocalDateTime.now();
   Long CurrentId = BaseContext.getCurrentId();
    //根据操作类型，给实体对象的公共字段通过反射赋值
    if(operationType == OperationType.INSERT) {
  try {
   Method create_time = entity.getClass().getMethod(AutoFillConstant.SET_CREATE_TIME, LocalDateTime.class);

   Method update_time = entity.getClass().getMethod(AutoFillConstant.SET_UPDATE_TIME, LocalDateTime.class);

   Method create_user = entity.getClass().getMethod(AutoFillConstant.SET_CREATE_USER, Long.class);

   Method update_user = entity.getClass().getMethod(AutoFillConstant.SET_UPDATE_USER, Long.class);

   create_time.invoke(entity, now);
   update_time.invoke(entity, now);
   create_user.invoke(entity, CurrentId);
   update_user.invoke(entity, CurrentId);
  } catch (Exception e) {
    log.error("自动填充失败", e);
  }
    }else if(operationType == OperationType.UPDATE) {
        try {
            Method update_time = entity.getClass().getMethod(AutoFillConstant.SET_UPDATE_TIME, LocalDateTime.class);
            update_time.invoke(entity, now);
            Method update_user = entity.getClass().getMethod(AutoFillConstant.SET_UPDATE_USER, Long.class);
            update_user.invoke(entity, CurrentId);
        } catch (Exception e) {
            log.error("自动填充失败", e);
        }
    }
        





    
}
}
