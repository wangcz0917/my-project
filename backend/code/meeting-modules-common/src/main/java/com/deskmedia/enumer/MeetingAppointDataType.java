package com.deskmedia.enumer;

import com.deskmedia.base.BaseEnum;

/**
 * 小程序会议预约数据类型
 * @author chenjiacheng
 * @since 2020/6/1 17:02
 */
public enum MeetingAppointDataType implements BaseEnum<String, Integer> {

    attend(1, "我参加的"),
    originator(2, "我预约的"),
    audit(3, "我审核的");

    public Integer value;
    public String name;

    MeetingAppointDataType(Integer value, String name) {
        this.value = value;
        this.name = name;
    }

    @Override
    public Integer getValue() {
        return value;
    }

    @Override
    public MeetingAppointDataType setValue(Integer value) {
        this.value = value;
        return this;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public MeetingAppointDataType setName(String name) {
        this.name = name;
        return this;
    }


}
