package com.deskmedia.enumer;


import com.deskmedia.base.BaseEnum;

/**
 * Created with IntelliJ IDEA.
 * Description: 门锁状态（或者梯控的继电器开合状态）：0- 正常关，1- 正常开，2- 短路报警，3- 断路报警，4- 异常报警
 *
 * @Author:chenjh
 * @Date:2021/7/14 11:01
 */
public enum DoorLockStatus implements BaseEnum<String, Integer> {

    close(0, "正常关"),
    open(1, "正常开"),
    shortCircuitAlarm(2, "短路报警"),
    openCircuitAlarm(3, "断路报警"),
    errorAlarm(4, "异常报警");

    Integer value;
    String name;

    DoorLockStatus(Integer value, String name) {
        this.value = value;
        this.name = name;
    }

    @Override
    public Integer getValue() {
        return value;
    }

    @Override
    public DoorLockStatus setValue(Integer value) {
        this.value = value;
        return this;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public DoorLockStatus setName(String name) {
        this.name = name;
        return this;
    }
    public static String getNameByCode(Integer value){
        for (DoorLockStatus e: values()){
            if(e.getValue() == value){
                return e.getName();
            }
        }
        return "";
    }
}
