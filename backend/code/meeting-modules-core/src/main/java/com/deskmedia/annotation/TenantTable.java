package com.deskmedia.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 这是一个用于实体类上的标记注解，用于表明被标注实体类是属于租户内的
 * @author chenjc
 * @date 2024/1/2 14:12
 */
@Target({ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface TenantTable {

}
