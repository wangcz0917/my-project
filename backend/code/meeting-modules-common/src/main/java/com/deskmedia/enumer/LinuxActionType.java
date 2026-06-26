package com.deskmedia.enumer;

/**
 * linux桌牌控制指令类型
 *
 * @author
 * @return
 * @date 2021/12/28 9:55:06
 */
public enum LinuxActionType {

    /**
     * 下降
     */
    DECLINE("01", "decline"),
    /**
     * 上升
     */
    RISE("02", "rise"),
    /**
     * 停止
     */
    STOP("03", "stop");


    String value;
    String name;

    LinuxActionType(String value, String name) {
        this.value = value;
        this.name = name;
    }


    public String getValue() {
        return value;
    }


    public LinuxActionType setValue(String value) {
        this.value = value;
        return this;
    }

    public String getName() {
        return name;
    }

    public LinuxActionType setName(String name) {
        this.name = name;
        return this;
    }

    public static String getValue(String name) {
        String str = "";

        switch (name) {
            case "rise":
                str = LinuxActionType.RISE.getValue();
                break;
            case "decline":
                str = LinuxActionType.DECLINE.getValue();
                break;
            case "stop":
                str = LinuxActionType.STOP.getValue();
                break;
            default:
                break;
        }

        return str;
    }
}
