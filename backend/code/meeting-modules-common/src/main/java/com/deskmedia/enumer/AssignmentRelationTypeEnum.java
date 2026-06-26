package com.deskmedia.enumer;

import com.deskmedia.base.BaseEnum;

public enum AssignmentRelationTypeEnum implements BaseEnum<String, Integer> {
    MEETING(1, "会议"),
    TOPIC(2, "议题"),
    VOTE(3, "投票"),
    MINUTES(4, "会议纪要"),
    APPROVAL(5, "审批"),
    TASK_TOPIC(6, "任务议题");

    Integer value;
    String name;

    AssignmentRelationTypeEnum(Integer value, String name) {
        this.value = value;
        this.name = name;
    }

    @Override
    public Integer getValue() {
        return value;
    }

    @Override
    public AssignmentRelationTypeEnum setValue(Integer value) {
        this.value = value;
        return this;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public AssignmentRelationTypeEnum setName(String name) {
        this.name = name;
        return this;
    }
}
