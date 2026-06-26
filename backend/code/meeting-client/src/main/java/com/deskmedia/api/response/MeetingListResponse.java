package com.deskmedia.api.response;

import com.deskmedia.business.meeting.entity.Meeting;
import com.deskmedia.base.BaseResponse;
import lombok.Data;

import java.util.List;
import java.util.Set;

@Data
public class MeetingListResponse extends BaseResponse{

    private String id;
    private Integer status;
    private String meetingName;
    private Long openTime;
    private Long closeTime;
    private Integer sort;
    private String originatorName;
    private Integer encryptLevel;
    private Set<String> roomNos;


    public static MeetingListResponse entityTo(Meeting meeting){
        MeetingListResponse response = new MeetingListResponse();
        response.setId(meeting.getPkid());
        response.setStatus(meeting.getStatus());
        response.setMeetingName(meeting.getMeetingName());
        response.setOpenTime(meeting.getOpenTime().getTime());
        response.setCloseTime(meeting.getCloseTime().getTime());
        response.setSort(meeting.getSort());
        response.setEncryptLevel(meeting.getEncryptLevel());
        return response;
    }

}
