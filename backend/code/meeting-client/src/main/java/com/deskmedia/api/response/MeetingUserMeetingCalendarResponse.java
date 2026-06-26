package com.deskmedia.api.response;

import com.deskmedia.base.BaseResponse;
import lombok.Data;

@Data
public class MeetingUserMeetingCalendarResponse extends BaseResponse{

    private String day;
    private Integer meetingCount;
}
