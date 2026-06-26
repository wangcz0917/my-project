package com.deskmedia.annotation;


import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;


/**
 * 标记参与被搜索的字段
 * @author chenjc
 * @date 2024/2/21 17:19
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ ElementType.FIELD })
public @interface EsSearchMatchField {

    String value() default "";

}
