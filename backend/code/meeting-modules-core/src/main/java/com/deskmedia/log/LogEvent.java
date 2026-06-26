package com.deskmedia.log;


/**
 * Created with IntelliJ IDEA.
 * Description: 日志事件
 *
 * @Author:chenjiacheng
 * @Date:2018/10/15 11:43
 */
public enum LogEvent {

    login(1, "登录"),
    edit(2, "修改"),
    add(3, "添加"),
    del(4, "删除"),
    search(5, "搜索"),
    other(6, "其他"),
    save(7, "保存"),
    file(8, "文件"),
    error(9, "报错");

    int value;
    String name;

    LogEvent(int value, String name) {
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

    public static String getNameByValue(Integer value){

        for (LogEvent logEvent : LogEvent.values()) {
            if(Integer.valueOf(logEvent.value).equals(value)){
                return logEvent.name;
            }
        }

        return null;
    }

}
