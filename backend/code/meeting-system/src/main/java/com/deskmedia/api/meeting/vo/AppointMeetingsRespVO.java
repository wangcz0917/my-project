package com.deskmedia.api.meeting.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AppointMeetingsRespVO {

    private String pkid;

    private String meetingName;

    private Integer status;

    private Date openTime;

    private Date closeTime;

    private Set<String> roomNos;

}
