package com.deskmedia.enumer;

import com.deskmedia.base.BaseEnum;

/**
 * @Description 任务详情状态枚举类
 * @Author YangAoDi
 * @Date 2022-02-17
 */
public enum TaskTopicDetailsEnum implements BaseEnum<String, Integer> {
    /**
     * 已完成
     */
    completed(1, "已完成"),
    /**
     * 未完成
     */
    unfinished(2, "未完成");

    /**
     * 值
     */
    Integer value;
    /**
     * 名称
     */
    String name;

    TaskTopicDetailsEnum(Integer value, String name) {
        this.value = value;
        this.name = name;
    }

    @Override
    public Integer getValue() {
        return value;
    }

    @Override
    public TaskTopicDetailsEnum setValue(Integer value) {
        this.value = value;
        return this;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public TaskTopicDetailsEnum setName(String name) {
        this.name = name;
        return this;
    }
}
