package com.deskmedia.log;


import com.deskmedia.enumer.module.MenuEnum;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
public @interface Log {

    /***
     * 日志标题
     */
    String title() default "";

    /***
     * 日志事件
     */
    LogEvent event() default LogEvent.other;

    /***
     * 日志等级
     * @return
     */
    LogLevel level() default LogLevel.info;

    /***
     * 日志描述
     */
    String memo() default "";

    /***
     * 来源模块
     */
    MenuEnum module() default MenuEnum.SYSTEM_MANAGE;

    String methodFullName() default "";


}
