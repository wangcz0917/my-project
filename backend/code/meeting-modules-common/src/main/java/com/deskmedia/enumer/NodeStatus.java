package com.deskmedia.enumer;


import com.deskmedia.base.BaseEnum;

/**
 * Created with IntelliJ IDEA.
 * Description: 终端状态
 *
 * @Author:chenjiacheng
 * @Date:2018/9/14 11:01
 */
public enum NodeStatus implements BaseEnum<String, Integer> {

    notEnabled(0, "未启用"),
    notStarted(1, "正常"),
    progress(2, "运行中"),
    fault(3, "故障中"),
    disable(4, "禁用");


//    WYX(0,"未允许"),
//    QY(1,"启用"),
//    JY(2,"禁用");

    Integer value;
    String name;

    NodeStatus(Integer value, String name) {
        this.value = value;
        this.name = name;
    }

    @Override
    public Integer getValue() {
        return value;
    }

    @Override
    public NodeStatus setValue(Integer value) {
        this.value = value;
        return this;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public NodeStatus setName(String name) {
        this.name = name;
        return this;
    }

    public static String getStatusStr(Integer key) {
        String str = "";

        switch (key) {
            case 0:
                str = NodeStatus.notEnabled.getName();
                break;
            case 1:
                str = NodeStatus.notStarted.getName();
                break;
            case 2:
                str = NodeStatus.progress.getName();
                break;
            case 3:
                str = NodeStatus.fault.getName();
                break;
            case 4:
                str = NodeStatus.disable.getName();
        }

        return str;
    }
}
