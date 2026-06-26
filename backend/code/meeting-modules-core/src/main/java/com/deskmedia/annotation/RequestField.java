package com.deskmedia.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 请求接口参数字段注解
 * @author chenjc
 * @date 2025-06-11 17:44
 */
@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
public @interface RequestField {
    /***
     * 字段描述
     */
    String describe() default "";
}
