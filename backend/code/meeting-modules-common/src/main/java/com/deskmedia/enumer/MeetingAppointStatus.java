package com.deskmedia.enumer;

import com.deskmedia.base.BaseEnum;

/**
 * 会议预约状态
 * @author chenjiacheng
 * @since 2020/6/1 17:02
 */
public enum MeetingAppointStatus implements BaseEnum<String, Integer> {

    auditing(1, "审批中"),
    pass(2, "已通过"),
    notPass(3, "未通过"),
    cancel(4, "已取消");
    Integer value;
    String name;

    MeetingAppointStatus(Integer value, String name) {
        this.value = value;
        this.name = name;
    }

    @Override
    public Integer getValue() {
        return value;
    }

    @Override
    public MeetingAppointStatus setValue(Integer value) {
        this.value = value;
        return this;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public MeetingAppointStatus setName(String name) {
        this.name = name;
        return this;
    }

    /**
     * 根据审核状态获取预约状态
     * @author chenjiacheng
     * @since 2020/6/3 11:41
     * @param auditStatus
     * @return com.deskmedia.enumer.MeetingAppointStatus
     */
    public static MeetingAppointStatus getMeetingAppointStatusByAuditStatus(Integer auditStatus){

        MeetingAppointStatus appointStatus = MeetingAppointStatus.auditing;

        //通过
        if(MeetingAppointStatus.pass.getValue() == auditStatus){
            appointStatus = MeetingAppointStatus.pass;
        }
        //未通古
        else if(MeetingAppointStatus.notPass.getValue() == auditStatus){
            appointStatus = MeetingAppointStatus.notPass;
        }

        return appointStatus;
    }
}
