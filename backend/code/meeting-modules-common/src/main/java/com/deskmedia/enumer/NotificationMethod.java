package com.deskmedia.enumer;

import com.deskmedia.base.BaseEnum;
import com.deskmedia.utils.EnumInfoUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * 提醒方式
 * @author chenjiacheng
 * @since 2020/6/1 17:02
 */
public enum NotificationMethod implements BaseEnum<String, Integer> {

    sms(1, "短信"),
    email(2, "邮件"),
    phone(4, "电话"),
    wechat(8, "微信"),
    dingding(16, "钉钉");

    private Integer value;
    private String name;

    NotificationMethod(Integer value, String name) {
        this.value = value;
        this.name = name;
    }

    @Override
    public Integer getValue() {
        return value;
    }

    @Override
    public NotificationMethod setValue(Integer value) {
        this.value = value;
        return this;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public NotificationMethod setName(String name) {
        this.name = name;
        return this;
    }

    public static List<Integer> getSplit(Integer remindType){

        List<Integer> remindTypes = new ArrayList<>();

        EnumInfoUtils.getEnums(NotificationMethod.class).forEach(meetingRemindType -> {

            int meetingRemindValue = meetingRemindType.getValue();

            if((remindType & meetingRemindValue) == meetingRemindValue){
                remindTypes.add(meetingRemindValue);
            }
        });

        return remindTypes;
    }


}
