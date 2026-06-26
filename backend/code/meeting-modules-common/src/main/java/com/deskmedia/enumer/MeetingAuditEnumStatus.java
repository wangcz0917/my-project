package com.deskmedia.enumer;

import com.deskmedia.base.BaseEnum;

/**
 * 会议预约状态
 * @author chenjiacheng
 * @since 2020/6/1 17:02
 */
public enum MeetingAuditEnumStatus implements BaseEnum<String, Integer> {

    auditing(0, "审批中"),
    pass(1, "已通过"),
    notPass(2, "未通过");
    Integer value;
    String name;

    MeetingAuditEnumStatus(Integer value, String name) {
        this.value = value;
        this.name = name;
    }

    @Override
    public Integer getValue() {
        return value;
    }

    @Override
    public MeetingAuditEnumStatus setValue(Integer value) {
        this.value = value;
        return this;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public MeetingAuditEnumStatus setName(String name) {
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
    public static MeetingAuditEnumStatus getMeetingAppointStatusByAuditStatus(Integer auditStatus){

        MeetingAuditEnumStatus appointStatus = MeetingAuditEnumStatus.auditing;

        //通过
        if(MeetingAuditEnumStatus.pass.getValue() == auditStatus){
            appointStatus = MeetingAuditEnumStatus.pass;
        }
        //未通古
        else if(MeetingAuditEnumStatus.notPass.getValue() == auditStatus){
            appointStatus = MeetingAuditEnumStatus.notPass;
        }

        return appointStatus;
    }
}
