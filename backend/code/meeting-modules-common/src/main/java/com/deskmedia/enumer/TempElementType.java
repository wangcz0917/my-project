package com.deskmedia.enumer;

import com.deskmedia.base.BaseEnum;

/**
 * Created with IntelliJ IDEA.
 * Description: 布局明细元素类型
 * @Author:chenjiacheng
 * @Date:2018/11/27 10:04
 */
public enum TempElementType implements BaseEnum<String, Integer> {

    meetingName(1,"会议名称"),
    userName(2,"参会人员"),
    position(3,"人员职务"),
    department(4,"人员单位"),
    loginButton(5,"进入系统"),
    diy(6,"自定义"),

    logoutButton(7,"退出登录"),

    ;
    Integer value;
    String name;

    TempElementType(Integer value, String name) {
        this.value = value;
        this.name = name;
    }

    @Override
    public Integer getValue() {
        return value;
    }

    @Override
    public TempElementType setValue(Integer value) {
        this.value = value;
        return this;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public TempElementType setName(String name) {
        this.name = name;
        return this;
    }

    public static String getTempElementTypeName(Integer key) {
        String str = "";

        switch (key) {
            case 1:
                str = TempElementType.meetingName.getName();
                break;
            case 2:
                str = TempElementType.userName.getName();
                break;
            case 3:
                str = TempElementType.position.getName();
                break;
            case 4:
                str = TempElementType.department.getName();
                break;
            case 5:
                str = TempElementType.loginButton.getName();
                break;
            case 6:
                str = TempElementType.diy.getName();
                break;
        }

        return str;
    }


    public static TempElementType getTempElementType(Integer key) {

        TempElementType tempElementType = null;

        switch (key) {
            case 1:
                tempElementType = TempElementType.meetingName;
                break;
            case 2:
                tempElementType = TempElementType.userName;
                break;
            case 3:
                tempElementType = TempElementType.position;
                break;
            case 4:
                tempElementType = TempElementType.department;
                break;
            case 5:
                tempElementType = TempElementType.loginButton;
                break;
            case 6:
                tempElementType = TempElementType.diy;
                break;
        }

        return tempElementType;
    }

}
