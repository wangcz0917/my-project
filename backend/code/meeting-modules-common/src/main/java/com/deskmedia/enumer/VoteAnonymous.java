package com.deskmedia.enumer;

import java.util.HashSet;
import java.util.Set;

/**
 * 是否匿名投票
 * @Author chenjiacheng
 * @Date 2019/7/18 9:52
 */
public enum VoteAnonymous {

    anonymous(1, "匿名"),
    realName(0, "实名");

    int value;
    String name;

    VoteAnonymous(int value, String name) {
        this.value = value;
        this.name = name;
    }

    public int getValue() {
        return value;
    }

    public void setValue(int value) {
        this.value = value;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public static String getStrName(int value) {
        String str = "";

        switch (value) {
            case 0:
                str = VoteAnonymous.realName.getName();
                break;
            case 1:
                str = VoteAnonymous.anonymous.getName();
                break;
            default:
        }

        return str;
    }

    public static Set<Integer> getallkey() {
        Set<Integer> all = new HashSet<>();
        all.add(VoteAnonymous.anonymous.value);
        all.add(VoteAnonymous.realName.value);
        return all;
    }

    public static Set<String> getallName() {
        Set<String> all = new HashSet<>();
        all.add(VoteAnonymous.anonymous.name);
        all.add(VoteAnonymous.realName.name);
        return all;
    }
}
