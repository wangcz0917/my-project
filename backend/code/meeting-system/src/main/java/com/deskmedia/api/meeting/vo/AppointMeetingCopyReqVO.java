package com.deskmedia.api.meeting.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldNameConstants;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;
import java.util.Set;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AppointMeetingCopyReqVO {

    private String pkid;

    /**
     * 主会场
     */
    @NotEmpty(message = "mainRoomNo不能为空")
    private String mainRoomNo;

    private Set<String> branchRoomNos;

    private String templateMeetingId;

    @NotEmpty(message = "meetingName不能为空")
    private String meetingName;

    @NotNull(message = "openTime不能为空")
    private Date openTime;

    @NotNull(message = "closeTime不能为空")
    private Date closeTime;

    private String introduction;

    /**
     * 会议密级
     */
    @NotNull(message = "encryptLevel不能为空")
    private Integer encryptLevel;

    /**
     * 发起人
     */
    @NotEmpty(message = "originator不能为空")
    private String originator;

    /**
     * 会议安排
     */
    private String meetingSchedule;

    /**
     * 参会人员、手动输入的数据
     */
    private String participants;

    /**
     * 会议密码
     */
    private String meetingPassword;

    /**
     * 通知类型
     */
    private Integer remindType;

    /**
     * 会议详细信息
     */
    private MeetingDetailVO meetingDetail;

    /**
     * 会议拓展字段
     */
    private List<ExtendPropertyInfo> extendPropertyInfos;

    private Boolean checkUser;

    private Boolean checkTopic;

    private Boolean checkDatum;

    private Boolean checkVote;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class MeetingDetailVO {

        /**
         * 投屏码
         */
        private String projectionScreenCode;


        /**
         * 大屏欢迎词
         */
        private String bigScreenWelcome;

        /**
         * 基础设备
         */
        private String publicNodeIds;

        /**
         * 钉钉日程id
         */
        private String dingBookId;

    }

    @Data
    @FieldNameConstants
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class ExtendPropertyInfo {
        private String propertyId;
        private String value;
    }
}
