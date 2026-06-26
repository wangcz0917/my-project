package com.deskmedia.dto.http.response;

import lombok.Builder;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.Date;

@Data
@Accessors(chain = true)
@Builder
public class UserMonthMeetingListResponse {
    private String id;

    private Integer meetingNum;

    private Date openTime;

    private Date closeTime;

    private String meetingName;

    private Integer status;

    private String roomName;

    private String originatorName;


}

