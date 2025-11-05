package com.sky.context;

/**
 * 基础上下文类
 * 使用ThreadLocal存储当前登录用户的ID
 * 用于在同一个请求线程中共享当前用户信息
 * 避免在方法参数中传递用户ID
 * 
 * @author sky
 * @since 2024-01-01
 */
public class BaseContext {

    /**
     * ThreadLocal变量，存储当前线程的用户ID
     * ThreadLocal确保每个线程都有自己独立的变量副本
     */
    public static ThreadLocal<Long> threadLocal = new ThreadLocal<>();

    /**
     * 设置当前线程的用户ID
     * 通常在JWT拦截器中调用，将解析出的用户ID存储到ThreadLocal中
     *
     * @param id 当前登录用户的ID
     */
    public static void setCurrentId(Long id) {
        threadLocal.set(id);
    }

    /**
     * 获取当前线程的用户ID
     * 在Service层或其他需要用户ID的地方调用
     * 用于自动填充创建人、更新人等字段
     *
     * @return 当前登录用户的ID，如果未设置则返回null
     */
    public static Long getCurrentId() {
        return threadLocal.get();
    }

    /**
     * 移除当前线程的用户ID
     * 请求结束后清理ThreadLocal，防止内存泄漏
     * 通常在拦截器或过滤器中调用
     */
    public static void removeCurrentId() {
        threadLocal.remove();
    }

}
