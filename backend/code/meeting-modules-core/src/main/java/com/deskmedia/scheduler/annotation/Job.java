package com.deskmedia.scheduler.annotation;

import java.lang.annotation.*;

/**
 * @author Jun
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.METHOD})
@Documented
public @interface Job {
    String value() default "";
}
