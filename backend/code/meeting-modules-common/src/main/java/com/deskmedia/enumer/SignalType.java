package com.deskmedia.enumer;

import com.deskmedia.base.BaseEnum;

public enum SignalType implements BaseEnum<String, Integer> {
    none(0, "无"),
    stream(1, "流媒体"),
    matrix(2, "矩阵"),
    both(3, "流媒体与矩阵");

    Integer value;
    String name;

    SignalType(Integer value, String name) {
        this.value = value;
        this.name = name;
    }

    @Override
    public Integer getValue() {
        return value;
    }

    @Override
    public SignalType setValue(Integer value) {
        this.value = value;
        return this;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public SignalType setName(String name) {
        this.name = name;
        return this;
    }

    public static String getSignalTypeStr(Integer key) {
        String str = "";

        switch (key) {
            case 0:
                str = SignalType.none.getName();
                break;
            case 1:
                str = SignalType.stream.getName();
                break;
            case 2:
                str = SignalType.matrix.getName();
                break;
            case 3:
                str = SignalType.both.getName();
                break;
        }

        return str;
    }


}
