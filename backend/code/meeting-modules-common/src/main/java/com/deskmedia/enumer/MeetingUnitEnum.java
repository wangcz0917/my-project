package com.deskmedia.enumer;

import com.deskmedia.base.BaseEnum;

/**
 * 会议单位
 * @author chenjc
 * @date 2024/3/26 16:21
 */
public enum MeetingUnitEnum implements BaseEnum<String, String> {

    meeting("meeting", "会议"),
    topic("topic", "议题"),

    ;

    String value;
    String name;

    MeetingUnitEnum(String value, String name) {
        this.value = value;
        this.name = name;
    }

    @Override
    public String getValue() {
        return this.value;
    }

    @Override
    public BaseEnum setValue(String value) {
        this.value = value;
        return this;
    }

    @Override
    public String getName() {
        return this.name;
    }

    @Override
    public BaseEnum setName(String name) {
        this.name = name;
        return this;
    }
}
