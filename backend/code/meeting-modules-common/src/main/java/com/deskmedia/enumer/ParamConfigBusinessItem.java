package com.deskmedia.enumer;

/**
 * 业务参数配置项枚举
 * @author chenjc
 * @date 2024/1/17 19:40
 */
public enum ParamConfigBusinessItem{

    tenant("1","租户"),

    boardroom("2","会议室"),

    meeting("3","会议");


    String no;
    String name;

    ParamConfigBusinessItem(String no, String name) {
        this.no = no;
        this.name = name;
    }

    public String getNo() {
        return no;
    }

    public ParamConfigBusinessItem setNo(String no) {
        this.no = no;
        return this;
    }

    public String getName() {
        return name;
    }

    public ParamConfigBusinessItem setName(String name) {
        this.name = name;
        return this;
    }


}

