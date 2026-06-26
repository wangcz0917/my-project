package com.deskmedia.enumer;

import com.deskmedia.base.BaseEnum;

/**
 * 向导项枚举
 */
public enum NavigationItemEnum implements BaseEnum<String, Integer> {

    meeting(1, "会议信息"),
    meeting_user(2, "参会人员"),
    meeting_topic(3, "会议议题"),
    meeting_datum(4, "会议资料"),
    meeting_vote(5, "会议投票"),
    user_screen(6, "前屏后屏"),
    user_seat(7, "人员排座"),
    complete(9, "完成向导"),

    ;

    Integer value;
    String name;


    NavigationItemEnum(Integer value, String name) {
        this.value = value;
        this.name = name;
    }

    @Override
    public Integer getValue() {
        return value;
    }

    @Override
    public NavigationItemEnum setValue(Integer value) {
        this.value = value;
        return this;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public NavigationItemEnum setName(String name) {
        this.name = name;
        return this;
    }

}
