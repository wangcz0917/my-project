package com.deskmedia.enumer;

import com.deskmedia.base.BaseEnum;

/**
 * Created on 2020/10/20.
 *
 * @author 叶振东
 */
public enum XxmWordEnum implements BaseEnum<String, Integer> {

    CREATE_MEETING("创建会议", 1),
    ADJOURN("休会", 2),
    CANCEL_ADJOURN("取消休会", 3),
    ENTER_MEETING("进入会议", 4),
    RESTARTING_SYSTEM("重启系统", 5),
    SHUTDOWN("统一关机", 6),
    START_VOTE("发起投票", 7),
    FINISH_VOTE("结束投票", 8),
    START_MEETING("开始会议", 9),
    STOP_MEETING("结束会议", 10);

    String name;
    Integer value;

    XxmWordEnum(String name, Integer value) {
        this.name = name;
        this.value = value;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public XxmWordEnum setName(String name) {
        this.name = name;
        return this;
    }

    @Override
    public Integer getValue() {
        return value;
    }

    @Override
    public XxmWordEnum setValue(Integer value) {
        this.value = value;
        return this;
    }
}
