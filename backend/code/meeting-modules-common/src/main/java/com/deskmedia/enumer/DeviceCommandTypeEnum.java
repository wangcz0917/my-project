package com.deskmedia.enumer;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 设备命令类型
 *
 * @author huangqiang
 */
@Getter
@AllArgsConstructor
public enum DeviceCommandTypeEnum {

    /**
     *动作
     */
    ACTION("1", "动作"),
    /**
     * 设备
     */
    DEVICE("2", "设备");


    private String value;
    private String name;




}
