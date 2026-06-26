package com.deskmedia.api.meeting.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AppointMeetingDatumListRespVO {

    private String pkid;

    private Boolean hasPassword;

    private String password;

    private Integer processMethod;

    private Integer processStatus;

    private Integer accessLimit;

    private Boolean hasRedHeaderFile;

    private Integer encryptLevel;

    private String title;

    private String fileSize;

    private String creatorName;

    private String icon;

    private String fileExt;


}
