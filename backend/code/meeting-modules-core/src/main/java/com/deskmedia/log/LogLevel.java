package com.deskmedia.log;

/**
 * Created with IntelliJ IDEA.
 * Description: 日志类型
 *
 * @Author:chenjiacheng
 * @Date:2018/10/15 11:43
 */
public enum LogLevel {

    info(1, "信息"),
    warning(2, "警告"),
    error(3, "错误");

    int value;
    String name;

    LogLevel(int value, String name) {
        this.value = value;
        this.name = name;
    }

    public int getValue() {
        return value;
    }

    public void setValue(int value) {
        this.value = value;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

}
