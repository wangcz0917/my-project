package com.deskmedia.api.response;

import com.deskmedia.business.meeting.entity.MeetingTopic;
import com.deskmedia.base.BaseResponse;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.Date;
import java.util.List;

@Data
@Accessors
public class UserAttendTopicsResponse extends BaseResponse{

    private String id;
    private String title;
    private Integer status;
    private String content;
    private Long updateTime;
    private Integer sort;

    //议题拓展信息
    private List<Object> extendProperties;


    public static UserAttendTopicsResponse entityTo(MeetingTopic meetingTopic){

        UserAttendTopicsResponse response = new UserAttendTopicsResponse();
        response.setId(meetingTopic.getPkid());
        response.setTitle(meetingTopic.getTitle());
        response.setStatus(meetingTopic.getStatus());
        response.setContent(meetingTopic.getContent());
        response.setUpdateTime(meetingTopic.getUpdateTime().getTime());
        response.setSort(meetingTopic.getSort());
        return response;

    }
}
