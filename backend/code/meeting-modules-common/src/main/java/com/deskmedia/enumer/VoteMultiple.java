package com.deskmedia.enumer;

import com.deskmedia.base.BaseEnum;

import java.util.HashSet;
import java.util.Set;

/**
 * 是否多选投票
 * @Author chenjiacheng
 * @Date 2019/7/19 11:19
 */
public enum VoteMultiple implements BaseEnum<String, Integer> {

    rate(2, "打分"),
    multiple(1, "多选"),
    single(0, "单选");

    Integer value;
    String name;

    VoteMultiple(Integer value, String name) {
        this.value = value;
        this.name = name;
    }

    public Integer getValue() {
        return value;
    }

    public VoteMultiple setValue(Integer value) {
        this.value = value;
        return this;
    }

    public String getName() {
        return name;
    }

    public VoteMultiple setName(String name) {
        this.name = name;
        return this;
    }

    public static String getStrName(int value) {
        String str = "";

        switch (value) {
            case 0:
                str = VoteMultiple.single.getName();
                break;
            case 1:
                str = VoteMultiple.multiple.getName();
                break;
            case 2:
                str = VoteMultiple.rate.getName();
                break;
            default:
        }

        return str;
    }

    public static Set<Integer> getallkey() {
        Set<Integer> all = new HashSet<>();
        all.add(VoteMultiple.single.value);
        all.add(VoteMultiple.multiple.value);
        all.add(VoteMultiple.rate.value);
        return all;
    }

    public static Set<String> getallName() {
        Set<String> all = new HashSet<>();
        all.add(VoteMultiple.single.name);
        all.add(VoteMultiple.multiple.name);
        all.add(VoteMultiple.rate.name);
        return all;
    }
}
