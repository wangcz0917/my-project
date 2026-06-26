package com.deskmedia.api.meeting.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AppointNavigationMeetingInfoRespVO {

    /**
     * 会议id
     */
    private String pkid;

    /**
     * 会议名称
     */
    private String meetingName;

    /**
     * 会议安排
     */
    private String meetingSchedule;

    /**
     * 会议开始时间
     */
    private Date openTime;
    ;

    /**
     * 会议结束时间
     */
    private Date closeTime;

    /**
     * 会议向导id
     */
    private String navigationId;

    /**
     * 会议密级
     */
    private Integer encryptLevel;

    /**
     * 会议介绍
     */
    private String introduction;

    /**
     * 参会人员
     */
    private String participants;

    /**
     * 通知类型
     */
    private List<Integer> remindTypes;

    /**
     * 会议密码
     */
    private String meetingPassword;

    /**
     * 会议模板id
     */
    private String meetingTemplateId;

    /**
     * 发起人id
     */
    private String originator;

    /**
     * 发起人姓名
     */
    private String originatorName;

    private MeetingDetailVO meetingDetail;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class MeetingDetailVO {

        /**
         * 大屏欢迎词
         */
        private String bigScreenWelcome;

        /**
         * 设备id，多个用,分隔
         */
        private String publicNodeIds;

        /**
         * 鸿蒙配置
         */
        private String hemSettingFlag;

        /**
         * 投屏码
         */
        private String projectionScreenCode;
    }
}
