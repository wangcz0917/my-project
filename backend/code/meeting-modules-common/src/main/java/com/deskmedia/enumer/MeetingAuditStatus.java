package com.deskmedia.enumer;

import com.deskmedia.base.BaseEnum;

/**
 * 会议审批状态
 * @author chenjiacheng
 * @since 2020/6/1 17:02
 */
public enum MeetingAuditStatus implements BaseEnum<String, Integer> {

    wait(0, "待审批"),
    pass(1, "已通过"),
    notPass(2, "未通过"),
    cancel(3, "已取消");

    Integer value;
    String name;

    MeetingAuditStatus(Integer value, String name) {
        this.value = value;
        this.name = name;
    }

    @Override
    public Integer getValue() {
        return value;
    }

    @Override
    public MeetingAuditStatus setValue(Integer value) {
        this.value = value;
        return this;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public MeetingAuditStatus setName(String name) {
        this.name = name;
        return this;
    }

}
