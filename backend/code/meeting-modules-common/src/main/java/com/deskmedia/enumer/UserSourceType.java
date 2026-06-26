package com.deskmedia.enumer;

import com.deskmedia.base.BaseEnum;

/**
 * Created with IntelliJ IDEA.
 * Description: 用户来源类型
 *
 * @Author:chenjiacheng
 * @Date:2018/9/14 11:01
 */
public enum UserSourceType implements BaseEnum<String, Integer> {

    MANUAL(1, "手动添加"),
    DINGDING(2, "钉钉人员同步"),
    ;

    Integer value;
    String name;

    UserSourceType(Integer value, String name) {
        this.value = value;
        this.name = name;
    }

    @Override
    public Integer getValue() {
        return value;
    }

    @Override
    public UserSourceType setValue(Integer value) {
        this.value = value;
        return this;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public UserSourceType setName(String name) {
        this.name = name;
        return this;
    }
}
