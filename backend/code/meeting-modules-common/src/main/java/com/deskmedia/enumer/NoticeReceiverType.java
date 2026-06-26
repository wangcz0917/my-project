package com.deskmedia.enumer;


import com.deskmedia.base.BaseEnum;

/**
 * Created with IntelliJ IDEA.
 * Description: 通知接收人类型
 *
 * @Author:chejh
 * @Date:2018/12/8 10:01
 */
public enum NoticeReceiverType implements BaseEnum<String, Integer> {

    AllTopicUser(1, "全体会议人员"),
    SelectedUser(2, "自选参会人员"),
    WaittingRoom(3, "侯会室"),
    TeaRoom(4, "茶水间"),
    DoorRoom(5,"门牌");
    Integer value;
    String name;

    NoticeReceiverType(Integer value, String name) {
        this.value = value;
        this.name = name;
    }

    @Override
    public Integer getValue() {
        return value;
    }

    @Override
    public NoticeReceiverType setValue(Integer value) {
        this.value = value;
        return this;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public NoticeReceiverType setName(String name) {
        this.name = name;
        return this;
    }
}
