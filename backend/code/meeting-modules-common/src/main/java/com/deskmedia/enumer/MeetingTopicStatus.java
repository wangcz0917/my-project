package com.deskmedia.enumer;


import com.deskmedia.base.BaseEnum;

/**
 * Created with IntelliJ IDEA.
 * Description: 议题状态
 *
 * @Author:chenjiacheng
 * @Date:2018/9/14 11:01
 */
public enum MeetingTopicStatus implements BaseEnum<String, Integer> {
    over(0,"已结束"),
    normal(1, "未开始"),
    progress(2, "进行中"),
    deleted(4, "已删除"),
    regular(3,"正常");

    Integer value;
    String name;

    MeetingTopicStatus(Integer value, String name) {
        this.value = value;
        this.name = name;
    }

    @Override
    public Integer getValue() {
        return value;
    }

    @Override
    public MeetingTopicStatus setValue(Integer value) {
        this.value = value;
        return this;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public MeetingTopicStatus setName(String name) {
        this.name = name;
        return this;
    }

    public static String getNameByValue(int value) {
        for (MeetingStatus meetingStatus : MeetingStatus.values()) {
            if (meetingStatus.getValue() == value) {
                return meetingStatus.getName();
            }
        }
        return null;
    }
}
