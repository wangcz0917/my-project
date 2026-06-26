package com.deskmedia.enumer;

import com.deskmedia.base.BaseEnum;

public enum WorkflowNodeTypeEnum implements BaseEnum<String, Integer> {
    DEFAULT_SPECIFIED_PERSON(0, "默认模板指定人员审批"),
    PARTICIPANT_SELECTION(1, "默认参会人员范围选择指定人员或议题参加人员指定人员"),
    DEPARTMENT_LEADER_APPROVAL(2, "发起人部门领导审批"),
    SECRETARY_APPROVAL(3, "会议秘书审批"),
    SUPERIOR_DEPARTMENTS_APPROVAL(4, "上级部门审批"),
    BOARDROOM_AUDIT_APPROVAL(5, "会议室管理员审批"),
    MEETING_TYPE_LEADER_APPROVAL(6, "会议类型负责人审批");

    Integer value;
    String name;

    WorkflowNodeTypeEnum(Integer value, String name) {
        this.value = value;
        this.name = name;
    }

    @Override
    public Integer getValue() {
        return value;
    }

    @Override
    public WorkflowNodeTypeEnum setValue(Integer value) {
        this.value = value;
        return this;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public WorkflowNodeTypeEnum setName(String name) {
        this.name = name;
        return this;
    }
}
