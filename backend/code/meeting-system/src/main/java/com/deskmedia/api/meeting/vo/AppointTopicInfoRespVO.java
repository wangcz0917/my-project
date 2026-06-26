package com.deskmedia.api.meeting.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AppointTopicInfoRespVO {

    private String pkid;

    private String title;

    private String content;

    private String meetingId;

    private Integer sort;

    private String columnPeople;

    private String keySpeaker;

    private Integer status;

}
