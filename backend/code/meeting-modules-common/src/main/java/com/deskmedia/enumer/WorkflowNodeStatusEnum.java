package com.deskmedia.enumer;

import com.deskmedia.base.BaseEnum;

public enum WorkflowNodeStatusEnum implements BaseEnum<String, Integer> {

    PENDING(0, "待处理"),
    PROCESSED(1, "已处理");

    Integer value;
    String name;
    WorkflowNodeStatusEnum(Integer value, String name) {
        this.value = value;
        this.name = name;
    }

    @Override
    public Integer getValue() {
        return value;
    }

    @Override
    public WorkflowNodeStatusEnum setValue(Integer value) {
        this.value = value;
        return this;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public WorkflowNodeStatusEnum setName(String name) {
        this.name = name;
        return this;
    }
}
