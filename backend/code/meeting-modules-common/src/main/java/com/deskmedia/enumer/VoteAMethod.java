package com.deskmedia.enumer;


import com.deskmedia.base.BaseEnum;

/**
 * Created with IntelliJ IDEA.
 * Description: 投票状态
 *
 * @Author:chenjh
 * @Date:2018/12/26 11:01
 */
public  enum VoteAMethod implements BaseEnum<String, Integer> {

    NotCount(1, "不计票"),
    NonVoting(2, "记弃权"),
    Default(3, "记默认");

    Integer value;
    String name;

    VoteAMethod(Integer value, String name) {
        this.value = value;
        this.name = name;
    }

    @Override
    public Integer getValue() {
        return value;
    }

    @Override
    public VoteAMethod setValue(Integer value) {
        this.value = value;
        return this;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public VoteAMethod setName(String name) {
        this.name = name;
        return this;
    }

    public static String getName(Integer value) {
        String str = "";

        switch (value) {
            case 1:
                str = VoteAMethod.NotCount.getName();
                break;
            case 2:
                str = VoteAMethod.NonVoting.getName();
                break;
            case 3:
                str = VoteAMethod.Default.getName();
                break;
        }

        return str;
    }
}
