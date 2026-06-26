package com.deskmedia.enumer;


import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Created with IntelliJ IDEA.
 * Description: 投票默认投票项
 *
 * @Author:chenjiacheng
 * @Date:2018/9/14 11:01
 */
public enum VoteDefaultItem {

    ZC(1, "赞成"),
    FD(-1, "反对"),
    QQ(0, "弃权");

    int value;
    String name;

    VoteDefaultItem(int value, String name) {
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
            case 1:
                str = VoteDefaultItem.ZC.getName();
                break;
            case -1:
                str = VoteDefaultItem.FD.getName();
                break;
            case 0:
                str = VoteDefaultItem.QQ.getName();
                break;
        }

        return str;
    }

    public static List<Integer> getallkey() {
        List<Integer> all = new ArrayList<>();
        all.add(VoteDefaultItem.ZC.value);
        all.add(VoteDefaultItem.FD.value);
        all.add(VoteDefaultItem.QQ.value);
        return all;
    }

    public static Set<String> getallName() {
        Set<String> all = new HashSet<>();
        all.add(VoteDefaultItem.ZC.name);
        all.add(VoteDefaultItem.FD.name);
        all.add(VoteDefaultItem.QQ.name);
        return all;
    }
}
