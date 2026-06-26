package com.deskmedia.config.mybatis;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 这是一个用于Mapper类中的方法上的标记注解，用于表明被标注方法忽略租户数据隔离拦截器
 * @see TenantIsolateInterceptor
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface IgnoreTenantIsolate {
}
