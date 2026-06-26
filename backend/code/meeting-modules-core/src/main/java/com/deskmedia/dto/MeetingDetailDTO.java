package com.deskmedia.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MeetingDetailDTO {

    private String pkid;

    private String meetingId;

    private String bigScreenWelcome;

    private String hemSettingFlag;

    private String projectionScreenCode;

    private String publicNodeIds;

    private String dingBookId;

    private String meetingName;

    private String roomName;

    private String originatorName;

    private String createName;

    private Date openTime;

    private Date closeTime;

    private Date createTime;

    private Date realOpenTime;

    private Date realCloseTime;

    private String introduction;

    private String meetingSchedule;

    private String meetingPassword;

    private Integer encryptLevel;
    private String originator;
    private String creator;

}
