package com.deskmedia.enumer;


import com.deskmedia.base.BaseEnum;

/**
 * Created with IntelliJ IDEA.
 * Description: 投票状态
 *
 * @Author:chenjiacheng
 * @Date:2018/9/14 11:01
 */
public enum VoteStatus implements BaseEnum<String, Integer> {

    notStarted(0, "未开始"),
    progress(1, "投票中"),
    ended(2, "已完成"),
    canceled(3, "已取消");

    Integer value;
    String name;

    VoteStatus(Integer value, String name) {
        this.value = value;
        this.name = name;
    }

    @Override
    public Integer getValue() {
        return value;
    }

    @Override
    public VoteStatus setValue(Integer value) {
        this.value = value;
        return this;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public VoteStatus setName(String name) {
        this.name = name;
        return this;
    }

    public static String getName(Integer key) {
        String str = "";

        switch (key) {
            case 0:
                str = VoteStatus.notStarted.getName();
                break;
            case 1:
                str = VoteStatus.progress.getName();
                break;
            case 2:
                str = VoteStatus.ended.getName();
                break;
            case 3:
                str = VoteStatus.canceled.getName();
                break;
        }

        return str;
    }
}
