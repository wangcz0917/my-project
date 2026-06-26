package com.deskmedia.enumer;

import com.deskmedia.base.BaseEnum;

import java.util.Arrays;

/**
 * Created with IntelliJ IDEA.
 * Description: 会议状态
 *
 * @Author:chenjiacheng
 * @Date:2018/9/14 11:01
 */
public enum MeetingStatus implements BaseEnum<String, Integer> {

    notStarted(0, "未开始"),
    progress(1, "进行中"),
    ended(2, "结束"),
    canceled(3, "取消"),
    disable(4, "禁用"),
    prepare(5, "预开始"),
    enabled(8, "未启用"),
    SHZ(9, "审核中"),
    SHJJ(10, "审核拒绝"),
    ;

//    /** 审核中 */
//    SHZ(0,"审核中"),
//    /** 未开始（审核通过） */
//    WKS(1,"未开始（审核通过）"),
//    /** 审核拒绝 */
//    SHJJ(2,"审核拒绝"),
//    /** 进行中 */
//    JXZ(3,"进行中"),
//    /** 已结束 */
//    YJS(4,"已结束"),
//    /** 已取消 */
//    YQX(5,"已取消");


    Integer value;
    String name;

    MeetingStatus(Integer value, String name) {
        this.value = value;
        this.name = name;
    }

    @Override
    public Integer getValue() {
        return value;
    }

    @Override
    public MeetingStatus setValue(Integer value) {
        this.value = value;
        return this;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public MeetingStatus setName(String name) {
        this.name = name;
        return this;
    }

    public static String getNameByCode(Integer value){
        for (MeetingStatus e: values()){
            if(e.getValue().equals(value)){
                return e.getName();
            }
        }
        return "";
    }

    public static MeetingStatus getMeetingStatusByValue(Integer value){
        return Arrays.stream(MeetingStatus.values()).filter(e -> e.value.equals(value)).findFirst().orElse(null);
    }

    public static String getNameByValue(int value) {
        for (MeetingStatus meetingStatus : MeetingStatus.values()) {
            if (meetingStatus.getValue() == value) {
                return meetingStatus.getName();
            }
        }
        return null;
    }
}
