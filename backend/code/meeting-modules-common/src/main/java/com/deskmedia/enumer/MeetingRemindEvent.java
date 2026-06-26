package com.deskmedia.enumer;

import com.deskmedia.base.BaseEnum;

import java.util.ArrayList;
import java.util.List;

/**
 * 会议提醒事件
 * @author chenjiacheng
 * @since 2020/6/1 17:02
 */
public enum MeetingRemindEvent implements BaseEnum<String, Integer> {

    MEETING_START(1, "会议开始"),
    MEETING_CANCEL(2,"会议取消"),
    MEETING_CHANGE(3,"会议变更"),
    MEETING_AUDIT(4,"会议审核提醒"),
    MEETING_AUDIT_PASS(5, "会议审核通过"),
    MEETING_AUDIT_REFUSE(6, "会议审核拒绝"),

    APPROVED_PASS(7, "流程审批通过"),
    APPROVED_REFUSE(8, "流程审批拒绝"),
    ASSIGNMENT_WAIT(9, "任务待执行")

    ;
    private Integer value;
    private String name;

    MeetingRemindEvent(Integer value, String name) {
        this.value = value;
        this.name = name;
    }

    @Override
    public Integer getValue() {
        return value;
    }

    @Override
    public MeetingRemindEvent setValue(Integer value) {
        this.value = value;
        return this;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public MeetingRemindEvent setName(String name) {
        this.name = name;
        return this;
    }






}
