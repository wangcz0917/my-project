package com.deskmedia.enumer;

import com.deskmedia.base.BaseEnum;

public enum WorkflowApprovalStatusEnum implements BaseEnum<String, Integer> {
    APPROVED(0, "通过"),
    REJECTED(1, "拒绝"),
    PENDING(2, "等待");

    Integer value;
    String name;

    WorkflowApprovalStatusEnum(Integer value, String name) {
        this.value = value;
        this.name = name;
    }

    @Override
    public Integer getValue() {
        return value;
    }

    @Override
    public WorkflowApprovalStatusEnum setValue(Integer value) {
        this.value = value;
        return this;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public WorkflowApprovalStatusEnum setName(String name) {
        this.name = name;
        return this;
    }
}
