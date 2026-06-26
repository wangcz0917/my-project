package com.deskmedia.enumer;

import com.deskmedia.base.BaseEnum;

import java.util.Arrays;

public enum WorkflowRelationTypeEnum implements BaseEnum<String, Integer> {
    MEETING_ID(0, "会议id"),
    MEETING_TEMPLATE_ID(1, "会议模版id"),
    TASK_ID(2, "任务id"),
    MINUTES_ID(3, "会议纪要id"),
    TOPIC_ID(4, "议题id"),
    TASK_TOPIC_ID(5, "任务议题id");

    Integer value;
    String name;

    WorkflowRelationTypeEnum(Integer value, String name) {
        this.value = value;
        this.name = name;
    }

    @Override
    public Integer getValue() {
        return value;
    }

    @Override
    public WorkflowRelationTypeEnum setValue(Integer value) {
        this.value = value;
        return this;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public WorkflowRelationTypeEnum setName(String name) {
        this.name = name;
        return this;
    }

    public static WorkflowRelationTypeEnum getEnumByValue(Integer value){
        return Arrays.stream(WorkflowRelationTypeEnum.values()).filter(e -> e.value.equals(value)).findFirst().orElse(null);
    }
}
