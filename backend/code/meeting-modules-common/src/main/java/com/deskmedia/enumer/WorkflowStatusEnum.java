package com.deskmedia.enumer;

import com.deskmedia.base.BaseEnum;

public enum WorkflowStatusEnum implements BaseEnum<String, Integer> {
    NOT_STARTED(0, "未开始"),
    IN_PROGRESS(1, "进行中"),
    COMPLETED(2, "已结束"),
    TERMINATED(3, "已终止");

    Integer value;
    String name;

    WorkflowStatusEnum(Integer value, String name) {
        this.value = value;
        this.name = name;
    }

    @Override
    public Integer getValue() {
        return value;
    }

    @Override
    public WorkflowStatusEnum setValue(Integer value) {
        this.value = value;
        return this;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public WorkflowStatusEnum setName(String name) {
        this.name = name;
        return this;
    }
}
