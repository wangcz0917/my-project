package com.deskmedia.api.response;

import com.deskmedia.business.meeting.entity.Meeting;
import com.deskmedia.base.BaseResponse;
import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class MeetingUserMeetingResponse extends BaseResponse{

    private String id;
    private Integer status;
    private String meetingName;
    private Date openTime;
    private Date closeTime;
    private Integer sort;
    private String originatorName;
    private List<String> roomNos;

    public static MeetingUserMeetingResponse entityTo(Meeting meeting){
        MeetingUserMeetingResponse response = new MeetingUserMeetingResponse();
        response.setId(meeting.getPkid());
        response.setStatus(meeting.getStatus());
        response.setMeetingName(meeting.getMeetingName());
        response.setOpenTime(meeting.getOpenTime());
        response.setCloseTime(meeting.getCloseTime());
        response.setSort(meeting.getSort());
        return response;
    }

}
