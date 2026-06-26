package com.deskmedia.enumer;

import com.deskmedia.base.BaseEnum;

public enum WorkflowNodeActionEnum implements BaseEnum<String, Integer> {
    INITIATE(0, "发起"),
    APPROVE(1, "审批"),
    NOTIFY(2, "知会"),
    FINISH(3, "结束");

    Integer value;
    String name;

    WorkflowNodeActionEnum(Integer value, String name) {
        this.value = value;
        this.name = name;
    }

    @Override
    public Integer getValue() {
        return value;
    }

    @Override
    public WorkflowNodeActionEnum setValue(Integer value) {
        this.value = value;
        return this;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public WorkflowNodeActionEnum setName(String name) {
        this.name = name;
        return this;
    }
}
