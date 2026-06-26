package com.deskmedia.api.response;

import com.deskmedia.business.meeting.entity.ExtendFieldProperty;
import com.deskmedia.business.meeting.entity.ExtendFieldValue;
import com.deskmedia.business.meeting.entity.MeetingTopic;
import lombok.AllArgsConstructor;
import com.deskmedia.base.BaseResponse;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.util.List;
import java.util.Optional;

@Data
public class TopicListResponse extends BaseResponse{

    private String id;
    private String meetingId;
    private String title;
    private Integer status;
    private String keySpeaker;
    private String content;
    private String columnPeople;
    private Long updateTime;
    private Integer sort;


    //拓展信息
    private List<ExtendProperty> extendProperties;

    @Data
    @Accessors(chain = true)
    @AllArgsConstructor
    @NoArgsConstructor
    public static class ExtendProperty{
        private String propertyName;
        private String propertyValue;

    }

    public static TopicListResponse entityTo(MeetingTopic meetingTopic){

        TopicListResponse response = new TopicListResponse();
        response.setId(meetingTopic.getPkid());
        response.setMeetingId(meetingTopic.getMeetingId());
        response.setTitle(meetingTopic.getTitle());
        response.setStatus(meetingTopic.getStatus());
        response.setKeySpeaker(meetingTopic.getKeySpeaker());
        response.setColumnPeople(meetingTopic.getColumnPeople());
        response.setContent(meetingTopic.getContent());
        response.setContent(meetingTopic.getContent());
        response.setUpdateTime(meetingTopic.getUpdateTime() == null ? null : meetingTopic.getUpdateTime().getTime());
        response.setSort(meetingTopic.getSort());
        return response;

    }

    public static TopicListResponse.ExtendProperty entityTo(ExtendFieldProperty extendFieldProperty){
        TopicListResponse.ExtendProperty response = new TopicListResponse.ExtendProperty();
        response.setPropertyName(extendFieldProperty.getName());
        response.setPropertyValue(Optional.ofNullable(extendFieldProperty.getExtendFieldValue()).map(ExtendFieldValue::getValue).orElse(null));
        return response;
    }
}
