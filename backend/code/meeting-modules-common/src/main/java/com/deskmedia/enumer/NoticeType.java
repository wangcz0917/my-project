package com.deskmedia.enumer;

import com.deskmedia.base.BaseEnum;


/**
 * 通知类型
 * @author chenjiacheng
 * @since 2020/6/29 16:28
 */
public enum NoticeType implements BaseEnum<String, Integer> {

    meeting(0, "会议通知"),
    waitAudit(1, "预约待审核"),
    passAudit(2, "预约通过"),
    noPassAudit(3, "预约拒绝"),
    meetingCancel(4, "会议取消"),
    meetingStart(5, "会议开始通知"),
    approvalWait(6, "流程待审核"),
    approvalPass(7, "流程审核通过"),
    approvalRefuse(8, "流程审核拒绝"),
    assignmentWait(9, "任务待执行")
    ;

    public Integer value;
    public String name;

    NoticeType(Integer value, String name) {
        this.value = value;
        this.name = name;
    }

    @Override
    public Integer getValue() {
        return value;
    }

    @Override
    public NoticeType setValue(Integer value) {
        this.value = value;
        return this;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public NoticeType setName(String name) {
        this.name = name;
        return this;
    }


}
