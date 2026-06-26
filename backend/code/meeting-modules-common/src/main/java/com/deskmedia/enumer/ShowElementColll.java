package com.deskmedia.enumer;


import com.deskmedia.base.BaseEnum;

/**
 * Created with IntelliJ IDEA.
 * Description: 模板展现元素集
 * @Author:chenjiacheng
 * @Date:2018/11/27 10:10
 */
public enum ShowElementColll implements BaseEnum<String, Integer> {

    loginButton(1,"进入系统"),
    meetingName(2,"会议名称"),
    userName(4,"参会人员"),
    position(8,"人员职务"),
    department(16,"人员单位"),

    diy(32,"自定义"),
    logoutButton(64,"退出登录"),
    ;

    Integer value;
    String name;

    ShowElementColll(Integer value, String name) {

        this.value = value;
        this.name = name;
    }

    @Override
    public Integer getValue() {
        return value;
    }

    @Override
    public ShowElementColll setValue(Integer value) {
        this.value = value;
        return this;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public ShowElementColll setName(String name) {
        this.name = name;
        return this;
    }

    public static String getShowElementColllName(Integer key) {
        String str = "";

        switch (key) {
            case 1:
                str = ShowElementColll.meetingName.getName();
                break;
            case 2:
                str = ShowElementColll.userName.getName();
                break;
            case 4:
                str = ShowElementColll.position.getName();
                break;
            case 8:
                str = ShowElementColll.logoutButton.getName();
                break;
            case 16:
                str = ShowElementColll.loginButton.getName();
                break;
            case 32:
                str = ShowElementColll.diy.getName();
                break;
        }

        return str;
    }


    public static ShowElementColll getShowElementColll(Integer key) {

        ShowElementColll showElementColll = null;

        switch (key) {
            case 1:
                showElementColll = ShowElementColll.meetingName;
                break;
            case 2:
                showElementColll = ShowElementColll.userName;
                break;
            case 4:
                showElementColll = ShowElementColll.position;
                break;
            case 8:
                showElementColll = ShowElementColll.logoutButton;
                break;
            case 16:
                showElementColll = ShowElementColll.loginButton;
                break;
            case 32:
                showElementColll = ShowElementColll.diy;
                break;
        }

        return showElementColll;
    }
}
