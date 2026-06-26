package com.deskmedia.config.mybatis;

import org.springframework.data.annotation.Reference;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 这是一个用于Mapper类中的方法上的标记注解，用于表明被标注方法忽略逻辑删除拦截器
 * @see com.deskmedia.config.mybatis.LogicDeleteInterceptor
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface IgnoreLogicDelete {
}
