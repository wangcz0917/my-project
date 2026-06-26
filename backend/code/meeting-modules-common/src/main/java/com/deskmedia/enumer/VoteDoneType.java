package com.deskmedia.enumer;


import com.deskmedia.base.BaseEnum;

/**
 * Created with IntelliJ IDEA.
 * Description: 投票有效类型
 * @Author:chenjiacheng
 * @Date:2018/9/14 11:01
 */
public enum VoteDoneType implements BaseEnum<String, Integer> {

    first(0, "首次有效"),
    last(1, "末次有效");

    Integer value;
    String name;

    VoteDoneType(Integer value, String name) {
        this.value = value;
        this.name = name;
    }

    @Override
    public Integer getValue() {
        return value;
    }

    @Override
    public VoteDoneType setValue(Integer value) {
        this.value = value;
        return this;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public VoteDoneType setName(String name) {
        this.name = name;
        return this;
    }

    public static String getName(Integer key) {
        String str = "";

        switch (key) {
            case 0:
                str = VoteDoneType.first.getName();
                break;
            case 1:
                str = VoteDoneType.last.getName();
                break;
        }

        return str;
    }
}
