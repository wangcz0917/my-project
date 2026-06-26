package com.deskmedia.enumer;


import com.deskmedia.base.BaseEnum;

import java.util.Arrays;

public enum WorkflowTypeEnum implements BaseEnum<String, Integer> {
    MEETING_PROCESS(0, "会议流程"),
    MINUTES_PROCESS(1, "会议纪要流程"),
    TASK_PROCESS(2, "议题任务流程"),
    REVIEW_PROCESS(3, "议题审核流程");

    Integer value;
    String name;

    WorkflowTypeEnum(Integer value, String name) {
        this.value = value;
        this.name = name;
    }

    @Override
    public Integer getValue() {
        return value;
    }

    @Override
    public WorkflowTypeEnum setValue(Integer value) {
        this.value = value;
        return this;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public WorkflowTypeEnum setName(String name) {
        this.name = name;
        return this;
    }

    public static WorkflowTypeEnum getEnumByValue(Integer value){
        return Arrays.stream(WorkflowTypeEnum.values()).filter(e -> e.value.equals(value)).findFirst().orElse(null);
    }
}
