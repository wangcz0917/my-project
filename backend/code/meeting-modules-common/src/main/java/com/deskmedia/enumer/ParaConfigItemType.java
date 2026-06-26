package com.deskmedia.enumer;


import com.deskmedia.base.BaseEnum;

/**
 * Created with IntelliJ IDEA.
 * Description: 参数配置项类型
 * @Author:chenjiacheng
 * @Date:2018/11/15 15:23
 * @return
 */
public enum ParaConfigItemType implements BaseEnum<String, Integer> {

    text(1,"文本框"),

    area(2,"文本域"),

    select(3,"下拉框"),

    radio(6,"单选框"),

    checkbox(7,"复选框"),

    datetime(8,"时间日期");


    Integer value;
    String name;

    ParaConfigItemType(Integer value, String name) {
        this.value = value;
        this.name = name;
    }

    @Override
    public Integer getValue() {
        return value;
    }

    @Override
    public ParaConfigItemType setValue(Integer value) {
        this.value = value;
        return this;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public ParaConfigItemType setName(String name) {
        this.name = name;
        return this;
    }

    public static String getTypeStr(Integer key) {
        String str = "";

        switch (key) {
            case 1:
                str = NodeTypeEnum.elevator.getName();
                break;
            case 2:
                str = NodeTypeEnum.bigScreen.getName();
                break;
            case 3:
                str = NodeTypeEnum.pad.getName();
                break;
            case 4:
                str = NodeTypeEnum.doorPlate.getName();
                break;
            case 5:
                str = NodeTypeEnum.television.getName();
                break;
            case 6:
                str = NodeTypeEnum.tablePlate.getName();
                break;
            case 7:
                str = NodeTypeEnum.liftTablePlate.getName();
                break;
            case 8:
                str = NodeTypeEnum.liftStraw.getName();
                break;
        }

        return str;
    }


}
