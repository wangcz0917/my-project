package com.deskmedia.enumer;


import com.deskmedia.base.BaseEnum;

/**
 * Created with IntelliJ IDEA.
 * Description: 用户状态
 *
 * @Author:chenjiacheng
 * @Date:2018/9/14 11:01
 */
public enum UserStatus implements BaseEnum<String, Integer> {


    normal(1, "正常"),
    disable(2, "禁用"),
    lock(5, "已锁定"),
    authorizing(6, "授权中"),
    unauthorized(7, "未授权");


    Integer value;
    String name;

    UserStatus(Integer value, String name) {
        this.value = value;
        this.name = name;
    }

    @Override
    public Integer getValue() {
        return value;
    }

    @Override
    public UserStatus setValue(Integer value) {
        this.value = value;
        return this;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public UserStatus setName(String name) {
        this.name = name;
        return this;
    }
    public static String getStatusStr(Integer key) {
        for(UserStatus e: values()){
            if(e.getValue().equals(key)){
                return e.getName();
            }
        }
        return "";
    }

    public static String getNameByValue(int value) {
        for (UserStatus userStatus : UserStatus.values()) {
            if (userStatus.getValue() == value) {
                return userStatus.getName();
            }
        }
        return null;
    }
}
