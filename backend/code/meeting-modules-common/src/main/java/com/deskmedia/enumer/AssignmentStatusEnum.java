package com.deskmedia.enumer;

import com.deskmedia.base.BaseEnum;

public enum AssignmentStatusEnum implements BaseEnum<String, Integer> {
    PENDING_APPROVAL(0, "待审批"),
    UNCOMPLETED(1, "未完成"),
    COMPLETED(2, "已完成");

    Integer value;
    String name;

    AssignmentStatusEnum(Integer value, String name) {
        this.value = value;
        this.name = name;
    }

    @Override
    public Integer getValue() {
        return value;
    }

    @Override
    public AssignmentStatusEnum setValue(Integer value) {
        this.value = value;
        return this;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public AssignmentStatusEnum setName(String name) {
        this.name = name;
        return this;
    }
}
