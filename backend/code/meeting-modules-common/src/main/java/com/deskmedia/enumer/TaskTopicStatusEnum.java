package com.deskmedia.enumer;

import com.deskmedia.base.BaseEnum;

/**
 * @Description 任务议题状态枚举类
 * @Author YangAoDi
 * @Date 2022-02-17
 */
public enum TaskTopicStatusEnum implements BaseEnum<String, Integer> {
    /**
     * 编辑中
     */
    edit(1, "编辑中"),
    /**
     * 审核中
     */
    audit(2, "审核中"),
    /**
     * 已采纳
     */
    adopt(3, "已采纳"),
    /**
     * 已组会
     */
    organizedMeeting(4, "已组会"),
    /**
     * 审核拒绝
     */
    auditRefused(5, "审核拒绝"),
    /**
     * 已完成
     */
    completed(6, "已完成");

    /**
     * 值
     */
    Integer value;
    /**
     * 名称
     */
    String name;

    TaskTopicStatusEnum(Integer value, String name) {
        this.value = value;
        this.name = name;
    }

    @Override
    public Integer getValue() {
        return value;
    }

    @Override
    public TaskTopicStatusEnum setValue(Integer value) {
        this.value = value;
        return this;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public TaskTopicStatusEnum setName(String name) {
        this.name = name;
        return this;
    }
}
